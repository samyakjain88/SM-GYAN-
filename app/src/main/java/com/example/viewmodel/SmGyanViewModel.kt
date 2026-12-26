package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ConnectivityObserver
import com.example.data.AdminAnnouncement
import com.example.data.AiChatMessage
import com.example.data.AiLearningMode
import com.example.data.AiNoteType
import com.example.data.AiTutorRepository
import com.example.data.AppLanguage
import com.example.data.BadgeItem
import com.example.data.BiText
import com.example.data.BoardType
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.ChatRole
import com.example.data.ChatThread
import com.example.data.CustomAdminLesson
import com.example.data.DoubtSource
import com.example.data.ExamGoal
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalGyanStore
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.MainTrack
import com.example.data.QuestionReport
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.QuizQuestion
import com.example.data.SavedAiNote
import com.example.data.SmGyanRepository
import com.example.data.SolvedDoubt
import com.example.data.StudentPreferences
import com.example.data.StudyStream
import com.example.data.TimetableSlot
import com.example.data.UserProfile
import com.example.data.WeakTopicStat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "SmGyanViewModel"

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Streaming(val text: String) : AiTaskState
    data class Success(val text: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class QuizSessionState(
    val filter: QuizFilter = QuizFilter.MIXED,
    val titleOverride: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val answers: Map<Int, Int> = emptyMap(),
    val completed: Boolean = false,
    val score: Int = 0,
    val timedMode: Boolean = false,
    val remainingSeconds: Int = 0,
    val updatedStreak: Int? = null,
    val isSaving: Boolean = false
)

class SmGyanViewModel(
    private val localStore: LocalGyanStore,
    private val connectivityObserver: ConnectivityObserver,
    private val aiRepository: AiTutorRepository = AiTutorRepository(),
    private val cloudRepository: SmGyanRepository? = null,
    private val signedInUserId: String? = null,
    private val signedInDisplayName: String? = null
) : ViewModel() {

    private val _workspace = MutableStateFlow(localStore.load())
    val workspace: StateFlow<LocalWorkspaceSnapshot> = _workspace.asStateFlow()

    private val _isOnline = MutableStateFlow(connectivityObserver.isCurrentlyOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _activeThreadId = MutableStateFlow(
        _workspace.value.chatThreads.firstOrNull()?.id ?: "thread_default"
    )
    val activeThreadId: StateFlow<String> = _activeThreadId.asStateFlow()

    private val _aiLearningMode = MutableStateFlow(AiLearningMode.STEP_BY_STEP)
    val aiLearningMode: StateFlow<AiLearningMode> = _aiLearningMode.asStateFlow()

    private val _aiTrackContext = MutableStateFlow("Class 10 • MP Board • School")
    val aiTrackContext: StateFlow<String> = _aiTrackContext.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiChatState: StateFlow<AiTaskState> = _aiChatState.asStateFlow()

    private val _photoOcrState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val photoOcrState: StateFlow<AiTaskState> = _photoOcrState.asStateFlow()

    private val _photoExtractedText = MutableStateFlow("")
    val photoExtractedText: StateFlow<String> = _photoExtractedText.asStateFlow()

    private val _photoSolverState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val photoSolverState: StateFlow<AiTaskState> = _photoSolverState.asStateFlow()

    private val _notesMakerState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val notesMakerState: StateFlow<AiTaskState> = _notesMakerState.asStateFlow()

    private val _aiQuizLoading = MutableStateFlow(false)
    val aiQuizLoading: StateFlow<Boolean> = _aiQuizLoading.asStateFlow()

    private val _aiStudySuggestion = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiStudySuggestion: StateFlow<AiTaskState> = _aiStudySuggestion.asStateFlow()

    private val _pendingChatDraft = MutableStateFlow("")
    val pendingChatDraft: StateFlow<String> = _pendingChatDraft.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _syncStatus = MutableStateFlow(
        if (signedInUserId != null) "Cloud Sync Active" else "Guest Mode (Saved On-Device)"
    )
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private var cloudProfile: UserProfile? = null

    init {
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _isOnline.value = online
            }
        }
        refreshContextTag()
        startQuiz(QuizFilter.MIXED, timedMode = false)

        if (signedInUserId != null && cloudRepository != null) {
            bootstrapCloudSync(signedInDisplayName ?: "Student")
        }
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun mutateWorkspace(transform: (LocalWorkspaceSnapshot) -> LocalWorkspaceSnapshot) {
        val updated = transform(_workspace.value)
        _workspace.value = updated
        localStore.save(updated)
    }

    private fun mutatePrefs(transform: (StudentPreferences) -> StudentPreferences) {
        mutateWorkspace { it.copy(preferences = transform(it.preferences)) }
    }

    private fun addXp(points: Int) {
        if (points <= 0) return
        mutatePrefs { it.copy(xpPoints = (it.xpPoints + points).coerceAtLeast(0)) }
    }

    private fun currentLanguage(): AppLanguage = _workspace.value.preferences.language

    private fun refreshContextTag() {
        val p = _workspace.value.preferences
        val board = if (p.selectedBoard == BoardType.CBSE) "CBSE" else "MP Board"
        _aiTrackContext.value = "Class ${p.selectedClass} • $board • ${p.selectedStream.name} • Target: ${p.targetGovtExam.name}"
    }

    private fun checkAndIncrementAiUsage(): Boolean {
        val today = todayKey()
        val p = _workspace.value.preferences
        val usedToday = if (p.aiUsageDateKey == today) p.aiRequestsToday else 0
        if (!_isOnline.value) {
            _snackbarMessage.value = if (p.language == AppLanguage.HI) {
                "लाइव AI के लिए इंटरनेट कनेक्शन आवश्यक है।"
            } else {
                "Live AI requires an active internet connection."
            }
            return false
        }
        if (usedToday >= p.dailyAiLimit) {
            _snackbarMessage.value = if (p.language == AppLanguage.HI) {
                "आज की दैनिक AI सीमा (${p.dailyAiLimit}) पूर्ण हो गई है। कल पुनः प्रयास करें।"
            } else {
                "Daily AI usage limit (${p.dailyAiLimit}) reached. Please try again tomorrow."
            }
            return false
        }
        mutatePrefs {
            it.copy(
                aiRequestsToday = usedToday + 1,
                aiUsageDateKey = today
            )
        }
        return true
    }

    // --- Cloud Sync (Strictly ONLY when Google Signed-In) ---
    private fun bootstrapCloudSync(displayName: String) {
        val repo = cloudRepository ?: return
        viewModelScope.launch {
            repo.ensureProfile(displayName)
                .onSuccess { _syncStatus.value = "Cloud Synced" }
                .onFailure { _syncStatus.value = "Offline / Local Cache" }
        }
        viewModelScope.launch {
            runCatching {
                repo.observeProfile().collect { remote ->
                    cloudProfile = remote
                    if (remote != null) {
                        mutatePrefs { local ->
                            local.copy(
                                displayName = remote.displayName.ifBlank { local.displayName },
                                streakCount = maxOf(local.streakCount, remote.streakCount.toInt())
                            )
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                repo.observeChapterProgress().collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        mutateWorkspace { snap ->
                            val merged = (snap.chapterProgress.associateBy { it.chapterId } +
                                remoteList.associateBy { it.chapterId }).values.toList()
                            snap.copy(chapterProgress = merged)
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                repo.observeQuizAttempts().collect { remoteList ->
                    if (remoteList.isNotEmpty()) {
                        mutateWorkspace { snap ->
                            val merged = (snap.quizAttempts + remoteList)
                                .distinctBy { "${it.dateKey}_${it.track}_${it.score}_${it.totalQuestions}" }
                                .take(50)
                            snap.copy(quizAttempts = merged)
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            runCatching {
                repo.observeTimetable().collect { remoteSlots ->
                    if (remoteSlots.isNotEmpty()) {
                        mutateWorkspace { snap ->
                            val localById = snap.timetableSlots.associateBy { it.id }
                            val merged = (localById + remoteSlots.associateBy { it.id }).values
                                .sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }))
                            snap.copy(timetableSlots = merged)
                        }
                    }
                }
            }
        }
    }

    fun triggerManualCloudSync() {
        val repo = cloudRepository
        val lang = currentLanguage()
        if (repo == null || signedInUserId == null) {
            _snackbarMessage.value = if (lang == AppLanguage.HI) {
                "क्लाउड सिंक के लिए Google साइन इन करें।"
            } else {
                "Sign in with Google to enable cloud sync."
            }
            return
        }
        viewModelScope.launch {
            _syncStatus.value = if (lang == AppLanguage.HI) "सिंक हो रहा है…" else "Syncing…"
            val snap = _workspace.value
            val chapterMap = ExtendedCatalog.allChaptersCombined.associateBy { it.id }
            var ok = true
            snap.chapterProgress.forEach { cp ->
                val ch = chapterMap[cp.chapterId] ?: return@forEach
                repo.setChapterState(ch, cp.completed, cp.bookmarked).onFailure { ok = false }
            }
            repo.updateLanguage(snap.preferences.language).onFailure { ok = false }
            _syncStatus.value = if (ok) {
                if (lang == AppLanguage.HI) "क्लाउड सिंक सफल" else "Cloud Synced"
            } else {
                if (lang == AppLanguage.HI) "आंशिक सिंक (ऑफ़लाइन)" else "Partial Sync"
            }
            _snackbarMessage.value = _syncStatus.value
        }
    }

    // --- Onboarding, Preferences & Theme ---
    fun completeOnboarding(
        name: String,
        lang: AppLanguage,
        darkMode: Boolean,
        classLevel: Int,
        board: BoardType,
        stream: StudyStream,
        targetExam: GovtExamCategory
    ) {
        mutatePrefs {
            it.copy(
                onboardingCompleted = true,
                displayName = name.trim().ifBlank { "SM GYAN Learner" },
                language = lang,
                darkMode = darkMode,
                selectedClass = classLevel.coerceIn(9, 12),
                selectedBoard = board,
                selectedStream = stream,
                targetGovtExam = targetExam
            )
        }
        refreshContextTag()
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.updateLanguage(lang) }
        }
    }

    fun updateAcademicProfile(
        name: String,
        classLevel: Int,
        board: BoardType,
        stream: StudyStream,
        targetExam: GovtExamCategory
    ) {
        mutatePrefs {
            it.copy(
                displayName = name.trim().ifBlank { it.displayName },
                selectedClass = classLevel.coerceIn(9, 12),
                selectedBoard = board,
                selectedStream = stream,
                targetGovtExam = targetExam
            )
        }
        refreshContextTag()
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "प्रोफ़ाइल अपडेट हुई" else "Profile updated"
    }

    fun toggleDarkMode() {
        mutatePrefs { it.copy(darkMode = !it.darkMode) }
    }

    fun setDarkMode(enabled: Boolean) {
        mutatePrefs { it.copy(darkMode = enabled) }
    }

    fun setLanguage(newLang: AppLanguage) {
        if (currentLanguage() == newLang) return
        mutatePrefs { it.copy(language = newLang) }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.updateLanguage(newLang) }
        }
    }

    fun toggleLanguage() {
        setLanguage(if (currentLanguage() == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
    }

    fun toggleLeaderboardOptIn() {
        mutatePrefs { it.copy(leaderboardOptIn = !it.leaderboardOptIn) }
    }

    fun setAiTrackContext(context: String) {
        _aiTrackContext.value = context
    }

    fun setAiLearningMode(mode: AiLearningMode) {
        _aiLearningMode.value = mode
    }

    fun setPendingChatDraft(draft: String) {
        _pendingChatDraft.value = draft
    }

    fun consumePendingChatDraft() {
        _pendingChatDraft.value = ""
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // --- Chapter Notes, Bookmarks & Offline Downloads ---
    fun toggleChapterCompleted(chapter: ChapterNote, current: ChapterProgress?) {
        val nextCompleted = !(current?.completed ?: false)
        val keepBookmarked = current?.bookmarked ?: false
        val updated = ChapterProgress(
            id = chapter.id,
            userId = signedInUserId ?: "guest",
            chapterId = chapter.id,
            track = chapter.track.id,
            subject = chapter.subject.en,
            completed = nextCompleted,
            bookmarked = keepBookmarked
        )
        mutateWorkspace { snap ->
            val rest = snap.chapterProgress.filterNot { it.chapterId == chapter.id }
            snap.copy(chapterProgress = rest + updated)
        }
        if (nextCompleted) addXp(25)
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.setChapterState(chapter, nextCompleted, keepBookmarked) }
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            if (nextCompleted) "अध्याय पूर्ण (+25 XP)" else "अध्याय अपूर्ण चिह्नित"
        } else {
            if (nextCompleted) "Chapter completed (+25 XP)" else "Marked incomplete"
        }
    }

    fun toggleChapterBookmarked(chapter: ChapterNote, current: ChapterProgress?) {
        val keepCompleted = current?.completed ?: false
        val nextBookmarked = !(current?.bookmarked ?: false)
        val updated = ChapterProgress(
            id = chapter.id,
            userId = signedInUserId ?: "guest",
            chapterId = chapter.id,
            track = chapter.track.id,
            subject = chapter.subject.en,
            completed = keepCompleted,
            bookmarked = nextBookmarked
        )
        mutateWorkspace { snap ->
            val rest = snap.chapterProgress.filterNot { it.chapterId == chapter.id }
            snap.copy(chapterProgress = rest + updated)
        }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.setChapterState(chapter, keepCompleted, nextBookmarked) }
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            if (nextBookmarked) "बुकमार्क किया गया" else "बुकमार्क हटाया गया"
        } else {
            if (nextBookmarked) "Note bookmarked" else "Bookmark removed"
        }
    }

    fun toggleOfflineChapter(chapterId: String) {
        val wasSaved = chapterId in _workspace.value.offlineChapterIds
        mutateWorkspace { snap ->
            val next = if (wasSaved) snap.offlineChapterIds - chapterId else snap.offlineChapterIds + chapterId
            snap.copy(offlineChapterIds = next)
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            if (!wasSaved) "ऑफ़लाइन पढ़ने हेतु सहेजा गया" else "ऑफ़लाइन सूची से हटाया गया"
        } else {
            if (!wasSaved) "Saved for offline reading" else "Removed from offline library"
        }
    }

    // --- Quizzes & Mock Tests (Timed/Untimed, Weak Topics, Retry Incorrect, AI Quiz) ---
    fun startQuiz(filter: QuizFilter, timedMode: Boolean = false) {
        val allPool = ExtendedCatalog.allQuizzesCombined
        val pool = if (filter == QuizFilter.MIXED) {
            allPool.shuffled().take(10)
        } else {
            val matched = allPool.filter { it.filter == filter }
            if (matched.isNotEmpty()) matched.shuffled().take(10) else allPool.shuffled().take(8)
        }
        _quizSession.value = QuizSessionState(
            filter = filter,
            questions = pool,
            timedMode = timedMode,
            remainingSeconds = if (timedMode) pool.size * 45 else 0
        )
    }

    fun startRetryIncorrectQuiz() {
        val ids = _workspace.value.incorrectQuestionIds
        val pool = ExtendedCatalog.allQuizzesCombined.filter { it.id in ids }
        if (pool.isEmpty()) {
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
                "पुनः प्रयास हेतु कोई गलत प्रश्न नहीं मिला!"
            } else {
                "No incorrect questions queued to retry yet!"
            }
            return
        }
        _quizSession.value = QuizSessionState(
            filter = QuizFilter.MIXED,
            titleOverride = if (currentLanguage() == AppLanguage.HI) "गलत प्रश्नों का पुनः अभ्यास" else "Retry Incorrect Questions",
            questions = pool.take(10),
            timedMode = false
        )
    }

    fun generateAiPersonalizedQuiz(topic: String) {
        val cleanTopic = topic.trim().ifBlank {
            val weakest = _workspace.value.weakTopics.values
                .filter { it.totalAttempted > 0 }
                .minByOrNull { it.accuracyPercent }?.subject
            weakest ?: "Class ${_workspace.value.preferences.selectedClass} Core Concepts"
        }
        if (!checkAndIncrementAiUsage()) return
        val lang = currentLanguage()
        val p = _workspace.value.preferences
        val classContext = "Class ${p.selectedClass} ${p.selectedBoard.id} / ${p.targetGovtExam.id}"
        viewModelScope.launch {
            _aiQuizLoading.value = true
            try {
                val qs = aiRepository.generatePersonalizedQuiz(cleanTopic, classContext, lang, count = 5)
                if (qs.isNotEmpty()) {
                    _quizSession.value = QuizSessionState(
                        filter = QuizFilter.MIXED,
                        titleOverride = if (lang == AppLanguage.HI) "AI टेस्ट: $cleanTopic" else "AI Test: $cleanTopic",
                        questions = qs,
                        timedMode = true,
                        remainingSeconds = qs.size * 60
                    )
                } else {
                    _snackbarMessage.value = if (lang == AppLanguage.HI) {
                        "AI प्रश्न बनाने में समस्या आई। कृपया पुनः प्रयास करें।"
                    } else {
                        "Could not generate AI questions. Please try again."
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz error", e)
                _snackbarMessage.value = e.localizedMessage ?: "AI quiz generation failed."
            } finally {
                _aiQuizLoading.value = false
            }
        }
    }

    fun tickQuizTimer() {
        val session = _quizSession.value
        if (!session.timedMode || session.completed) return
        if (session.remainingSeconds <= 1) {
            _quizSession.update { it.copy(remainingSeconds = 0) }
            finishQuiz()
        } else {
            _quizSession.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val session = _quizSession.value
        if (session.selectedOption != null || session.completed) return
        val currentQ = session.questions.getOrNull(session.currentIndex) ?: return
        val isCorrect = optionIndex == currentQ.correctIndex
        val subjKey = currentQ.subject.en

        mutateWorkspace { snap ->
            val prev = snap.weakTopics[subjKey] ?: WeakTopicStat(subjKey, 0, 0)
            val updatedStat = prev.copy(
                totalAttempted = prev.totalAttempted + 1,
                correctCount = prev.correctCount + if (isCorrect) 1 else 0
            )
            val nextIncorrect = if (isCorrect) {
                snap.incorrectQuestionIds - currentQ.id
            } else {
                snap.incorrectQuestionIds + currentQ.id
            }
            snap.copy(
                weakTopics = snap.weakTopics + (subjKey to updatedStat),
                incorrectQuestionIds = nextIncorrect
            )
        }

        _quizSession.update {
            it.copy(
                selectedOption = optionIndex,
                answers = it.answers + (it.currentIndex to optionIndex),
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuizQuestion() {
        val session = _quizSession.value
        if (session.questions.isEmpty()) return
        if (session.currentIndex + 1 < session.questions.size) {
            _quizSession.update { it.copy(currentIndex = it.currentIndex + 1, selectedOption = null) }
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        val session = _quizSession.value
        if (session.completed || session.questions.isEmpty()) return
        val today = todayKey()
        val total = session.questions.size.coerceAtLeast(1)
        val accuracy = ((session.score.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        val prevDate = _workspace.value.preferences.lastQuizDate
        val prevStreak = _workspace.value.preferences.streakCount
        val newStreak = when (prevDate) {
            today -> prevStreak.coerceAtLeast(1)
            yesterdayKey() -> prevStreak + 1
            else -> 1
        }
        val attempt = QuizAttempt(
            id = "att_${System.currentTimeMillis()}",
            userId = signedInUserId ?: "guest",
            track = session.filter.toCloudSafeId(),
            score = session.score.toLong(),
            totalQuestions = total.toLong(),
            accuracyPercent = accuracy.toLong(),
            language = currentLanguage().code,
            dateKey = today
        )
        mutateWorkspace { snap ->
            snap.copy(
                quizAttempts = (listOf(attempt) + snap.quizAttempts).take(50),
                preferences = snap.preferences.copy(
                    streakCount = newStreak,
                    lastQuizDate = today,
                    xpPoints = snap.preferences.xpPoints + (session.score * 10) + 15
                )
            )
        }
        _quizSession.update {
            it.copy(completed = true, updatedStreak = newStreak, isSaving = false)
        }
        cloudRepository?.let { repo ->
            val cloudFilter = runCatching { QuizFilter.valueOf(session.filter.toCloudSafeId()) }
                .getOrDefault(QuizFilter.MIXED)
            viewModelScope.launch {
                repo.recordQuizAttempt(cloudFilter, session.score, total, currentLanguage(), cloudProfile)
            }
        }
    }

    // --- Smart Study Planner & Exam Goals ---
    fun addTimetableSlot(
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String
    ) {
        val slot = TimetableSlot(
            id = "slot_${System.currentTimeMillis()}",
            userId = signedInUserId ?: "guest",
            title = title.trim().ifBlank { "Study Session" },
            subject = subject.trim().ifBlank { "General" },
            track = track.id,
            dayOfWeek = dayOfWeek.coerceIn(0, 6).toLong(),
            startTime = startTime.trim().ifBlank { "06:00 AM" },
            endTime = endTime.trim().ifBlank { "07:00 AM" },
            completed = false
        )
        mutateWorkspace { snap ->
            snap.copy(
                timetableSlots = (snap.timetableSlots + slot)
                    .sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }))
            )
        }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.addTimetableSlot(title, subject, track, dayOfWeek, startTime, endTime) }
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "टाइमटेबल में जोड़ा गया" else "Added to study planner"
    }

    fun updateTimetableSlot(
        slot: TimetableSlot,
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String
    ) {
        val updated = slot.copy(
            title = title.trim().ifBlank { slot.title },
            subject = subject.trim().ifBlank { slot.subject },
            track = track.id,
            dayOfWeek = dayOfWeek.coerceIn(0, 6).toLong(),
            startTime = startTime.trim().ifBlank { slot.startTime },
            endTime = endTime.trim().ifBlank { slot.endTime }
        )
        mutateWorkspace { snap ->
            snap.copy(
                timetableSlots = snap.timetableSlots.map { if (it.id == slot.id) updated else it }
                    .sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }))
            )
        }
        cloudRepository?.let { repo ->
            viewModelScope.launch {
                repo.updateTimetableSlot(slot.id, title, subject, track, dayOfWeek, startTime, endTime, slot.completed)
            }
        }
    }

    fun toggleTimetableDone(slot: TimetableSlot) {
        val next = !slot.completed
        mutateWorkspace { snap ->
            snap.copy(timetableSlots = snap.timetableSlots.map { if (it.id == slot.id) it.copy(completed = next) else it })
        }
        if (next) addXp(15)
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.toggleTimetableDone(slot.id, next) }
        }
    }

    fun deleteTimetableSlot(slotId: String) {
        mutateWorkspace { snap ->
            snap.copy(timetableSlots = snap.timetableSlots.filterNot { it.id == slotId })
        }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.deleteTimetableSlot(slotId) }
        }
    }

    fun addOrUpdateExamGoal(title: String, targetDateIso: String, dailyMinutes: Int, prioritySubject: String) {
        val goal = ExamGoal(
            id = "goal_${System.currentTimeMillis()}",
            title = title.trim().ifBlank { "Upcoming Exam" },
            targetDateIso = targetDateIso.trim().ifBlank { todayKey() },
            dailyTargetMinutes = dailyMinutes.coerceIn(30, 600),
            prioritySubject = prioritySubject.trim().ifBlank { "Mathematics" }
        )
        mutateWorkspace { it.copy(examGoals = (listOf(goal) + it.examGoals).take(10)) }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "परीक्षा लक्ष्य सहेजा गया" else "Exam goal saved"
    }

    fun deleteExamGoal(goalId: String) {
        mutateWorkspace { it.copy(examGoals = it.examGoals.filterNot { g -> g.id == goalId }) }
    }

    fun generateAiStudySuggestion() {
        if (!checkAndIncrementAiUsage()) return
        val lang = currentLanguage()
        val goal = _workspace.value.examGoals.firstOrNull()
        val examTitle = goal?.title ?: "Class ${_workspace.value.preferences.selectedClass} / ${_workspace.value.preferences.targetGovtExam.name}"
        val dailyMin = goal?.dailyTargetMinutes ?: 120
        val weak = _workspace.value.weakTopics.values
            .sortedBy { it.accuracyPercent }
            .take(3)
            .map { it.subject }
        viewModelScope.launch {
            _aiStudySuggestion.value = AiTaskState.Loading
            try {
                val suggestion = aiRepository.suggestStudyPlan(examTitle, weak, dailyMin, lang)
                _aiStudySuggestion.value = if (suggestion.isNotBlank()) {
                    AiTaskState.Success(suggestion)
                } else {
                    AiTaskState.Error("Empty suggestion returned. Please retry.")
                }
            } catch (e: Exception) {
                _aiStudySuggestion.value = AiTaskState.Error(e.localizedMessage ?: "Failed to create study suggestion.")
            }
        }
    }

    // --- Multi-Thread AI Teacher Chat ---
    fun createNewChatThread() {
        val id = "thread_${UUID.randomUUID().toString().take(8)}"
        val title = if (currentLanguage() == AppLanguage.HI) "नई बातचीत" else "New Conversation"
        val thread = ChatThread(id = id, title = title, contextTag = _aiTrackContext.value)
        mutateWorkspace { it.copy(chatThreads = listOf(thread) + it.chatThreads) }
        _activeThreadId.value = id
        _aiChatState.value = AiTaskState.Idle
    }

    fun selectChatThread(threadId: String) {
        _activeThreadId.value = threadId
        _aiChatState.value = AiTaskState.Idle
    }

    fun sendAiMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_aiChatState.value is AiTaskState.Loading || _aiChatState.value is AiTaskState.Streaming) return
        if (!checkAndIncrementAiUsage()) return

        val lang = currentLanguage()
        val ctx = _aiTrackContext.value
        val mode = _aiLearningMode.value
        val activeId = _activeThreadId.value
        val currentThread = _workspace.value.chatThreads.firstOrNull { it.id == activeId }
            ?: ChatThread(id = activeId, title = clean.take(30), contextTag = ctx)

        val userMsg = AiChatMessage(
            id = "m_${System.currentTimeMillis()}_u",
            userId = signedInUserId ?: "guest",
            role = ChatRole.USER.id,
            text = clean,
            trackContext = ctx,
            language = lang.code
        )
        val updatedTitle = if (currentThread.messages.isEmpty()) clean.take(36) else currentThread.title
        upsertThread(currentThread.copy(title = updatedTitle, messages = currentThread.messages + userMsg, updatedAtMs = System.currentTimeMillis()))

        viewModelScope.launch {
            _aiChatState.value = AiTaskState.Loading
            try {
                val reply = aiRepository.streamChatReply(
                    historyMessages = currentThread.messages,
                    userPrompt = clean,
                    trackContext = ctx,
                    language = lang,
                    learningMode = mode,
                    onPartialText = { partial -> _aiChatState.value = AiTaskState.Streaming(partial) }
                )
                if (reply.isNotBlank()) {
                    val botMsg = AiChatMessage(
                        id = "m_${System.currentTimeMillis()}_a",
                        userId = signedInUserId ?: "guest",
                        role = ChatRole.MODEL.id,
                        text = reply,
                        trackContext = ctx,
                        language = lang.code
                    )
                    val latestThread = _workspace.value.chatThreads.firstOrNull { it.id == activeId } ?: currentThread
                    upsertThread(latestThread.copy(messages = latestThread.messages + botMsg, updatedAtMs = System.currentTimeMillis()))
                    addXp(10)
                    _aiChatState.value = AiTaskState.Idle
                } else {
                    _aiChatState.value = AiTaskState.Error("Empty reply from AI Teacher. Please retry.")
                }
            } catch (e: TimeoutCancellationException) {
                _aiChatState.value = AiTaskState.Error("Request timed out. Please check internet and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat error", e)
                _aiChatState.value = AiTaskState.Error(e.localizedMessage ?: "AI Teacher could not reply right now.")
            }
        }
    }

    private fun upsertThread(thread: ChatThread) {
        mutateWorkspace { snap ->
            val rest = snap.chatThreads.filterNot { it.id == thread.id }
            snap.copy(chatThreads = (listOf(thread) + rest).take(20))
        }
    }

    fun clearCurrentChatThread() {
        val activeId = _activeThreadId.value
        mutateWorkspace { snap ->
            snap.copy(
                chatThreads = snap.chatThreads.map {
                    if (it.id == activeId) it.copy(messages = emptyList(), title = "New Chat") else it
                }
            )
        }
        _aiChatState.value = AiTaskState.Idle
    }

    fun clearAiChatError() {
        if (_aiChatState.value is AiTaskState.Error) _aiChatState.value = AiTaskState.Idle
    }

    // --- Two-Step Photo Question Solver (Extract -> Student Edit -> Solve) ---
    fun extractPhotoQuestionText(bitmap: Bitmap) {
        if (!checkAndIncrementAiUsage()) return
        val lang = currentLanguage()
        viewModelScope.launch {
            _photoOcrState.value = AiTaskState.Loading
            _photoSolverState.value = AiTaskState.Idle
            try {
                val extracted = aiRepository.extractQuestionTextFromPhoto(bitmap, lang)
                if (extracted.isNotBlank()) {
                    _photoExtractedText.value = extracted
                    _photoOcrState.value = AiTaskState.Success(extracted)
                } else {
                    _photoOcrState.value = AiTaskState.Error(
                        if (lang == AppLanguage.HI) "फ़ोटो से प्रश्न साफ़ नहीं पढ़ा जा सका। आप नीचे स्वयं लिख सकते हैं।"
                        else "Could not read text clearly. Try a brighter photo or type the question below."
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Photo OCR error", e)
                _photoOcrState.value = AiTaskState.Error(e.localizedMessage ?: "Image upload/extraction failed.")
            }
        }
    }

    fun updateExtractedPhotoText(text: String) {
        _photoExtractedText.value = text
    }

    fun solveVerifiedPhotoText(track: MainTrack) {
        val qText = _photoExtractedText.value.trim()
        if (qText.isEmpty()) return
        if (!checkAndIncrementAiUsage()) return
        val lang = currentLanguage()
        viewModelScope.launch {
            _photoSolverState.value = AiTaskState.Loading
            try {
                val solution = aiRepository.solveQuestionTextStream(
                    questionText = qText,
                    trackContext = "${_aiTrackContext.value} • ${track.id}",
                    language = lang,
                    learningMode = _aiLearningMode.value,
                    onPartialText = { partial -> _photoSolverState.value = AiTaskState.Streaming(partial) }
                )
                if (solution.isNotBlank()) {
                    _photoSolverState.value = AiTaskState.Success(solution)
                    addXp(15)
                } else {
                    _photoSolverState.value = AiTaskState.Error("Could not solve this question. Please edit the text and retry.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Photo solve error", e)
                _photoSolverState.value = AiTaskState.Error(e.localizedMessage ?: "Solution failed. Please retry.")
            }
        }
    }

    fun resetPhotoSolver() {
        _photoOcrState.value = AiTaskState.Idle
        _photoSolverState.value = AiTaskState.Idle
        _photoExtractedText.value = ""
    }

    fun saveSolvedDoubt(source: DoubtSource, track: MainTrack, question: String, solution: String) {
        val doubt = SolvedDoubt(
            id = "d_${System.currentTimeMillis()}",
            userId = signedInUserId ?: "guest",
            source = source.id,
            track = track.id,
            questionText = question.trim().ifBlank { "Saved Doubt" },
            solutionText = solution.trim(),
            language = currentLanguage().code
        )
        mutateWorkspace { it.copy(solvedDoubts = (listOf(doubt) + it.solvedDoubts).take(50)) }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.saveSolvedDoubt(source, track, doubt.questionText, doubt.solutionText, currentLanguage()) }
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "हल इतिहास में सहेजा गया" else "Saved to doubt history"
    }

    fun deleteSolvedDoubt(doubtId: String) {
        mutateWorkspace { it.copy(solvedDoubts = it.solvedDoubts.filterNot { d -> d.id == doubtId }) }
        cloudRepository?.let { repo ->
            viewModelScope.launch { repo.deleteSolvedDoubt(doubtId) }
        }
    }

    // --- AI Notes Maker ---
    fun generateAiNote(subject: String, topic: String, noteType: AiNoteType) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return
        if (!checkAndIncrementAiUsage()) return
        val lang = currentLanguage()
        val p = _workspace.value.preferences
        val classOrExam = "Class ${p.selectedClass} (${p.selectedBoard.id})"
        val cleanSubj = subject.trim().ifBlank { "General" }
        viewModelScope.launch {
            _notesMakerState.value = AiTaskState.Loading
            try {
                val (content, cards) = aiRepository.generateNotes(classOrExam, cleanSubj, cleanTopic, noteType, lang)
                if (content.isNotBlank()) {
                    val saved = SavedAiNote(
                        id = "note_${System.currentTimeMillis()}",
                        title = "$cleanTopic (${noteType.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }})",
                        subject = cleanSubj,
                        classOrExam = classOrExam,
                        noteType = noteType,
                        content = content,
                        flashcards = cards,
                        language = lang.code,
                        isAiGenerated = true
                    )
                    mutateWorkspace { it.copy(savedAiNotes = (listOf(saved) + it.savedAiNotes).take(60)) }
                    addXp(20)
                    _notesMakerState.value = AiTaskState.Success(content)
                } else {
                    _notesMakerState.value = AiTaskState.Error("No notes were returned. Please retry.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Notes maker error", e)
                _notesMakerState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to generate notes.")
            }
        }
    }

    fun updateSavedAiNote(noteId: String, newTitle: String, newContent: String) {
        mutateWorkspace { snap ->
            snap.copy(
                savedAiNotes = snap.savedAiNotes.map {
                    if (it.id == noteId) it.copy(title = newTitle.trim().ifBlank { it.title }, content = newContent) else it
                }
            )
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "नोट अपडेट हुआ" else "Note updated"
    }

    fun toggleSavedAiNoteBookmark(noteId: String) {
        mutateWorkspace { snap ->
            snap.copy(
                savedAiNotes = snap.savedAiNotes.map {
                    if (it.id == noteId) it.copy(bookmarked = !it.bookmarked) else it
                }
            )
        }
    }

    fun deleteSavedAiNote(noteId: String) {
        mutateWorkspace { snap ->
            snap.copy(savedAiNotes = snap.savedAiNotes.filterNot { it.id == noteId })
        }
    }

    // --- Admin Panel (Local Allowlist-Gated Operations) ---
    fun addAnnouncement(title: String, body: String, audience: String, isPremiumPreview: Boolean) {
        val ann = AdminAnnouncement(
            id = "ann_${System.currentTimeMillis()}",
            title = title.trim().ifBlank { "Announcement" },
            body = body.trim(),
            audience = audience,
            isPremiumPreview = isPremiumPreview,
            isLocalDraft = true
        )
        mutateWorkspace { it.copy(announcements = listOf(ann) + it.announcements) }
        _snackbarMessage.value = "Announcement saved (local preview)"
    }

    fun deleteAnnouncement(id: String) {
        mutateWorkspace { it.copy(announcements = it.announcements.filterNot { a -> a.id == id }) }
    }

    fun addCustomAdminLesson(title: String, subject: String, track: String, classLevel: Int, summary: String, isPremium: Boolean) {
        val lesson = CustomAdminLesson(
            id = "adm_l_${System.currentTimeMillis()}",
            title = title.trim(),
            subject = subject.trim().ifBlank { "General" },
            track = track,
            classLevel = classLevel,
            summary = summary.trim(),
            isPremiumFlag = isPremium
        )
        mutateWorkspace { it.copy(customLessons = listOf(lesson) + it.customLessons) }
        _snackbarMessage.value = "Lesson draft saved"
    }

    fun deleteCustomAdminLesson(id: String) {
        mutateWorkspace { it.copy(customLessons = it.customLessons.filterNot { l -> l.id == id }) }
    }

    fun reportQuestionOrNote(itemId: String, itemTitle: String, reason: String) {
        val report = QuestionReport(
            id = "rep_${System.currentTimeMillis()}",
            itemId = itemId,
            itemTitle = itemTitle,
            reason = reason.trim().ifBlank { "Needs verification" }
        )
        mutateWorkspace { it.copy(reports = listOf(report) + it.reports) }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "रिपोर्ट सबमिट की गई" else "Report submitted for review"
    }

    fun toggleReportResolved(reportId: String) {
        mutateWorkspace { snap ->
            snap.copy(
                reports = snap.reports.map {
                    if (it.id == reportId) it.copy(status = if (it.status == "OPEN") "RESOLVED" else "OPEN") else it
                }
            )
        }
    }

    // --- Gamification Badges ---
    fun computeBadges(): List<BadgeItem> {
        val snap = _workspace.value
        val completed = snap.chapterProgress.count { it.completed }
        val quizzes = snap.quizAttempts.size
        val streak = snap.preferences.streakCount
        val notes = snap.savedAiNotes.size
        return listOf(
            BadgeItem("first_step", BiText("First Chapter", "पहला अध्याय"), BiText("Complete 1 chapter note", "1 अध्याय पूरा करें"), completed >= 1),
            BadgeItem("quiz_starter", BiText("Quiz Starter", "क्विज़ शुरुआत"), BiText("Finish 1 practice quiz", "1 क्विज़ पूरा करें"), quizzes >= 1),
            BadgeItem("streak_3", BiText("3-Day Streak", "3-दिन स्ट्रीक"), BiText("Study 3 days in a row", "लगातार 3 दिन अभ्यास करें"), streak >= 3),
            BadgeItem("ai_scholar", BiText("AI Note Maker", "AI नोट्स मेकर"), BiText("Create 1 AI note or flashcard deck", "1 AI नोट या फ़्लैशकार्ड बनाएँ"), notes >= 1),
            BadgeItem("xp_250", BiText("Rising Scholar", "उभरता छात्र"), BiText("Reach Level 2 (250 XP)", "लेवल 2 (250 XP) प्राप्त करें"), snap.preferences.xpPoints >= 250)
        )
    }

    // --- Account & Personal Data Deletion ---
    fun deleteAllPersonalData(onFinished: () -> Unit) {
        viewModelScope.launch {
            cloudRepository?.deleteAllUserData()
            val clean = localStore.clearAll()
            _workspace.value = clean
            _aiChatState.value = AiTaskState.Idle
            _photoOcrState.value = AiTaskState.Idle
            _photoSolverState.value = AiTaskState.Idle
            _photoExtractedText.value = ""
            _notesMakerState.value = AiTaskState.Idle
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
                "आपका सभी व्यक्तिगत डेटा हटा दिया गया है।"
            } else {
                "All personal data has been deleted."
            }
            onFinished()
        }
    }
}
