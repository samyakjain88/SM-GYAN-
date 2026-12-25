package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTutorRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiTutorRepository {

    private fun buildSystemInstruction(language: AppLanguage, trackContext: String): Content {
        val langDirective = if (language == AppLanguage.HI) {
            "Always reply in clear, student-friendly Hindi (Devanagari script), keeping standard mathematical formulas and English exam terms in parentheses when helpful."
        } else {
            "Always reply in clear, concise, student-friendly English, explaining steps simply for Indian school and competitive exam students."
        }
        return content {
            text(
                "You are SM GYAN AI Teacher, an expert, encouraging Indian educator specializing in " +
                    "Classes 9–12, MP Board exams, and Government Exams (SSC, Railway, Police, Patwari, Banking). " +
                    "Current student track context: $trackContext. " +
                    "$langDirective " +
                    "Format answers cleanly with numbered steps, key formulas, and a quick exam tip. Avoid markdown clutter like raw LaTeX delimiters."
            )
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        language: AppLanguage,
        trackContext: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = buildSystemInstruction(language, trackContext)
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        historyMessages: List<AiChatMessage>,
        userPrompt: String,
        trackContext: String,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, trackContext)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, trackContext)

        val history = historyMessages.takeLast(12).map { msg ->
            val role = if (msg.role == ChatRole.MODEL.id) "model" else "user"
            content(role) { text(msg.text) }
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun solvePhotoQuestionStream(
        bitmap: Bitmap,
        userNote: String,
        track: MainTrack,
        language: AppLanguage,
        onPartialText: (String) -> Unit
    ): String {
        val scaled = scaleBitmapSafely(bitmap, maxSide = 1280)
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, track.id)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, track.id)

        val instruction = if (language == AppLanguage.HI) {
            "इस फ़ोटो में दिए गए प्रश्न को ध्यान से पढ़ें। पहले प्रश्न को संक्षेप में लिखें, फिर चरण-दर-चरण हल दें, अंतिम उत्तर स्पष्ट रूप से लिखें और एक त्वरित परीक्षा टिप जोड़ें।"
        } else {
            "Carefully read the question in this photo. First state the problem briefly, then provide a clear step-by-step solution, highlight the final answer, and add one quick exam tip."
        }
        val extraNote = userNote.trim().takeIf { it.isNotEmpty() }?.let { "\nStudent note: $it" }.orEmpty()

        val prompt = content {
            image(scaled)
            text(instruction + extraNote)
        }

        return runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    private fun scaleBitmapSafely(source: Bitmap, maxSide: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxSide && height <= maxSide) return source
        val ratio = width.toFloat() / height.toFloat()
        val targetW: Int
        val targetH: Int
        if (width >= height) {
            targetW = maxSide
            targetH = (maxSide / ratio).toInt().coerceAtLeast(1)
        } else {
            targetH = maxSide
            targetW = (maxSide * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
