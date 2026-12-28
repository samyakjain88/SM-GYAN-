package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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

private data class ModelCacheKey(
    val language: AppLanguage,
    val trackContext: String,
    val mode: AiLearningMode,
    val schemaKind: String = "TEXT",
    val levelTag: String = "STANDARD",
    val memoryHash: Int = 0
)

class AiTutorRepository {

    private val modelCache = object : LinkedHashMap<ModelCacheKey, Pair<GenerativeModel, GenerativeModel>>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<ModelCacheKey, Pair<GenerativeModel, GenerativeModel>>?): Boolean =
            size > 8
    }

    private fun langName(language: AppLanguage): String = when (language) {
        AppLanguage.HI -> "Hindi (Devanagari script)"
        AppLanguage.HINGLISH -> "Hinglish (natural conversational Hindi written in Roman/English letters mixed with English exam terms)"
        AppLanguage.EN -> "English"
    }

    private fun buildSystemInstruction(
        language: AppLanguage,
        trackContext: String,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        learningLevel: LearningLevel = LearningLevel.STANDARD,
        memorySummary: String? = null
    ): Content {
        val langDirective = when (language) {
            AppLanguage.HI ->
                "Always reply in clear, natural Hindi (Devanagari script), keeping mathematical formulas and key English exam terms in parentheses when helpful."
            AppLanguage.HINGLISH ->
                "Always reply in clear, friendly Hinglish (Hindi written in Roman/English script mixed naturally with English academic terms, like 'Is formula ka matlab hai...'). Keep math symbols clean."
            AppLanguage.EN ->
                "Always reply in clear, concise, student-friendly English suitable for Indian school and government exam students."
        }
        val modeDirective = when (learningMode) {
            AiLearningMode.TEACH_ME -> "Teach this topic interactively like a patient personal tutor: start with the big idea, explain with one relatable Indian real-life example, highlight the key formula/rule, then ask 1 short follow-up question to check understanding."
            AiLearningMode.EXPLAIN_SIMPLY -> "Use very simple everyday analogies and short sentences so a beginner understands immediately."
            AiLearningMode.STEP_BY_STEP -> "Break the solution into clearly numbered steps, showing every calculation and reasoning step."
            AiLearningMode.WHITEBOARD -> "Teach like a classroom whiteboard! Output clearly numbered progressive steps formatted as:\nStep 1: [Short Title]\n[Clear explanation and equation]\nStep 2: [Short Title]\n... End with a '**Key Takeaway:**' line and one quick Check question."
            AiLearningMode.SHORT_ANSWER -> "Keep the response concise and exam-ready in 3–5 bullet points or a tight paragraph."
            AiLearningMode.DETAILED_ANSWER -> "Give a thorough explanation with definitions, real-life examples, formulas, and a short summary."
            AiLearningMode.EXAM_PREP -> "Focus on high-weightage points, common mistakes, marking scheme tips, and 1 quick practice question."
            AiLearningMode.PRACTICE_WITH_ME -> "Coach interactively: give 1 focused practice question or progressive hint first, explain the core method cleanly, and invite the student to reply with their answer for feedback."
            AiLearningMode.QUICK_REVISION -> "Create a fast last-minute revision card: 4–6 crisp bullets, key formulas/dates, 1 common trap to avoid, and 1 quick memory hook."
            AiLearningMode.PRACTICE_HINTS -> "Give progressive hints to help the student think first, then share the final takeaway at the bottom."
            AiLearningMode.CHECK_UNDERSTANDING -> "Briefly summarize the concept in 2–3 lines, then ask the student 2 short diagnostic questions (1 easy, 1 conceptual) to check understanding and invite them to reply."
            AiLearningMode.ENGLISH_COACH -> "Act as a warm Spoken English & Grammar Coach for Indian students. First gently highlight any grammar/phrasing improvement in the student's message ('Better way: ...'), then reply naturally in simple spoken English with 1 follow-up speaking prompt."
        }
        val levelDirective = com.example.core.PersonalizationEngine.learningLevelDirective(learningLevel)
        val memoryPart = if (!memorySummary.isNullOrBlank()) {
            "Previous study sessions (student opted in to memory): ${memorySummary.take(420)}. Reference gently only when relevant. "
        } else ""
        return content {
            text(
                "You are SM GYAN AI Teacher, an expert, encouraging Indian educator covering " +
                    "Classes 1–12 (MP Board, CBSE & Other State Boards) and Government Exams (UPSC, MPPSC, SSC, Railway, Banking, Police, Army, MP Patwari, MP Group 2 & 4, Teaching Exams). " +
                    "Student context: $trackContext. " +
                    "$levelDirective " +
                    memoryPart +
                    "$langDirective " +
                    "$modeDirective " +
                    "Formatting rules: Use clean Markdown headings (##), **bold** key terms, bullet lists, and numbered steps. " +
                    "Write math equations clearly using readable Unicode symbols (x², x³, √, π, ×, ÷, ≤, ≥, ≠, ≈, →, θ) on separate lines without raw LaTeX delimiters like $$ or \\frac. " +
                    "If you are uncertain about any official date, notification, or ambiguous reading, honestly state your uncertainty instead of inventing facts."
            )
        }
    }

    private fun createTextPair(
        language: AppLanguage,
        trackContext: String,
        mode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        learningLevel: LearningLevel = LearningLevel.STANDARD,
        memorySummary: String? = null
    ): Pair<GenerativeModel, GenerativeModel> {
        val useFastFirst = mode == AiLearningMode.SHORT_ANSWER ||
            mode == AiLearningMode.PRACTICE_HINTS ||
            mode == AiLearningMode.QUICK_REVISION
        val cleanMem = memorySummary?.trim().orEmpty()
        val key = ModelCacheKey(
            language = language,
            trackContext = trackContext,
            mode = mode,
            schemaKind = if (useFastFirst) "TEXT_FAST" else "TEXT",
            levelTag = learningLevel.id,
            memoryHash = cleanMem.hashCode()
        )
        synchronized(modelCache) {
            modelCache[key]?.let { return it }
            val sys = buildSystemInstruction(language, trackContext, mode, learningLevel, cleanMem.ifBlank { null })
            val hydrogen = Firebase.ai.generativeModel(
                modelName = PRIMARY_MODEL,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                },
                systemInstruction = sys
            )
            val flashLite = Firebase.ai.generativeModel(
                modelName = FALLBACK_MODEL,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
                },
                systemInstruction = sys
            )
            val pair = if (useFastFirst) Pair(flashLite, hydrogen) else Pair(hydrogen, flashLite)
            modelCache[key] = pair
            return pair
        }
    }

    private fun createJsonPair(
        language: AppLanguage,
        trackContext: String,
        schemaKind: String,
        schema: Schema
    ): Pair<GenerativeModel, GenerativeModel> {
        val key = ModelCacheKey(language, trackContext, AiLearningMode.STEP_BY_STEP, schemaKind)
        synchronized(modelCache) {
            modelCache[key]?.let { return it }
            val sys = buildSystemInstruction(language, trackContext, AiLearningMode.STEP_BY_STEP)
            val pair = Pair(
                Firebase.ai.generativeModel(
                    modelName = PRIMARY_MODEL,
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = schema
                        maxOutputTokens = 4096
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
                    },
                    systemInstruction = sys
                ),
                Firebase.ai.generativeModel(
                    modelName = FALLBACK_MODEL,
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        responseSchema = schema
                        maxOutputTokens = 4096
                        thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
                    },
                    systemInstruction = sys
                )
            )
            modelCache[key] = pair
            return pair
        }
    }

    private val flashcardsSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "cards" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "front" to Schema.string(description = "Question, formula name, or key term"),
                            "back" to Schema.string(description = "Crisp, accurate answer or definition")
                        )
                    ),
                    description = "Exactly 6 study flashcards"
                )
            )
        )
    }

    private val quizSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "subject" to Schema.string(description = "Short subject name"),
                            "question" to Schema.string(description = "Clear MCQ prompt"),
                            "options" to Schema.array(
                                items = Schema.string(),
                                description = "Exactly 4 distinct answer options"
                            ),
                            "correctIndex" to Schema.integer(description = "Zero-based index of the correct option (0-3)"),
                            "explanation" to Schema.string(description = "Short step-by-step explanation")
                        )
                    )
                )
            )
        )
    }

    private val importantQuestionsSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "items" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "type" to Schema.string(description = "One of: SHORT_ANSWER, LONG_ANSWER, MCQ, REVISION, FORMULA_DEFINITION, COMMON_MISTAKE"),
                            "question" to Schema.string(description = "Clear exam-style practice question"),
                            "answer" to Schema.string(description = "Model answer or formula explanation"),
                            "explanation" to Schema.string(description = "Brief concept explanation or tip"),
                            "marks" to Schema.integer(description = "Suggested practice marks (1-5)"),
                            "options" to Schema.array(
                                items = Schema.string(),
                                description = "4 options if type is MCQ, else empty array"
                            ),
                            "correctIndex" to Schema.integer(description = "0-3 if MCQ, else 0")
                        )
                    ),
                    description = "5 structured practice questions"
                )
            )
        )
    }

    private val mindMapSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "centralTopic" to Schema.string(description = "Main topic title"),
                "branches" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Branch subtopic heading"),
                            "points" to Schema.array(
                                items = Schema.string(),
                                description = "2 to 4 crisp bullet facts under this branch"
                            )
                        )
                    ),
                    description = "4 to 6 main conceptual branches"
                )
            )
        )
    }

    private val modelPaperSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Practice model paper title"),
                "durationMinutes" to Schema.integer(description = "Suggested duration in minutes"),
                "sections" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "sectionTitle" to Schema.string(description = "e.g. Section A - Very Short Answer"),
                            "marksEach" to Schema.integer(description = "Marks per question"),
                            "questions" to Schema.array(
                                items = Schema.string(),
                                description = "Clear exam-style practice questions"
                            )
                        )
                    ),
                    description = "3 to 4 sections (Objective/Short/Long)"
                )
            )
        )
    }

    private val descriptiveEvalSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "score" to Schema.integer(description = "Marks awarded from 0 to maxMarks"),
                "feedbackSummary" to Schema.string(description = "Concise overall evaluation"),
                "strengths" to Schema.array(
                    items = Schema.string(),
                    description = "What the student wrote well"
                ),
                "mistakesToFix" to Schema.array(
                    items = Schema.string(),
                    description = "Specific gaps or mistakes to fix"
                ),
                "improvedModelAnswer" to Schema.string(description = "Ideal exam-ready model answer")
            )
        )
    }

    private val dailyDigestSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "currentAffairs" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "headline" to Schema.string(description = "Concise topic or current-awareness headline"),
                            "summary" to Schema.string(description = "1-2 sentence exam-relevant explanation"),
                            "category" to Schema.string(description = "India, MP, Economy, Science, Polity, or Sports")
                        )
                    ),
                    description = "Exactly 4 India / MP / World current awareness points relevant for exams"
                ),
                "gkItems" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(description = "Crisp static GK question"),
                            "answer" to Schema.string(description = "Short accurate answer"),
                            "explanation" to Schema.string(description = "1-line memory hook or explanation")
                        )
                    ),
                    description = "Exactly 4 high-yield static GK Q&A items"
                ),
                "vocabItems" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "word" to Schema.string(description = "Useful English exam vocabulary word"),
                            "meaning" to Schema.string(description = "Clear English meaning"),
                            "hindiMeaning" to Schema.string(description = "Simple Hindi meaning"),
                            "example" to Schema.string(description = "Short natural example sentence")
                        )
                    ),
                    description = "Exactly 4 English-Hindi vocabulary words useful for School & SSC/Banking"
                )
            )
        )
    }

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
        pair: Pair<GenerativeModel, GenerativeModel>,
        block: suspend (GenerativeModel) -> T
    ): T {
        val (primary, fallback) = pair
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ($PRIMARY_MODEL) timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model ($PRIMARY_MODEL) hit transient failure; failing over to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Ensures Gemini startChat history always begins with a user turn and strictly alternates
     * user -> model turns, ending on a model turn (or empty). Prevents HTTP 400 after failed retries.
     */
    internal fun buildSafeChatHistory(messages: List<AiChatMessage>, maxItems: Int = 12): List<Content> {
        val recent = messages.filter { it.text.isNotBlank() }.takeLast(maxItems)
        val cleaned = mutableListOf<AiChatMessage>()
        for (msg in recent) {
            val isModel = msg.role == ChatRole.MODEL.id
            if (cleaned.isEmpty()) {
                if (!isModel) cleaned.add(msg)
            } else {
                val prevIsModel = cleaned.last().role == ChatRole.MODEL.id
                if (prevIsModel != isModel) {
                    cleaned.add(msg)
                } else {
                    // Replace consecutive same-role message with the latest one so turns stay alternating
                    cleaned[cleaned.lastIndex] = msg
                }
            }
        }
        if (cleaned.isNotEmpty() && cleaned.last().role != ChatRole.MODEL.id) {
            cleaned.removeAt(cleaned.lastIndex)
        }
        return cleaned.map { msg ->
            val role = if (msg.role == ChatRole.MODEL.id) "model" else "user"
            content(role) { text(msg.text) }
        }
    }

    private suspend fun collectStream(
        model: GenerativeModel,
        prompt: Content,
        onPartialText: ((String) -> Unit)? = null
    ): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onPartialText?.invoke(buffer.toString())
            }
        }
        return buffer.toString().trim()
    }

    suspend fun streamChatReply(
        historyMessages: List<AiChatMessage>,
        userPrompt: String,
        trackContext: String,
        language: AppLanguage,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        learningLevel: LearningLevel = LearningLevel.STANDARD,
        memorySummary: String? = null,
        onPartialText: (String) -> Unit
    ): String {
        val pair = createTextPair(language, trackContext, learningMode, learningLevel, memorySummary)
        val history = buildSafeChatHistory(historyMessages)

        return runWithFallback(pair) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun generateFlashcardsFromNote(
        noteTitle: String,
        subject: String,
        noteContent: String,
        language: AppLanguage
    ): List<FlashcardItem> {
        val ctx = "$subject • Flashcards from Saved Note"
        val pair = createJsonPair(language, ctx, "FLASHCARDS", flashcardsSchema)
        val lang = langName(language)
        val excerpt = noteContent.trim().take(2600)
        val prompt = content {
            text(
                "Create exactly 6 concise, accurate study flashcards strictly from the student's saved note below.\n" +
                    "Title: $noteTitle | Subject: $subject | Language: $lang\n\n" +
                    "Saved Note Content:\n$excerpt"
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseFlashcards(rawJson)
    }

    // Step 1 of Photo Solver: Extract printed/handwritten text or diagram labels via multimodal call
    suspend fun extractQuestionTextFromPhoto(
        bitmap: Bitmap,
        language: AppLanguage,
        mode: PhotoSolveMode = PhotoSolveMode.GENERAL
    ): String {
        val scaled = scaleBitmapSafely(bitmap, maxSide = 1280)
        // Always use Hydrogen-first pair for multimodal accuracy
        val pair = createTextPair(language, "PHOTO_OCR_${mode.id}", AiLearningMode.STEP_BY_STEP)

        val ocrInstruction = when (mode) {
            PhotoSolveMode.MATH_EQUATION ->
                "Carefully transcribe EVERY mathematical equation, symbol, fraction, exponent, and printed/handwritten word visible in this image. " +
                    "Use clean Unicode math (x², x³, √, π, ×, ÷, ≤, ≥, θ, ∫, =). Write [unclear] where unreadable. Do NOT solve yet."
            PhotoSolveMode.SCIENCE_DIAGRAM ->
                "Describe the science diagram shown in this image accurately: list visible parts/labels, arrows/flow direction, and any question printed with it. " +
                    "Write [unclear] for unreadable labels. Do NOT answer yet."
            PhotoSolveMode.GENERAL ->
                "Transcribe ONLY the exact question text visible in this image (printed or handwritten). " +
                    "Preserve math expressions clearly using plain readable symbols (like x², √2, 1/2, π, θ). " +
                    "If parts are blurry or unreadable, write [unclear] where needed. Do NOT solve the question yet."
        }

        val ocrPrompt = content {
            image(scaled)
            text(ocrInstruction)
        }

        return runWithFallback(pair) { model ->
            collectStream(model, ocrPrompt)
        }
    }

    // Step 2 of Photo Solver: Solve verified/edited question text step-by-step
    suspend fun solveQuestionTextStream(
        questionText: String,
        trackContext: String,
        language: AppLanguage,
        learningMode: AiLearningMode = AiLearningMode.STEP_BY_STEP,
        photoMode: PhotoSolveMode = PhotoSolveMode.GENERAL,
        onPartialText: (String) -> Unit
    ): String {
        val pair = createTextPair(language, trackContext, learningMode)

        val modeHint = when (photoMode) {
            PhotoSolveMode.MATH_EQUATION -> "Show every algebraic/arithmetic step cleanly on its own line, verify the result by substitution if applicable."
            PhotoSolveMode.SCIENCE_DIAGRAM -> "Explain each labelled component, its function/process, and directly answer the diagram question."
            PhotoSolveMode.GENERAL -> "Explain clearly step by step."
        }
        val promptText = when (language) {
            AppLanguage.HI ->
                "नीचे दिए गए प्रश्न को स्पष्ट चरण-दर-चरण हल करें। ($modeHint) मुख्य समीकरण अलग पंक्ति में लिखें, अंत में **अंतिम उत्तर** अलग से दर्शाएँ और एक परीक्षा टिप दें:\n\n$questionText"
            AppLanguage.HINGLISH ->
                "Niche diye gaye question ko clear step-by-step solve karo. ($modeHint) Key equations alag line me likho, end me **Final Answer** highlight karo aur 1 exam tip do:\n\n$questionText"
            AppLanguage.EN ->
                "Solve the following question clearly step by step. ($modeHint) Put key equations on separate lines, highlight the **Final Answer**, and add one quick exam tip:\n\n$questionText"
        }

        return runWithFallback(pair) { model ->
            collectStream(model, content { text(promptText) }, onPartialText)
        }
    }

    // Generate similar practice MCQs from a solved doubt
    suspend fun generateSimilarQuestions(
        questionText: String,
        trackContext: String,
        language: AppLanguage,
        count: Int = 3
    ): List<QuizQuestion> {
        val pair = createJsonPair(language, trackContext, "SIMILAR_QS", quizSchema)
        val safeCount = count.coerceIn(2, 5)
        val lang = langName(language)
        val prompt = content {
            text(
                "Create exactly $safeCount similar practice multiple-choice questions based on the same concept as:\n\"$questionText\"\n" +
                    "Context: $trackContext | Language: $lang. " +
                    "Provide 4 distinct options per question, correctIndex (0-3), and a crisp explanation."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseQuizQuestions(rawJson)
    }

    // AI Notes Maker (Notes, Summary, Worksheet, Q&A, Formula/Revision Sheets, Mind Map text, Flashcards)
    suspend fun generateNotes(
        classOrExam: String,
        subject: String,
        topic: String,
        noteType: AiNoteType,
        language: AppLanguage
    ): Pair<String, List<FlashcardItem>> {
        val ctx = "$classOrExam • $subject"
        val lang = langName(language)

        if (noteType == AiNoteType.FLASHCARDS) {
            val pair = createJsonPair(language, ctx, "FLASHCARDS", flashcardsSchema)
            val prompt = content {
                text(
                    "Create exactly 6 concise study flashcards for:\n" +
                        "Level/Exam: $classOrExam | Subject: $subject | Topic: $topic\n" +
                        "Language: $lang"
                )
            }
            val rawJson = runWithFallback(pair) { model ->
                collectStream(model, prompt)
            }
            val cards = parseFlashcards(rawJson)
            if (cards.isEmpty()) return "" to emptyList()
            val displayText = cards.mapIndexed { idx, c -> "${idx + 1}. **Q:** ${c.front}\n   **A:** ${c.back}" }.joinToString("\n\n")
            return displayText to cards
        }

        val modeForNote = when (noteType) {
            AiNoteType.SHORT_NOTES, AiNoteType.CHAPTER_SUMMARY -> AiLearningMode.SHORT_ANSWER
            else -> AiLearningMode.DETAILED_ANSWER
        }
        val pair = createTextPair(language, ctx, modeForNote)
        val promptText = when (noteType) {
            AiNoteType.SHORT_NOTES -> "Write crisp SHORT revision notes (bullet points, max ~180 words) for $classOrExam | $subject | Topic: $topic in $lang. Include key definitions and 1 exam tip."
            AiNoteType.MEDIUM_NOTES -> "Write clear MEDIUM-length structured notes (~300 words) with Markdown headings, examples, and key takeaways for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.DETAILED_NOTES -> "Write comprehensive DETAILED study notes with concepts, real-life examples, step-by-step explanations, and common mistakes for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.CHAPTER_SUMMARY -> "Write a punchy CHAPTER SUMMARY covering the big idea, 5 key points, important terms, and 1 quick self-check question for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.IMPORTANT_QA -> "Write 6 important exam-oriented PRACTICE Questions & Model Answers (short + long mix) for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.FORMULA_SHEET -> "Create a clean FORMULA & RULES sheet with symbols, units/conditions, and 2 tiny solved examples for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.REVISION_SHEET -> "Create a one-page LAST-MINUTE REVISION sheet (must-remember points, traps, quick memory tricks) for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.PRACTICE_WORKSHEET -> "Create a structured PRACTICE WORKSHEET for $classOrExam | $subject | Topic: $topic in $lang with: 3 MCQs, 2 Fill-in-the-blanks, 2 Short Answer questions, 1 Application question, followed by a brief Answer Key at the bottom."
            AiNoteType.MIND_MAP -> "Create a clean hierarchical text MIND MAP outline (Central Topic → 5 Branches → sub-bullets) for $classOrExam | $subject | Topic: $topic in $lang."
            AiNoteType.FLASHCARDS -> ""
        }

        val text = runWithFallback(pair) { model ->
            collectStream(model, content { text(promptText) })
        }
        return text to emptyList()
    }

    // Structured AI Mind Map generator
    suspend fun generateMindMap(
        topic: String,
        subject: String,
        classLevel: Int,
        language: AppLanguage
    ): MindMapData? {
        val ctx = "Class $classLevel • $subject"
        val pair = createJsonPair(language, ctx, "MIND_MAP", mindMapSchema)
        val lang = langName(language)
        val prompt = content {
            text(
                "Create a structured visual mind map for:\n" +
                    "Class: $classLevel | Subject: $subject | Topic: $topic | Language: $lang\n" +
                    "Provide 4 to 6 branches, each with 2 to 4 crisp, memorable bullet points."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseMindMap(rawJson, subject, classLevel)
    }

    // Structured AI Model Paper generator (explicitly labelled AI Practice)
    suspend fun generateModelPaper(
        board: BoardType,
        classLevel: Int,
        subject: String,
        totalMarks: Int = 80,
        language: AppLanguage
    ): AiModelPaper? {
        val boardName = when (board) {
            BoardType.CBSE -> "CBSE"
            BoardType.MP_BOARD -> "MP Board"
            BoardType.OTHER -> "State Board / General"
        }
        val ctx = "$boardName • Class $classLevel • $subject"
        val pair = createJsonPair(language, ctx, "MODEL_PAPER", modelPaperSchema)
        val lang = langName(language)
        val safeMarks = totalMarks.coerceIn(20, 100)
        val prompt = content {
            text(
                "Create an exam-style PRACTICE model question paper (NOT an official exam paper):\n" +
                    "Board: $boardName | Class: $classLevel | Subject: $subject | Target Marks: $safeMarks | Language: $lang\n" +
                    "Organize into 3 to 4 realistic sections (e.g., Objective, Short Answer, Long Answer) with clear marks per question."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseModelPaper(rawJson, board, classLevel, subject, safeMarks)
    }

    // Automatic Descriptive Answer Evaluation
    suspend fun evaluateDescriptiveAnswer(
        question: String,
        studentAnswer: String,
        maxMarks: Int = 5,
        language: AppLanguage
    ): DescriptiveEvaluation? {
        val safeMax = maxMarks.coerceIn(1, 20)
        val pair = createJsonPair(language, "DESCRIPTIVE_EVAL", "DESC_EVAL", descriptiveEvalSchema)
        val lang = langName(language)
        val prompt = content {
            text(
                "Evaluate this student's descriptive exam answer fairly out of $safeMax marks.\n" +
                    "Language for feedback: $lang\n" +
                    "Question: $question\n" +
                    "Student Answer: $studentAnswer\n" +
                    "Give a numeric score (0-$safeMax), concise summary, strengths, specific mistakesToFix, and an improvedModelAnswer."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseDescriptiveEvaluation(rawJson, question, studentAnswer, safeMax)
    }

    // AI Personalized Practice Test Generator using structured JSON schema
    suspend fun generatePersonalizedQuiz(
        topic: String,
        classOrExam: String,
        language: AppLanguage,
        count: Int = 5
    ): List<QuizQuestion> {
        val ctx = "$classOrExam • $topic"
        val pair = createJsonPair(language, ctx, "QUIZ", quizSchema)
        val safeCount = count.coerceIn(3, 8)
        val lang = langName(language)
        val prompt = content {
            text(
                "Generate exactly $safeCount accurate multiple-choice questions for:\n" +
                    "Level/Exam: $classOrExam | Topic/Weak Area: $topic\n" +
                    "Language: $lang. Each question must have exactly 4 distinct options and a clear short explanation."
            )
        }

        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseQuizQuestions(rawJson)
    }

    // AI Important Question Generator (Practice Only — never claims guaranteed exam appearance)
    suspend fun generateImportantQuestions(
        board: BoardType,
        classLevel: Int,
        subject: String,
        chapter: String,
        language: AppLanguage,
        count: Int = 5
    ): List<ImportantQuestionItem> {
        val boardName = when (board) {
            BoardType.CBSE -> "CBSE"
            BoardType.MP_BOARD -> "MP Board"
            BoardType.OTHER -> "Other Board"
        }
        val ctx = "$boardName • Class $classLevel • $subject • $chapter"
        val pair = createJsonPair(language, ctx, "IMPORTANT_QS", importantQuestionsSchema)
        val safeCount = count.coerceIn(3, 6)
        val lang = langName(language)
        val prompt = content {
            text(
                "Generate exactly $safeCount high-value PRACTICE questions for:\n" +
                    "Board: $boardName | Class: $classLevel | Subject: $subject | Chapter: $chapter\n" +
                    "Language: $lang\n" +
                    "Include a helpful mix of SHORT_ANSWER, LONG_ANSWER, MCQ (with 4 distinct options), FORMULA_DEFINITION, and COMMON_MISTAKE.\n" +
                    "Do NOT claim any question is guaranteed to appear in an official board exam. Label purely for practice."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseImportantQuestions(rawJson, board, classLevel, subject, chapter)
    }

    suspend fun suggestStudyPlan(
        examTitle: String,
        weakSubjects: List<String>,
        dailyMinutes: Int,
        language: AppLanguage
    ): String {
        val pair = createTextPair(language, examTitle, AiLearningMode.SHORT_ANSWER)
        val weakText = weakSubjects.ifEmpty { listOf("Core Subjects") }.joinToString(", ")
        val promptText = when (language) {
            AppLanguage.HI ->
                "लक्ष्य: $examTitle | रोज़ाना समय: $dailyMinutes मिनट | कमज़ोर विषय: $weakText। एक व्यावहारिक 7-दिवसीय रिवीज़न सुझाव बनाएँ (संक्षिप्त बुलेट्स में)।"
            AppLanguage.HINGLISH ->
                "Goal: $examTitle | Daily time: $dailyMinutes min | Weak subjects: $weakText. Ek practical 7-day revision plan crisp bullets me banao."
            AppLanguage.EN ->
                "Goal: $examTitle | Daily time: $dailyMinutes min | Weak areas: $weakText. Create a practical 7-day revision plan in crisp bullet points."
        }
        return runWithFallback(pair) { model ->
            collectStream(model, content { text(promptText) })
        }
    }

    // Real Gemini Daily Learning Digest: Current Affairs + Static GK + Vocabulary (cached locally by date)
    suspend fun generateDailyDigest(
        dateKey: String,
        language: AppLanguage
    ): DailyDigest? {
        val pair = createJsonPair(language, "DAILY_DIGEST_$dateKey", "DAILY_DIGEST", dailyDigestSchema)
        val lang = langName(language)
        val prompt = content {
            text(
                "Create a structured Daily Learning Digest for Indian school and government exam students on date $dateKey in $lang.\n" +
                    "1) currentAffairs: exactly 4 factual, evergreen/verified India, MP, Science, Economy, or Polity awareness briefs relevant to UPSC/MPPSC/SSC/Railway/Banking. Do NOT fabricate fake dates, fake scores, or unverified breaking headlines—if a recent date is uncertain, focus on verifiable constitutional/policy/science/scheme facts and mention 'Verify latest official notification'.\n" +
                    "2) gkItems: exactly 4 high-yield static GK questions with exact answers and a 1-line explanation.\n" +
                    "3) vocabItems: exactly 4 useful English vocabulary words with clear English meaning, Hindi meaning, and 1 short example sentence."
            )
        }
        val rawJson = runWithFallback(pair) { model ->
            collectStream(model, prompt)
        }
        return parseDailyDigest(rawJson, dateKey, language)
    }

    internal fun parseFlashcards(raw: String): List<FlashcardItem> = runCatching {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("{")) {
            JSONObject(trimmed).optJSONArray("cards") ?: JSONArray()
        } else {
            JSONArray(trimmed)
        }
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val f = o.optString("front").trim()
                val b = o.optString("back").trim()
                if (f.isNotEmpty() && b.isNotEmpty()) add(FlashcardItem(f, b))
            }
        }
    }.getOrDefault(emptyList())

    internal fun parseQuizQuestions(raw: String): List<QuizQuestion> = runCatching {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("{")) {
            JSONObject(trimmed).optJSONArray("questions") ?: JSONArray()
        } else {
            JSONArray(trimmed)
        }
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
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

    internal fun parseImportantQuestions(
        raw: String,
        board: BoardType,
        classLevel: Int,
        subject: String,
        chapter: String
    ): List<ImportantQuestionItem> = runCatching {
        val trimmed = raw.trim()
        val arr = if (trimmed.startsWith("{")) {
            JSONObject(trimmed).optJSONArray("items") ?: JSONArray()
        } else {
            JSONArray(trimmed)
        }
        val stamp = System.currentTimeMillis()
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val qText = o.optString("question").trim()
                val aText = o.optString("answer").trim()
                if (qText.isEmpty() || aText.isEmpty()) continue
                val type = ImportantQuestionType.fromRaw(o.optString("type"))
                val exp = o.optString("explanation").trim()
                val marks = o.optInt("marks", 2).coerceIn(1, 6)
                val optsArr = o.optJSONArray("options")
                val options = mutableListOf<BiText>()
                if (optsArr != null) {
                    for (j in 0 until optsArr.length()) {
                        val opt = optsArr.optString(j).trim()
                        if (opt.isNotEmpty()) options.add(BiText(opt, opt))
                    }
                }
                val validCorrect = if (options.isNotEmpty()) {
                    o.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
                } else {
                    0
                }
                add(
                    ImportantQuestionItem(
                        id = "ai_imp_${stamp}_$i",
                        board = board,
                        classLevel = classLevel,
                        subject = BiText(subject, subject),
                        chapter = BiText(chapter, chapter),
                        type = type,
                        question = BiText(qText, qText),
                        answer = BiText(aText, aText),
                        explanation = BiText(exp, exp),
                        options = if (type == ImportantQuestionType.MCQ) options.take(4) else emptyList(),
                        correctIndex = validCorrect,
                        marks = marks,
                        provenance = ContentProvenance.AI_PRACTICE,
                        sourceLabel = "AI Practice • Not Guaranteed in Exam"
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    internal fun parseMindMap(
        raw: String,
        subject: String,
        classLevel: Int
    ): MindMapData? = runCatching {
        val obj = JSONObject(raw.trim())
        val central = obj.optString("centralTopic").trim()
        if (central.isEmpty()) return null
        val arr = obj.optJSONArray("branches") ?: JSONArray()
        val branches = buildList {
            for (i in 0 until arr.length()) {
                val b = arr.optJSONObject(i) ?: continue
                val title = b.optString("title").trim()
                if (title.isEmpty()) continue
                val ptsArr = b.optJSONArray("points") ?: JSONArray()
                val pts = buildList {
                    for (j in 0 until ptsArr.length()) {
                        val p = ptsArr.optString(j).trim()
                        if (p.isNotEmpty()) add(p)
                    }
                }
                add(MindMapBranch(title = title, points = pts))
            }
        }
        if (branches.isEmpty()) return null
        MindMapData(
            id = "mm_${System.currentTimeMillis()}",
            centralTopic = central,
            subject = subject,
            classLevel = classLevel,
            branches = branches
        )
    }.getOrNull()

    internal fun parseModelPaper(
        raw: String,
        board: BoardType,
        classLevel: Int,
        subject: String,
        totalMarks: Int
    ): AiModelPaper? = runCatching {
        val obj = JSONObject(raw.trim())
        val title = obj.optString("title").trim()
        if (title.isEmpty()) return null
        val duration = obj.optInt("durationMinutes", 180).coerceIn(20, 240)
        val arr = obj.optJSONArray("sections") ?: JSONArray()
        val sections = buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val sTitle = s.optString("sectionTitle").trim()
                val marksEach = s.optInt("marksEach", 2).coerceIn(1, 20)
                val qArr = s.optJSONArray("questions") ?: JSONArray()
                val qs = buildList {
                    for (j in 0 until qArr.length()) {
                        val q = qArr.optString(j).trim()
                        if (q.isNotEmpty()) add(q)
                    }
                }
                if (sTitle.isNotEmpty() && qs.isNotEmpty()) {
                    add(AiModelPaperSection(sectionTitle = sTitle, marksEach = marksEach, questions = qs))
                }
            }
        }
        if (sections.isEmpty()) return null
        AiModelPaper(
            id = "mp_${System.currentTimeMillis()}",
            title = title,
            board = board,
            classLevel = classLevel,
            subject = subject,
            durationMinutes = duration,
            totalMarks = totalMarks,
            sections = sections,
            provenance = ContentProvenance.AI_PRACTICE
        )
    }.getOrNull()

    internal fun parseDescriptiveEvaluation(
        raw: String,
        question: String,
        studentAnswer: String,
        maxMarks: Int
    ): DescriptiveEvaluation? = runCatching {
        val obj = JSONObject(raw.trim())
        val score = obj.optInt("score", 0).coerceIn(0, maxMarks)
        val summary = obj.optString("feedbackSummary").trim()
        val modelAnswer = obj.optString("improvedModelAnswer").trim()
        val sArr = obj.optJSONArray("strengths") ?: JSONArray()
        val strengths = buildList {
            for (i in 0 until sArr.length()) {
                val v = sArr.optString(i).trim()
                if (v.isNotEmpty()) add(v)
            }
        }
        val mArr = obj.optJSONArray("mistakesToFix") ?: JSONArray()
        val mistakes = buildList {
            for (i in 0 until mArr.length()) {
                val v = mArr.optString(i).trim()
                if (v.isNotEmpty()) add(v)
            }
        }
        if (summary.isEmpty() && modelAnswer.isEmpty()) return null
        DescriptiveEvaluation(
            question = question,
            studentAnswer = studentAnswer,
            score = score,
            maxMarks = maxMarks,
            strengths = strengths,
            mistakesToFix = mistakes,
            improvedModelAnswer = modelAnswer,
            feedbackSummary = summary
        )
    }.getOrNull()

    internal fun parseDailyDigest(
        raw: String,
        dateKey: String,
        language: AppLanguage
    ): DailyDigest? = runCatching {
        val obj = JSONObject(raw.trim())
        val affairsArr = obj.optJSONArray("currentAffairs") ?: JSONArray()
        val affairs = buildList {
            for (i in 0 until affairsArr.length()) {
                val o = affairsArr.optJSONObject(i) ?: continue
                val headline = o.optString("headline").trim()
                val summary = o.optString("summary").trim()
                if (headline.isNotEmpty() && summary.isNotEmpty()) {
                    add(
                        DailyCurrentAffair(
                            headline = headline,
                            summary = summary,
                            category = o.optString("category", "India").trim().ifBlank { "India" }
                        )
                    )
                }
            }
        }
        val gkArr = obj.optJSONArray("gkItems") ?: JSONArray()
        val gks = buildList {
            for (i in 0 until gkArr.length()) {
                val o = gkArr.optJSONObject(i) ?: continue
                val q = o.optString("question").trim()
                val a = o.optString("answer").trim()
                if (q.isNotEmpty() && a.isNotEmpty()) {
                    add(
                        DailyGkItem(
                            question = q,
                            answer = a,
                            explanation = o.optString("explanation").trim()
                        )
                    )
                }
            }
        }
        val vocabArr = obj.optJSONArray("vocabItems") ?: JSONArray()
        val vocabs = buildList {
            for (i in 0 until vocabArr.length()) {
                val o = vocabArr.optJSONObject(i) ?: continue
                val w = o.optString("word").trim()
                val m = o.optString("meaning").trim()
                if (w.isNotEmpty() && m.isNotEmpty()) {
                    add(
                        DailyVocabItem(
                            word = w,
                            meaning = m,
                            hindiMeaning = o.optString("hindiMeaning").trim(),
                            example = o.optString("example").trim()
                        )
                    )
                }
            }
        }
        if (affairs.isEmpty() && gks.isEmpty() && vocabs.isEmpty()) return null
        DailyDigest(
            dateKey = dateKey,
            language = language.code,
            currentAffairs = affairs,
            gkItems = gks,
            vocabItems = vocabs,
            generatedAtMs = System.currentTimeMillis()
        )
    }.getOrNull()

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
