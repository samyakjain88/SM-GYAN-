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
    val announcements: List<AdminAnnouncement> = emptyList(),
    val reports: List<QuestionReport> = emptyList(),
    val customLessons: List<CustomAdminLesson> = emptyList()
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
                selectedClass = prefsObj.optInt("selectedClass", 10).coerceIn(9, 12),
                selectedBoard = BoardType.fromRaw(prefsObj.optString("selectedBoard", "MP_BOARD")),
                selectedStream = StudyStream.fromRaw(prefsObj.optString("selectedStream", "GENERAL")),
                targetGovtExam = GovtExamCategory.fromRaw(prefsObj.optString("targetGovtExam", "SSC")),
                dailyAiLimit = prefsObj.optInt("dailyAiLimit", 25).coerceIn(5, 200),
                aiRequestsToday = if (savedUsageDate == today) prefsObj.optInt("aiRequestsToday", 0) else 0,
                aiUsageDateKey = today,
                xpPoints = prefsObj.optInt("xpPoints", 0).coerceAtLeast(0),
                streakCount = prefsObj.optInt("streakCount", 0).coerceAtLeast(0),
                lastQuizDate = prefsObj.optString("lastQuizDate", ""),
                leaderboardOptIn = prefsObj.optBoolean("leaderboardOptIn", false)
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
                announcements = announcements,
                reports = reports,
                customLessons = customLessons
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
                    put("leaderboardOptIn", p.leaderboardOptIn)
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
                toJsonArray(snapshot.quizAttempts.take(50)) { a ->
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
                toJsonArray(snapshot.solvedDoubts.take(50)) { d ->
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
                toJsonArray(snapshot.chatThreads.take(20)) { t ->
                    JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("contextTag", t.contextTag)
                        put("updatedAtMs", t.updatedAtMs)
                        put(
                            "messages",
                            toJsonArray(t.messages.takeLast(60)) { m ->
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
                toJsonArray(snapshot.savedAiNotes.take(60)) { n ->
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
                "announcements",
                toJsonArray(snapshot.announcements.take(30)) { a ->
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
                toJsonArray(snapshot.reports.take(50)) { r ->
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
                "customLessons",
                toJsonArray(snapshot.customLessons.take(50)) { l ->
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
