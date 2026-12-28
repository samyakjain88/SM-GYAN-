package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalWorkspaceSnapshot(
    val preferences: StudentPreferences = StudentPreferences(),
    val chapterProgress: List<ChapterProgress> = emptyList(),
    val offlineChapterIds: Set<String> = emptySet(),
    val quizAttempts: List<QuizAttempt> = emptyList(),
    val weakTopics: Map<String, WeakTopicStat> = emptyMap(),
    val incorrectQuestionIds: Set<String> = emptySet(),
    val timetableSlots: List<TimetableSlot> = emptyList(),
    val examGoals: List<ExamGoal> = emptyList(),
    val solvedDoubts: List<SolvedDoubt> = emptyList(),
    val chatThreads: List<ChatThread> = emptyList(),
    val savedAiNotes: List<SavedAiNote> = emptyList(),
    val savedMindMaps: List<MindMapData> = emptyList(),
    val savedModelPapers: List<AiModelPaper> = emptyList(),
    val savedRevisionQuestions: List<SavedRevisionQuestion> = emptyList(),
    val customImportantQuestions: List<ImportantQuestionItem> = emptyList(),
    val customTestSeries: List<CustomTestSeries> = emptyList(),
    val feedbackItems: List<UserFeedbackItem> = emptyList(),
    val announcements: List<AdminAnnouncement> = emptyList(),
    val reports: List<QuestionReport> = emptyList(),
    val customLessons: List<CustomAdminLesson> = emptyList(),
    val savedAiAnswers: List<SavedAiAnswer> = emptyList(),
    val dailyDigest: DailyDigest? = null
)

