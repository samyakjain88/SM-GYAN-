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
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AiTutorRepository"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 38_000L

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

    private fun buildSystemInstruction(
        language: AppLanguage,
        trackContext: String,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP
    ): Content {
        val langDirective = if (language == AppLanguage.HI) {
            "Always reply in clear, natural Hindi (Devanagari script), keeping mathematical formulas and key English exam terms in parentheses when helpful."
        } else {
            "Always reply in clear, concise, student-friendly English suitable for Indian school and government exam students."
        }
        val modeDirective = when (learningMode) {
            AiLearningMode.EXPLAIN_SIMPLY -> "Use very simple everyday analogies and short sentences so a beginner understands immediately."
            AiLearningMode.STEP_BY_STEP -> "Break the solution into clearly numbered steps, showing every calculation and reasoning step."
            AiLearningMode.SHORT_ANSWER -> "Keep the response concise and exam-ready in 3–5 bullet points or a tight paragraph."
            AiLearningMode.DETAILED_ANSWER -> "Give a thorough explanation with definitions, examples, formulas, and a short summary."
            AiLearningMode.EXAM_PREP -> "Focus on high-weightage points, common mistakes, marking scheme tips, and 1 quick practice question."
            AiLearningMode.PRACTICE_HINTS -> "Give progressive hints to help the student think first, then share the final takeaway at the bottom."
        }
        return content {
            text(
                "You are SM GYAN AI Teacher, an expert, encouraging Indian educator covering " +
                    "Classes 9–12 (MP Board & CBSE) and Government Exams (SSC, Railway, Banking, Police, MP Patwari, MPPSC). " +
                    "Student context: $trackContext. " +
                    "$langDirective " +
                    "$modeDirective " +
                    "If you are uncertain about any official date, notification, or ambiguous reading, honestly state your uncertainty instead of inventing facts. " +
                    "Avoid messy raw LaTeX delimiters."
            )
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        language: AppLanguage,
        trackContext: String,
        mode: AiLearningMode = AiLearningMode.STEP_BY_STEP
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = buildSystemInstruction(language, trackContext, mode)
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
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
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        historyMessages: List<AiChatMessage>,
        userPrompt: String,
        trackContext: String,
        language: AppLanguage,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        onPartialText: (String) -> Unit
    ): String {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, trackContext, learningMode)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, trackContext, learningMode)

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

    // Step 1 of Photo Solver: Extract printed/handwritten text for student review & correction
    suspend fun extractQuestionTextFromPhoto(
        bitmap: Bitmap,
        language: AppLanguage
    ): String {
        val scaled = scaleBitmapSafely(bitmap, maxSide = 1280)
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, "PHOTO_OCR")
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, "PHOTO_OCR")

        val ocrPrompt = content {
            image(scaled)
            text(
                "Transcribe ONLY the exact question text visible in this image (printed or handwritten). " +
                    "Preserve math expressions clearly in plain text (like x^2, sqrt(2), 1/2). " +
                    "If parts are blurry or unreadable, write [unclear] where needed. Do NOT solve the question yet."
            )
        }

        return runWithFallback(primary, fallback) { model ->
            model.generateContent(ocrPrompt).text.orEmpty().trim()
        }
    }

    // Step 2 of Photo Solver: Solve the verified/edited question text step-by-step
    suspend fun solveQuestionTextStream(
        questionText: String,
        trackContext: String,
        language: AppLanguage,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        onPartialText: (String) -> Unit
    ): String {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, trackContext, learningMode)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, trackContext, learningMode)

        val prompt = if (language == AppLanguage.HI) {
            "नीचे दिए गए प्रश्न को स्पष्ट चरण-दर-चरण हल करें। अंत में मुख्य उत्तर अलग से लिखें और एक परीक्षा टिप दें:\n\n$questionText"
        } else {
            "Solve the following question clearly step by step. Highlight the final answer clearly and add one quick exam tip:\n\n$questionText"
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

    // AI Notes Maker (Notes, Q&A, Formula Sheets, Revision Sheets, Flashcards)
    suspend fun generateNotes(
        classOrExam: String,
        subject: String,
        topic: String,
        noteType: AiNoteType,
        language: AppLanguage
    ): Pair<String, List<FlashcardItem>> {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, "$classOrExam • $subject")
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, "$classOrExam • $subject")

        val langName = if (language == AppLanguage.HI) "Hindi (Devanagari)" else "English"
        val prompt = when (noteType) {
            AiNoteType.FLASHCARDS -> """
                Create exactly 6 concise study flashcards for:
                Level/Exam: $classOrExam | Subject: $subject | Topic: $topic
                Language: $langName
                Return ONLY a valid JSON array with no markdown code fences:
                [{"front":"Question or term","back":"Short crisp answer"}]
            """.trimIndent()
            AiNoteType.SHORT_NOTES -> "Write crisp SHORT revision notes (bullet points, max ~180 words) for $classOrExam | $subject | Topic: $topic in $langName. Include key definitions and 1 exam tip."
            AiNoteType.MEDIUM_NOTES -> "Write clear MEDIUM-length structured notes (~300 words) with headings, examples, and key takeaways for $classOrExam | $subject | Topic: $topic in $langName."
            AiNoteType.DETAILED_NOTES -> "Write comprehensive DETAILED study notes with concepts, examples, step-by-step explanations, and common mistakes for $classOrExam | $subject | Topic: $topic in $langName."
            AiNoteType.IMPORTANT_QA -> "Write 6 important exam-oriented Questions & Model Answers (short + long mix) for $classOrExam | $subject | Topic: $topic in $langName."
            AiNoteType.FORMULA_SHEET -> "Create a clean FORMULA & RULES sheet with symbols, units/conditions, and 2 tiny solved examples for $classOrExam | $subject | Topic: $topic in $langName."
            AiNoteType.REVISION_SHEET -> "Create a one-page LAST-MINUTE REVISION sheet (must-remember points, traps, quick memory tricks) for $classOrExam | $subject | Topic: $topic in $langName."
        }

        val raw = runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt).text.orEmpty().trim()
        }

        if (noteType == AiNoteType.FLASHCARDS) {
            val cards = parseFlashcards(raw)
            val displayText = if (cards.isNotEmpty()) {
                cards.mapIndexed { idx, c -> "${idx + 1}. Q: ${c.front}\n   A: ${c.back}" }.joinToString("\n\n")
            } else {
                raw
            }
            return displayText to cards
        }
        return raw to emptyList()
    }

    // AI Personalized Practice Test Generator
    suspend fun generatePersonalizedQuiz(
        topic: String,
        classOrExam: String,
        language: AppLanguage,
        count: Int = 5
    ): List<QuizQuestion> {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, "$classOrExam • $topic")
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, "$classOrExam • $topic")

        val safeCount = count.coerceIn(3, 8)
        val langName = if (language == AppLanguage.HI) "Hindi (Devanagari)" else "English"
        val prompt = """
            Generate exactly $safeCount accurate multiple-choice questions for:
            Level/Exam: $classOrExam | Topic/Weak Area: $topic
            Language: $langName
            Return ONLY a valid JSON array with no markdown fences:
            [{"subject":"Short subject","question":"...","options":["A","B","C","D"],"correctIndex":0,"explanation":"..."}]
        """.trimIndent()

        val raw = runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt).text.orEmpty().trim()
        }

        return parseQuizQuestions(raw, language)
    }

    suspend fun suggestStudyPlan(
        examTitle: String,
        weakSubjects: List<String>,
        dailyMinutes: Int,
        language: AppLanguage
    ): String {
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, examTitle, AiLearningMode.SHORT_ANSWER)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, examTitle, AiLearningMode.SHORT_ANSWER)
        val weakText = weakSubjects.ifEmpty { listOf("Core Subjects") }.joinToString(", ")
        val prompt = if (language == AppLanguage.HI) {
            "लक्ष्य: $examTitle | रोज़ाना समय: $dailyMinutes मिनट | कमज़ोर विषय: $weakText। एक व्यावहारिक 7-दिवसीय रिवीज़न सुझाव बनाएँ (संक्षिप्त बुलेट्स में)।"
        } else {
            "Goal: $examTitle | Daily time: $dailyMinutes min | Weak areas: $weakText. Create a practical 7-day revision plan in crisp bullet points."
        }
        return runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt).text.orEmpty().trim()
        }
    }

    private fun stripJsonFences(raw: String): String {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw.trim()
    }

    private fun parseFlashcards(raw: String): List<FlashcardItem> = runCatching {
        val arr = JSONArray(stripJsonFences(raw))
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val f = o.optString("front").trim()
                val b = o.optString("back").trim()
                if (f.isNotEmpty() && b.isNotEmpty()) add(FlashcardItem(f, b))
            }
        }
    }.getOrDefault(emptyList())

    private fun parseQuizQuestions(raw: String, lang: AppLanguage): List<QuizQuestion> = runCatching {
        val arr = JSONArray(stripJsonFences(raw))
        buildList {
            for (i in 0 until arr.length()) {
                val o: JSONObject = arr.optJSONObject(i) ?: continue
                val qText = o.optString("question").trim()
                val subj = o.optString("subject", "Practice").trim()
                val exp = o.optString("explanation").trim()
                val optsArr = o.optJSONArray("options") ?: continue
                val options = mutableListOf<BiText>()
                for (j in 0 until optsArr.length()) {
                    val opt = optsArr.optString(j).trim()
                    if (opt.isNotEmpty()) options.add(BiText(opt, opt))
                }
                if (qText.isEmpty() || options.size < 4) continue
                val correct = o.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                add(
                    QuizQuestion(
                        id = "ai_q_${System.currentTimeMillis()}_$i",
                        track = MainTrack.SCHOOL,
                        filter = QuizFilter.MIXED,
                        subject = BiText(subj, subj),
                        prompt = BiText(qText, qText),
                        options = options.take(4),
                        correctIndex = correct,
                        explanation = BiText(
                            exp.ifBlank { "AI-generated practice explanation." },
                            exp.ifBlank { "AI द्वारा जनित अभ्यास व्याख्या।" }
                        ),
                        isAiGenerated = true
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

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