class LocalGyanStore(context: Context) {
    private val storeFile = File(context.applicationContext.filesDir, "smgyan_workspace_v2.json")

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    @Synchronized
    fun load(): LocalWorkspaceSnapshot {
        if (!storeFile.exists()) return defaultSeededSnapshot()
        return runCatching {
            val root = JSONObject(storeFile.readText())
            val prefsObj = root.optJSONObject("preferences") ?: JSONObject()
            val today = todayKey()
            val savedUsageDate = prefsObj.optString("aiUsageDateKey", "")
            val prefs = StudentPreferences(
                onboardingCompleted = prefsObj.optBoolean("onboardingCompleted", false),
                darkMode = prefsObj.optBoolean("darkMode", false),
                language = AppLanguage.fromCode(prefsObj.optString("language", "EN")),
                displayName = prefsObj.optString("displayName", "SM GYAN Learner").ifBlank { "SM GYAN Learner" },
                selectedClass = prefsObj.optInt("selectedClass", 10).coerceIn(1, 12),
                selectedBoard = BoardType.fromRaw(prefsObj.optString("selectedBoard", "MP_BOARD")),
                selectedStream = StudyStream.fromRaw(prefsObj.optString("selectedStream", "GENERAL")),
                targetGovtExam = GovtExamCategory.fromRaw(prefsObj.optString("targetGovtExam", "SSC")),
                dailyAiLimit = prefsObj.optInt("dailyAiLimit", 25).coerceIn(1, 500),
                aiRequestsToday = if (savedUsageDate == today) prefsObj.optInt("aiRequestsToday", 0) else 0,
                aiUsageDateKey = today,
                xpPoints = prefsObj.optInt("xpPoints", 0).coerceAtLeast(0),
                streakCount = prefsObj.optInt("streakCount", 0).coerceAtLeast(0),
                lastQuizDate = prefsObj.optString("lastQuizDate", ""),
                lastDailyChallengeDate = prefsObj.optString("lastDailyChallengeDate", ""),
                reminderEnabled = prefsObj.optBoolean("reminderEnabled", false),
                reminderHour = prefsObj.optInt("reminderHour", 19).coerceIn(0, 23),
                reminderMinute = prefsObj.optInt("reminderMinute", 0).coerceIn(0, 59),
                leaderboardOptIn = prefsObj.optBoolean("leaderboardOptIn", false),
                lastStudiedChapterId = prefsObj.optString("lastStudiedChapterId", ""),
                aiMemoryEnabled = prefsObj.optBoolean("aiMemoryEnabled", false),
                aiMemorySummary = prefsObj.optString("aiMemorySummary", ""),
                learningLevel = LearningLevel.fromRaw(prefsObj.optString("learningLevel", "AUTO")),
                missionDateKey = prefsObj.optString("missionDateKey", ""),
                missionChapterRevised = prefsObj.optBoolean("missionChapterRevised", false),
                missionWeakPracticed = prefsObj.optBoolean("missionWeakPracticed", false),
                referralCode = prefsObj.optString("referralCode", ""),
                sharedResultsCount = prefsObj.optInt("sharedResultsCount", 0).coerceAtLeast(0)
            )

            val progressList = parseList(root.optJSONArray("chapterProgress")) { o ->
                ChapterProgress(
                    id = o.optString("id"),
                    userId = o.optString("userId", "guest"),
                    chapterId = o.optString("chapterId"),
                    track = o.optString("track", "SCHOOL"),
                    subject = o.optString("subject", ""),
                    completed = o.optBoolean("completed", false),
                    bookmarked = o.optBoolean("bookmarked", false)
                )
            }

            val offlineIds = mutableSetOf<String>()
            val offArr = root.optJSONArray("offlineChapterIds")
            if (offArr != null) {
                for (i in 0 until offArr.length()) offlineIds.add(offArr.optString(i))
            }

            val attempts = parseList(root.optJSONArray("quizAttempts")) { o ->
                QuizAttempt(
                    id = o.optString("id"),
                    userId = o.optString("userId", "guest"),
                    track = o.optString("track", "MIXED"),
                    score = o.optLong("score", 0L),
                    totalQuestions = o.optLong("totalQuestions", 1L).coerceAtLeast(1L),
                    accuracyPercent = o.optLong("accuracyPercent", 0L),
                    language = o.optString("language", "EN"),
                    dateKey = o.optString("dateKey", today)
                )
            }

            val weakMap = mutableMapOf<String, WeakTopicStat>()
            val weakObj = root.optJSONObject("weakTopics")
            if (weakObj != null) {
                val keys = weakObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = weakObj.optJSONObject(k) ?: continue
                    weakMap[k] = WeakTopicStat(
                        subject = k,
                        totalAttempted = v.optInt("total", 0),
                        correctCount = v.optInt("correct", 0)
                    )
                }
            }

            val incorrectIds = mutableSetOf<String>()
            val incArr = root.optJSONArray("incorrectQuestionIds")
            if (incArr != null) {
                for (i in 0 until incArr.length()) incorrectIds.add(incArr.optString(i))
            }

            val slots = parseList(root.optJSONArray("timetableSlots")) { o ->
                TimetableSlot(
                    id = o.optString("id"),
                    userId = o.optString("userId", "guest"),
                    title = o.optString("title"),
                    subject = o.optString("subject"),
                    track = o.optString("track", "SCHOOL"),
                    dayOfWeek = o.optLong("dayOfWeek", 0L),
                    startTime = o.optString("startTime"),
                    endTime = o.optString("endTime"),
                    completed = o.optBoolean("completed", false)
                )
            }

            val goals = parseList(root.optJSONArray("examGoals")) { o ->
                ExamGoal(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    targetDateIso = o.optString("targetDateIso"),
                    dailyTargetMinutes = o.optInt("dailyTargetMinutes", 120),
                    prioritySubject = o.optString("prioritySubject", "Mathematics")
                )
            }

            val doubts = parseList(root.optJSONArray("solvedDoubts")) { o ->
                SolvedDoubt(
                    id = o.optString("id"),
                    userId = o.optString("userId", "guest"),
                    source = o.optString("source", "PHOTO"),
                    track = o.optString("track", "SCHOOL"),
                    questionText = o.optString("questionText"),
                    solutionText = o.optString("solutionText"),
                    language = o.optString("language", "EN")
                )
            }

            val threads = parseList(root.optJSONArray("chatThreads")) { o ->
                val msgs = parseList(o.optJSONArray("messages")) { m ->
                    AiChatMessage(
                        id = m.optString("id"),
                        userId = m.optString("userId", "guest"),
                        role = m.optString("role", "USER"),
                        text = m.optString("text"),
                        trackContext = m.optString("trackContext", "SCHOOL"),
                        language = m.optString("language", "EN")
                    )
                }
                ChatThread(
                    id = o.optString("id"),
                    title = o.optString("title", "New Chat"),
                    contextTag = o.optString("contextTag", "SCHOOL"),
                    messages = msgs,
                    updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis())
                )
            }

            val aiNotes = parseList(root.optJSONArray("savedAiNotes")) { o ->
                val cards = parseList(o.optJSONArray("flashcards")) { c ->
                    FlashcardItem(front = c.optString("front"), back = c.optString("back"))
                }
                SavedAiNote(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    subject = o.optString("subject"),
                    classOrExam = o.optString("classOrExam"),
                    noteType = runCatching { AiNoteType.valueOf(o.optString("noteType")) }
                        .getOrDefault(AiNoteType.SHORT_NOTES),
                    content = o.optString("content"),
                    flashcards = cards,
                    language = o.optString("language", "EN"),
                    bookmarked = o.optBoolean("bookmarked", false),
                    isAiGenerated = o.optBoolean("isAiGenerated", true),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val announcements = parseList(root.optJSONArray("announcements")) { o ->
                AdminAnnouncement(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    audience = o.optString("audience", "ALL"),
                    isPremiumPreview = o.optBoolean("isPremiumPreview", false),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
                    isLocalDraft = o.optBoolean("isLocalDraft", true)
                )
            }

            val reports = parseList(root.optJSONArray("reports")) { o ->
                QuestionReport(
                    id = o.optString("id"),
                    itemId = o.optString("itemId"),
                    itemTitle = o.optString("itemTitle"),
                    reason = o.optString("reason"),
                    status = o.optString("status", "OPEN"),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val customLessons = parseList(root.optJSONArray("customLessons")) { o ->
                CustomAdminLesson(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    subject = o.optString("subject"),
                    track = o.optString("track", "SCHOOL"),
                    classLevel = o.optInt("classLevel", 10),
                    summary = o.optString("summary"),
                    isPremiumFlag = o.optBoolean("isPremiumFlag", false),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val savedRevQuestions = parseList(root.optJSONArray("savedRevisionQuestions")) { o ->
                SavedRevisionQuestion(
                    id = o.optString("id"),
                    sourceId = o.optString("sourceId"),
                    subject = o.optString("subject", "General"),
                    prompt = o.optString("prompt"),
                    answerOrExplanation = o.optString("answerOrExplanation"),
                    provenance = ContentProvenance.fromRaw(o.optString("provenance")),
                    savedAtMs = o.optLong("savedAtMs", System.currentTimeMillis())
                )
            }

            val customImpQs = parseList(root.optJSONArray("customImportantQuestions")) { o ->
                val optsArr = o.optJSONArray("options")
                val opts = mutableListOf<BiText>()
                if (optsArr != null) {
                    for (i in 0 until optsArr.length()) {
                        val optObj = optsArr.optJSONObject(i)
                        if (optObj != null) {
                            opts.add(BiText(optObj.optString("en"), optObj.optString("hi")))
                        } else {
                            val s = optsArr.optString(i)
                            if (s.isNotBlank()) opts.add(BiText(s, s))
                        }
                    }
                }
                ImportantQuestionItem(
                    id = o.optString("id"),
                    board = BoardType.fromRaw(o.optString("board", "MP_BOARD")),
                    classLevel = o.optInt("classLevel", 10),
                    subject = BiText(o.optString("subjectEn", o.optString("subject", "General")), o.optString("subjectHi", o.optString("subject", "सामान्य"))),
                    chapter = BiText(o.optString("chapterEn", o.optString("chapter", "Chapter")), o.optString("chapterHi", o.optString("chapter", "अध्याय"))),
                    type = ImportantQuestionType.fromRaw(o.optString("type")),
                    question = BiText(o.optString("questionEn"), o.optString("questionHi", o.optString("questionEn"))),
                    answer = BiText(o.optString("answerEn"), o.optString("answerHi", o.optString("answerEn"))),
                    explanation = BiText(o.optString("explanationEn"), o.optString("explanationHi", o.optString("explanationEn"))),
                    options = opts,
                    correctIndex = o.optInt("correctIndex", 0),
                    marks = o.optInt("marks", 2).coerceAtLeast(1),
                    provenance = ContentProvenance.fromRaw(o.optString("provenance")),
                    sourceLabel = o.optString("sourceLabel", "Admin Original / Licensed"),
                    sourceYear = if (o.has("sourceYear") && !o.isNull("sourceYear")) o.optInt("sourceYear") else null,
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val customSeries = parseList(root.optJSONArray("customTestSeries")) { o ->
                val qIds = mutableListOf<String>()
                val qArr = o.optJSONArray("questionIds")
                if (qArr != null) {
                    for (i in 0 until qArr.length()) {
                        val s = qArr.optString(i)
                        if (s.isNotBlank()) qIds.add(s)
                    }
                }
                CustomTestSeries(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    category = o.optString("category", "MP_BOARD"),
                    classLevel = o.optInt("classLevel", 10),
                    durationMinutes = o.optInt("durationMinutes", 15).coerceAtLeast(1),
                    questionIds = qIds,
                    provenance = ContentProvenance.fromRaw(o.optString("provenance", ContentProvenance.ORIGINAL_LICENSED.id)),
                    sourceAttribution = o.optString("sourceAttribution", "Admin Original / Licensed Draft"),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val savedMindMaps = parseList(root.optJSONArray("savedMindMaps")) { o ->
                val branches = parseList(o.optJSONArray("branches")) { b ->
                    val ptsArr = b.optJSONArray("points")
                    val pts = mutableListOf<String>()
                    if (ptsArr != null) {
                        for (i in 0 until ptsArr.length()) {
                            val s = ptsArr.optString(i)
                            if (s.isNotBlank()) pts.add(s)
                        }
                    }
                    MindMapBranch(title = b.optString("title"), points = pts)
                }
                MindMapData(
                    id = o.optString("id"),
                    centralTopic = o.optString("centralTopic"),
                    subject = o.optString("subject", "General"),
                    classLevel = o.optInt("classLevel", 10),
                    branches = branches,
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val savedPapers = parseList(root.optJSONArray("savedModelPapers")) { o ->
                val sections = parseList(o.optJSONArray("sections")) { s ->
                    val qArr = s.optJSONArray("questions")
                    val qs = mutableListOf<String>()
                    if (qArr != null) {
                        for (i in 0 until qArr.length()) {
                            val str = qArr.optString(i)
                            if (str.isNotBlank()) qs.add(str)
                        }
                    }
                    AiModelPaperSection(
                        sectionTitle = s.optString("sectionTitle"),
                        marksEach = s.optInt("marksEach", 2),
                        questions = qs
                    )
                }
                AiModelPaper(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    board = BoardType.fromRaw(o.optString("board")),
                    classLevel = o.optInt("classLevel", 10),
                    subject = o.optString("subject", "General"),
                    durationMinutes = o.optInt("durationMinutes", 180),
                    totalMarks = o.optInt("totalMarks", 80),
                    sections = sections,
                    provenance = ContentProvenance.fromRaw(o.optString("provenance", ContentProvenance.AI_PRACTICE.id)),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val feedbackItems = parseList(root.optJSONArray("feedbackItems")) { o ->
                UserFeedbackItem(
                    id = o.optString("id"),
                    category = o.optString("category", "FEEDBACK"),
                    message = o.optString("message"),
                    relatedContext = o.optString("relatedContext"),
                    status = o.optString("status", "OPEN"),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val savedAiAnswers = parseList(root.optJSONArray("savedAiAnswers")) { o ->
                SavedAiAnswer(
                    id = o.optString("id"),
                    title = o.optString("title", "Saved AI Answer"),
                    contextTag = o.optString("contextTag", "SCHOOL"),
                    content = o.optString("content"),
                    language = o.optString("language", "EN"),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }

            val digestObj = root.optJSONObject("dailyDigest")
            val dailyDigest = digestObj?.let { d ->
                val dKey = d.optString("dateKey", "")
                if (dKey.isBlank()) null else {
                    val affairs = parseList(d.optJSONArray("currentAffairs")) { a ->
                        DailyCurrentAffair(
                            headline = a.optString("headline"),
                            summary = a.optString("summary"),
                            category = a.optString("category", "India")
                        )
                    }
                    val gks = parseList(d.optJSONArray("gkItems")) { g ->
                        DailyGkItem(
                            question = g.optString("question"),
                            answer = g.optString("answer"),
                            explanation = g.optString("explanation", "")
                        )
                    }
                    val vocabs = parseList(d.optJSONArray("vocabItems")) { v ->
                        DailyVocabItem(
                            word = v.optString("word"),
                            meaning = v.optString("meaning"),
                            hindiMeaning = v.optString("hindiMeaning", ""),
                            example = v.optString("example", "")
                        )
                    }
                    DailyDigest(
                        dateKey = dKey,
                        language = d.optString("language", "EN"),
                        currentAffairs = affairs,
                        gkItems = gks,
                        vocabItems = vocabs,
                        generatedAtMs = d.optLong("generatedAtMs", System.currentTimeMillis())
                    )
                }
            }

            LocalWorkspaceSnapshot(
                preferences = prefs,
                chapterProgress = progressList,
                offlineChapterIds = offlineIds,
                quizAttempts = attempts,
                weakTopics = weakMap,
                incorrectQuestionIds = incorrectIds,
                timetableSlots = slots,
                examGoals = goals,
                solvedDoubts = doubts,
                chatThreads = threads,
                savedAiNotes = aiNotes,
                savedMindMaps = savedMindMaps,
                savedModelPapers = savedPapers,
                savedRevisionQuestions = savedRevQuestions,
                customImportantQuestions = customImpQs,
                customTestSeries = customSeries,
                feedbackItems = feedbackItems,
                announcements = announcements,
                reports = reports,
                customLessons = customLessons,
                savedAiAnswers = savedAiAnswers,
                dailyDigest = dailyDigest
            )
        }.getOrElse { defaultSeededSnapshot() }
    }

    @Synchronized
    fun save(snapshot: LocalWorkspaceSnapshot) {
        runCatching {
            val root = JSONObject()
            val p = snapshot.preferences
            root.put(
                "preferences",
                JSONObject().apply {
                    put("onboardingCompleted", p.onboardingCompleted)
                    put("darkMode", p.darkMode)
                    put("language", p.language.code)
                    put("displayName", p.displayName)
                    put("selectedClass", p.selectedClass)
                    put("selectedBoard", p.selectedBoard.id)
                    put("selectedStream", p.selectedStream.id)
                    put("targetGovtExam", p.targetGovtExam.id)
                    put("dailyAiLimit", p.dailyAiLimit)
                    put("aiRequestsToday", p.aiRequestsToday)
                    put("aiUsageDateKey", p.aiUsageDateKey.ifBlank { todayKey() })
                    put("xpPoints", p.xpPoints)
                    put("streakCount", p.streakCount)
                    put("lastQuizDate", p.lastQuizDate)
                    put("lastDailyChallengeDate", p.lastDailyChallengeDate)
                    put("reminderEnabled", p.reminderEnabled)
                    put("reminderHour", p.reminderHour)
                    put("reminderMinute", p.reminderMinute)
                    put("leaderboardOptIn", p.leaderboardOptIn)
                    put("lastStudiedChapterId", p.lastStudiedChapterId)
                    put("aiMemoryEnabled", p.aiMemoryEnabled)
                    put("aiMemorySummary", p.aiMemorySummary)
                    put("learningLevel", p.learningLevel.id)
                    put("missionDateKey", p.missionDateKey)
                    put("missionChapterRevised", p.missionChapterRevised)
                    put("missionWeakPracticed", p.missionWeakPracticed)
                    put("referralCode", p.referralCode)
                    put("sharedResultsCount", p.sharedResultsCount)
                }
            )

            root.put(
                "chapterProgress",
                toJsonArray(snapshot.chapterProgress) { cp ->
                    JSONObject().apply {
                        put("id", cp.id)
                        put("userId", cp.userId)
                        put("chapterId", cp.chapterId)
                        put("track", cp.track)
                        put("subject", cp.subject)
                        put("completed", cp.completed)
                        put("bookmarked", cp.bookmarked)
                    }
                }
            )

            root.put(
                "offlineChapterIds",
                JSONArray().apply { snapshot.offlineChapterIds.forEach { put(it) } }
            )

            root.put(
                "quizAttempts",
                toJsonArray(snapshot.quizAttempts) { a ->
                    JSONObject().apply {
                        put("id", a.id)
                        put("userId", a.userId)
                        put("track", a.track)
                        put("score", a.score)
                        put("totalQuestions", a.totalQuestions)
                        put("accuracyPercent", a.accuracyPercent)
                        put("language", a.language)
                        put("dateKey", a.dateKey)
                    }
                }
            )

            root.put(
                "weakTopics",
                JSONObject().apply {
                    snapshot.weakTopics.forEach { (k, v) ->
                        put(
                            k,
                            JSONObject().apply {
                                put("total", v.totalAttempted)
                                put("correct", v.correctCount)
                            }
                        )
                    }
                }
            )

            root.put(
                "incorrectQuestionIds",
                JSONArray().apply { snapshot.incorrectQuestionIds.forEach { put(it) } }
            )

            root.put(
                "timetableSlots",
                toJsonArray(snapshot.timetableSlots) { s ->
                    JSONObject().apply {
                        put("id", s.id)
                        put("userId", s.userId)
                        put("title", s.title)
                        put("subject", s.subject)
                        put("track", s.track)
                        put("dayOfWeek", s.dayOfWeek)
                        put("startTime", s.startTime)
                        put("endTime", s.endTime)
                        put("completed", s.completed)
                    }
                }
            )

            root.put(
                "examGoals",
                toJsonArray(snapshot.examGoals) { g ->
                    JSONObject().apply {
                        put("id", g.id)
                        put("title", g.title)
                        put("targetDateIso", g.targetDateIso)
                        put("dailyTargetMinutes", g.dailyTargetMinutes)
                        put("prioritySubject", g.prioritySubject)
                    }
                }
            )

            root.put(
                "solvedDoubts",
                toJsonArray(snapshot.solvedDoubts) { d ->
                    JSONObject().apply {
                        put("id", d.id)
                        put("userId", d.userId)
                        put("source", d.source)
                        put("track", d.track)
                        put("questionText", d.questionText)
                        put("solutionText", d.solutionText)
                        put("language", d.language)
                    }
                }
            )

            root.put(
                "chatThreads",
                toJsonArray(snapshot.chatThreads) { t ->
                    JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("contextTag", t.contextTag)
                        put("updatedAtMs", t.updatedAtMs)
                        put(
                            "messages",
                            toJsonArray(t.messages) { m ->
                                JSONObject().apply {
                                    put("id", m.id)
                                    put("userId", m.userId)
                                    put("role", m.role)
                                    put("text", m.text)
                                    put("trackContext", m.trackContext)
                                    put("language", m.language)
                                }
                            }
                        )
                    }
                }
            )

            root.put(
                "savedAiNotes",
                toJsonArray(snapshot.savedAiNotes) { n ->
                    JSONObject().apply {
                        put("id", n.id)
                        put("title", n.title)
                        put("subject", n.subject)
                        put("classOrExam", n.classOrExam)
                        put("noteType", n.noteType.id)
                        put("content", n.content)
                        put(
                            "flashcards",
                            toJsonArray(n.flashcards) { c ->
                                JSONObject().apply {
                                    put("front", c.front)
                                    put("back", c.back)
                                }
                            }
                        )
                        put("language", n.language)
                        put("bookmarked", n.bookmarked)
                        put("isAiGenerated", n.isAiGenerated)
                        put("createdAtMs", n.createdAtMs)
                    }
                }
            )

            root.put(
                "savedRevisionQuestions",
                toJsonArray(snapshot.savedRevisionQuestions) { rq ->
                    JSONObject().apply {
                        put("id", rq.id)
                        put("sourceId", rq.sourceId)
                        put("subject", rq.subject)
                        put("prompt", rq.prompt)
                        put("answerOrExplanation", rq.answerOrExplanation)
                        put("provenance", rq.provenance.id)
                        put("savedAtMs", rq.savedAtMs)
                    }
                }
            )

            root.put(
                "customImportantQuestions",
                toJsonArray(snapshot.customImportantQuestions) { q ->
                    JSONObject().apply {
                        put("id", q.id)
                        put("board", q.board.id)
                        put("classLevel", q.classLevel)
                        put("subjectEn", q.subject.en)
                        put("subjectHi", q.subject.hi)
                        put("chapterEn", q.chapter.en)
                        put("chapterHi", q.chapter.hi)
                        put("type", q.type.id)
                        put("questionEn", q.question.en)
                        put("questionHi", q.question.hi)
                        put("answerEn", q.answer.en)
                        put("answerHi", q.answer.hi)
                        put("explanationEn", q.explanation.en)
                        put("explanationHi", q.explanation.hi)
                        put(
                            "options",
                            JSONArray().apply {
                                q.options.forEach { opt ->
                                    put(JSONObject().apply { put("en", opt.en); put("hi", opt.hi) })
                                }
                            }
                        )
                        put("correctIndex", q.correctIndex)
                        put("marks", q.marks)
                        put("provenance", q.provenance.id)
                        put("sourceLabel", q.sourceLabel)
                        if (q.sourceYear != null) put("sourceYear", q.sourceYear)
                        put("createdAtMs", q.createdAtMs)
                    }
                }
            )

            root.put(
                "customTestSeries",
                toJsonArray(snapshot.customTestSeries) { ts ->
                    JSONObject().apply {
                        put("id", ts.id)
                        put("title", ts.title)
                        put("category", ts.category)
                        put("classLevel", ts.classLevel)
                        put("durationMinutes", ts.durationMinutes)
                        put("questionIds", JSONArray().apply { ts.questionIds.forEach { put(it) } })
                        put("provenance", ts.provenance.id)
                        put("sourceAttribution", ts.sourceAttribution)
                        put("createdAtMs", ts.createdAtMs)
                    }
                }
            )

            root.put(
                "announcements",
                toJsonArray(snapshot.announcements) { a ->
                    JSONObject().apply {
                        put("id", a.id)
                        put("title", a.title)
                        put("body", a.body)
                        put("audience", a.audience)
                        put("isPremiumPreview", a.isPremiumPreview)
                        put("createdAtMs", a.createdAtMs)
                        put("isLocalDraft", a.isLocalDraft)
                    }
                }
            )

            root.put(
                "reports",
                toJsonArray(snapshot.reports) { r ->
                    JSONObject().apply {
                        put("id", r.id)
                        put("itemId", r.itemId)
                        put("itemTitle", r.itemTitle)
                        put("reason", r.reason)
                        put("status", r.status)
                        put("createdAtMs", r.createdAtMs)
                    }
                }
            )

            root.put(
                "savedMindMaps",
                toJsonArray(snapshot.savedMindMaps) { mm ->
                    JSONObject().apply {
                        put("id", mm.id)
                        put("centralTopic", mm.centralTopic)
                        put("subject", mm.subject)
                        put("classLevel", mm.classLevel)
                        put("createdAtMs", mm.createdAtMs)
                        put(
                            "branches",
                            toJsonArray(mm.branches) { br ->
                                JSONObject().apply {
                                    put("title", br.title)
                                    put("points", JSONArray().apply { br.points.forEach { put(it) } })
                                }
                            }
                        )
                    }
                }
            )

            root.put(
                "savedModelPapers",
                toJsonArray(snapshot.savedModelPapers) { mp ->
                    JSONObject().apply {
                        put("id", mp.id)
                        put("title", mp.title)
                        put("board", mp.board.id)
                        put("classLevel", mp.classLevel)
                        put("subject", mp.subject)
                        put("durationMinutes", mp.durationMinutes)
                        put("totalMarks", mp.totalMarks)
                        put("provenance", mp.provenance.id)
                        put("createdAtMs", mp.createdAtMs)
                        put(
                            "sections",
                            toJsonArray(mp.sections) { sec ->
                                JSONObject().apply {
                                    put("sectionTitle", sec.sectionTitle)
                                    put("marksEach", sec.marksEach)
                                    put("questions", JSONArray().apply { sec.questions.forEach { put(it) } })
                                }
                            }
                        )
                    }
                }
            )

            root.put(
                "feedbackItems",
                toJsonArray(snapshot.feedbackItems) { f ->
                    JSONObject().apply {
                        put("id", f.id)
                        put("category", f.category)
                        put("message", f.message)
                        put("relatedContext", f.relatedContext)
                        put("status", f.status)
                        put("createdAtMs", f.createdAtMs)
                    }
                }
            )

            root.put(
                "customLessons",
                toJsonArray(snapshot.customLessons) { l ->
                    JSONObject().apply {
                        put("id", l.id)
                        put("title", l.title)
                        put("subject", l.subject)
                        put("track", l.track)
                        put("classLevel", l.classLevel)
                        put("summary", l.summary)
                        put("isPremiumFlag", l.isPremiumFlag)
                        put("createdAtMs", l.createdAtMs)
                    }
                }
            )

            root.put(
                "savedAiAnswers",
                toJsonArray(snapshot.savedAiAnswers) { ans ->
                    JSONObject().apply {
                        put("id", ans.id)
                        put("title", ans.title)
                        put("contextTag", ans.contextTag)
                        put("content", ans.content)
                        put("language", ans.language)
                        put("createdAtMs", ans.createdAtMs)
                    }
                }
            )

            snapshot.dailyDigest?.let { d ->
                root.put(
                    "dailyDigest",
                    JSONObject().apply {
                        put("dateKey", d.dateKey)
                        put("language", d.language)
                        put("generatedAtMs", d.generatedAtMs)
                        put(
                            "currentAffairs",
                            toJsonArray(d.currentAffairs) { a ->
                                JSONObject().apply {
                                    put("headline", a.headline)
                                    put("summary", a.summary)
                                    put("category", a.category)
                                }
                            }
                        )
                        put(
                            "gkItems",
                            toJsonArray(d.gkItems) { g ->
                                JSONObject().apply {
                                    put("question", g.question)
                                    put("answer", g.answer)
                                    put("explanation", g.explanation)
                                }
                            }
                        )
                        put(
                            "vocabItems",
                            toJsonArray(d.vocabItems) { v ->
                                JSONObject().apply {
                                    put("word", v.word)
                                    put("meaning", v.meaning)
                                    put("hindiMeaning", v.hindiMeaning)
                                    put("example", v.example)
                                }
                            }
                        )
                    }
                )
            }

            val tempFile = File(storeFile.parentFile, "${storeFile.name}.tmp")
            tempFile.writeText(root.toString())
            if (tempFile.exists()) {
                tempFile.renameTo(storeFile)
            }
        }
    }

    @Synchronized
    fun clearAll(): LocalWorkspaceSnapshot {
        runCatching { if (storeFile.exists()) storeFile.delete() }
        return defaultSeededSnapshot().copy(
            preferences = StudentPreferences(onboardingCompleted = false)
        )
    }

    private fun defaultSeededSnapshot(): LocalWorkspaceSnapshot {
        val sampleAnnouncements = listOf(
            AdminAnnouncement(
                id = "welcome_sample",
                title = "Welcome to SM GYAN • Sample Study Hub",
                body = "Preloaded lessons and model papers are labelled as Sample Practice Content. Use AI Teacher (online) for custom explanations and notes.",
                audience = "ALL",
                isLocalDraft = true
            )
        )
        val defaultThread = ChatThread(
            id = "thread_default",
            title = "Study Doubt Chat",
            contextTag = "SCHOOL"
        )
        return LocalWorkspaceSnapshot(
            announcements = sampleAnnouncements,
            chatThreads = listOf(defaultThread)
        )
    }

    private fun <T> parseList(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        val out = mutableListOf<T>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            runCatching { mapper(o) }.onSuccess { out.add(it) }
        }
        return out
    }

    private fun <T> toJsonArray(items: List<T>, mapper: (T) -> JSONObject): JSONArray =
        JSONArray().apply { items.forEach { put(mapper(it)) } }
}
