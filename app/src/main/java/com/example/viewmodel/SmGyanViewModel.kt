package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AiErrorMapper
import com.example.core.ConnectivityObserver
import com.example.core.PersonalizationEngine
import com.example.core.PracticeEngine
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
import com.example.data.ContentProvenance
import com.example.data.CustomAdminLesson
import com.example.data.CustomTestSeries
import com.example.data.DoubtSource
import com.example.data.ExamGoal
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.ImportantQuestionItem
import com.example.data.ImportantQuestionType
import com.example.data.LocalGyanStore
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.AiModelPaper
import com.example.data.DescriptiveEvaluation
import com.example.data.MainTrack
import com.example.data.MindMapData
import com.example.data.PhotoSolveMode
import com.example.data.QuestionReport
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.QuizQuestion
import com.example.data.SavedAiNote
import com.example.data.SavedAiAnswer
import com.example.data.SavedRevisionQuestion
import com.example.data.DailyDigest
import com.example.data.DailyStudyMission
import com.example.data.ExamReadinessSummary
import com.example.data.LearningLevel
import com.example.data.RoadmapStep
import com.example.data.SmGyanRepository
import com.example.data.SolvedDoubt
import com.example.data.StudentPreferences
import com.example.data.StudyStream
import com.example.data.TimetableSlot
import com.example.data.UserFeedbackItem
import com.example.data.UserProfile
import com.example.data.WeakTopicStat
import com.example.data.WeeklyProgressReport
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
    val shuffleQuestions: Boolean = true,
    val shuffleOptions: Boolean = true,
    val isDailyChallenge: Boolean = false,
    val remainingSeconds: Int = 0,
    val updatedStreak: Int? = null,
    val isSaving: Boolean = false,
    val examMode: Boolean = true,
    val negativeMarkPerWrong: Double = 0.0,
    val wrongCount: Int = 0,
    val unansweredCount: Int = 0,
    val negativePenalty: Double = 0.0,
    val netScore: Double = 0.0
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

    private val _photoSolveMode = MutableStateFlow(PhotoSolveMode.GENERAL)
    val photoSolveMode: StateFlow<PhotoSolveMode> = _photoSolveMode.asStateFlow()

    private val _similarQuestionsState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val similarQuestionsState: StateFlow<AiTaskState> = _similarQuestionsState.asStateFlow()

    private val _similarQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val similarQuestions: StateFlow<List<QuizQuestion>> = _similarQuestions.asStateFlow()

    private val _notesMakerState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val notesMakerState: StateFlow<AiTaskState> = _notesMakerState.asStateFlow()

    private val _noteFlashcardsBusyId = MutableStateFlow<String?>(null)
    val noteFlashcardsBusyId: StateFlow<String?> = _noteFlashcardsBusyId.asStateFlow()

    private val _mindMapState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val mindMapState: StateFlow<AiTaskState> = _mindMapState.asStateFlow()

    private val _latestMindMap = MutableStateFlow<MindMapData?>(null)
    val latestMindMap: StateFlow<MindMapData?> = _latestMindMap.asStateFlow()

    private val _modelPaperState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val modelPaperState: StateFlow<AiTaskState> = _modelPaperState.asStateFlow()

    private val _latestModelPaper = MutableStateFlow<AiModelPaper?>(null)
    val latestModelPaper: StateFlow<AiModelPaper?> = _latestModelPaper.asStateFlow()

    private val _descriptiveEvalState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val descriptiveEvalState: StateFlow<AiTaskState> = _descriptiveEvalState.asStateFlow()

    private val _latestDescriptiveEval = MutableStateFlow<DescriptiveEvaluation?>(null)
    val latestDescriptiveEval: StateFlow<DescriptiveEvaluation?> = _latestDescriptiveEval.asStateFlow()

    private val _aiQuizLoading = MutableStateFlow(false)
    val aiQuizLoading: StateFlow<Boolean> = _aiQuizLoading.asStateFlow()

    private val _aiImportantQsState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiImportantQsState: StateFlow<AiTaskState> = _aiImportantQsState.asStateFlow()

    private val _aiStudySuggestion = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiStudySuggestion: StateFlow<AiTaskState> = _aiStudySuggestion.asStateFlow()

    private val _dailyDigestState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val dailyDigestState: StateFlow<AiTaskState> = _dailyDigestState.asStateFlow()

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
    private var lastChatPrompt: String? = null
    private var lastPhotoBitmap: Bitmap? = null
    private var lastPhotoSolveTrack: MainTrack = MainTrack.SCHOOL
    private var lastNoteRequest: Triple<String, String, AiNoteType>? = null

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

    fun refreshConnectivity() {
        val online = connectivityObserver.isCurrentlyOnline()
        _isOnline.value = online
        val lang = currentLanguage()
        _snackbarMessage.value = if (online) {
            if (lang == AppLanguage.HI) "इंटरनेट कनेक्शन बहाल हो गया। लाइव AI अब उपलब्ध है।"
            else "Internet connection restored. Live AI is ready."
        } else {
            if (lang == AppLanguage.HI) "अभी भी ऑफ़लाइन हैं। डाउनलोड किए नोट्स व सहेजे क्विज़ उपलब्ध हैं।"
            else "Still offline. Saved notes and cached quizzes remain available."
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
        val board = when (p.selectedBoard) {
            BoardType.CBSE -> "CBSE"
            BoardType.MP_BOARD -> "MP Board"
            BoardType.OTHER -> "Other Board"
        }
        val weakSubj = _workspace.value.weakTopics.values
            .filter { it.totalAttempted > 0 && it.accuracyPercent < 70 }
            .minByOrNull { it.accuracyPercent }?.subject
        val weakPart = if (weakSubj != null) " • Needs Focus: $weakSubj" else ""
        _aiTrackContext.value = "Class ${p.selectedClass} • $board • ${p.selectedStream.name} • Target: ${p.targetGovtExam.name}$weakPart"
    }

    private fun checkAndIncrementAiUsage(): Boolean {
        val today = todayKey()
        val p = _workspace.value.preferences
        val usedToday = if (p.aiUsageDateKey == today) p.aiRequestsToday else 0
        if (!_isOnline.value) {
            val err = AiErrorMapper.offlineError(p.language)
            _snackbarMessage.value = err.message
            return false
        }
        // No artificial local daily cap — only real Gemini API quota/rate errors are enforced.
        mutatePrefs {
            it.copy(
                aiRequestsToday = usedToday + 1,
                aiUsageDateKey = today
            )
        }
        return true
    }

    private fun refundAiUsage() {
        val today = todayKey()
        mutatePrefs { p ->
            if (p.aiUsageDateKey == today && p.aiRequestsToday > 0) {
                p.copy(aiRequestsToday = p.aiRequestsToday - 1)
            } else {
                p
            }
        }
    }

    fun effectiveAiUsageToday(): Int {
        val p = _workspace.value.preferences
        return if (p.aiUsageDateKey == todayKey()) p.aiRequestsToday else 0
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
                selectedClass = classLevel.coerceIn(1, 12),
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
                selectedClass = classLevel.coerceIn(1, 12),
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
        setLanguage(currentLanguage().next())
    }

    fun setPhotoSolveMode(mode: PhotoSolveMode) {
        _photoSolveMode.value = mode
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

    fun markChapterStudied(chapterId: String) {
        if (chapterId.isBlank()) return
        val today = todayKey()
        val p = _workspace.value.preferences
        if (p.lastStudiedChapterId == chapterId && p.missionDateKey == today && p.missionChapterRevised) return
        mutatePrefs { cur ->
            val sameDay = cur.missionDateKey == today
            cur.copy(
                lastStudiedChapterId = chapterId,
                missionDateKey = today,
                missionChapterRevised = true,
                missionWeakPracticed = if (sameDay) cur.missionWeakPracticed else false
            )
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

    // --- Combined Quiz Bank (Bundled + Admin Original/Licensed MCQs) ---
    fun combinedQuizBank(): List<QuizQuestion> {
        val adminMcqs = _workspace.value.customImportantQuestions
            .filter { it.type == ImportantQuestionType.MCQ && it.options.size >= 4 }
            .map { imp ->
                QuizQuestion(
                    id = imp.id,
                    track = if (imp.classLevel == 0) MainTrack.GOVT else MainTrack.MP_BOARD,
                    filter = if (imp.classLevel == 0) QuizFilter.MIXED else QuizFilter.MP_BOARD,
                    subject = imp.subject,
                    prompt = imp.question,
                    options = imp.options.take(4),
                    correctIndex = imp.correctIndex.coerceIn(0, 3),
                    explanation = if (imp.explanation.en.isNotBlank()) imp.explanation else imp.answer,
                    isAiGenerated = imp.provenance == ContentProvenance.AI_PRACTICE
                )
            }
        return ExtendedCatalog.allQuizzesCombined + adminMcqs
    }

    // --- Quizzes & Mock Tests (Repeatable, Shuffle Questions & Options, Daily 5-Q, Retry Wrong, AI Quiz) ---
    fun startQuiz(
        filter: QuizFilter,
        timedMode: Boolean = false,
        shuffleQuestions: Boolean = _quizSession.value.shuffleQuestions,
        shuffleOptions: Boolean = _quizSession.value.shuffleOptions
    ) {
        val allPool = combinedQuizBank()
        val rawPool = if (filter == QuizFilter.MIXED) {
            allPool
        } else {
            val matched = allPool.filter { it.filter == filter }
            if (matched.isNotEmpty()) matched else allPool
        }
        val prepared = PracticeEngine.prepareQuizQuestions(
            questions = rawPool,
            shuffleQuestions = shuffleQuestions,
            shuffleOptions = shuffleOptions
        ).take(10)
        _quizSession.value = QuizSessionState(
            filter = filter,
            questions = prepared,
            timedMode = timedMode,
            shuffleQuestions = shuffleQuestions,
            shuffleOptions = shuffleOptions,
            isDailyChallenge = false,
            remainingSeconds = if (timedMode) prepared.size * 45 else 0,
            negativeMarkPerWrong = filter.negativeMarkPerWrong
        )
    }

    fun startDailyChallenge(
        shuffleOptions: Boolean = true
    ) {
        val today = todayKey()
        val base = PracticeEngine.pickDailyChallengeQuestions(combinedQuizBank(), today, count = 5)
        val prepared = PracticeEngine.prepareQuizQuestions(
            questions = base,
            shuffleQuestions = false,
            shuffleOptions = shuffleOptions
        )
        _quizSession.value = QuizSessionState(
            filter = QuizFilter.MIXED,
            titleOverride = if (currentLanguage() == AppLanguage.HI) "दैनिक 5-प्रश्न चैलेंज" else "Daily 5-Question Challenge",
            questions = prepared,
            timedMode = true,
            shuffleQuestions = false,
            shuffleOptions = shuffleOptions,
            isDailyChallenge = true,
            remainingSeconds = prepared.size * 45
        )
    }

    fun startCustomTestSeries(series: CustomTestSeries) {
        val bank = combinedQuizBank().associateBy { it.id }
        val selected = series.questionIds.mapNotNull { bank[it] }.ifEmpty { combinedQuizBank().take(5) }
        val prepared = PracticeEngine.prepareQuizQuestions(
            questions = selected,
            shuffleQuestions = _quizSession.value.shuffleQuestions,
            shuffleOptions = _quizSession.value.shuffleOptions
        )
        _quizSession.value = QuizSessionState(
            filter = QuizFilter.MIXED,
            titleOverride = series.title,
            questions = prepared,
            timedMode = true,
            shuffleQuestions = _quizSession.value.shuffleQuestions,
            shuffleOptions = _quizSession.value.shuffleOptions,
            isDailyChallenge = false,
            remainingSeconds = series.durationMinutes.coerceAtLeast(1) * 60
        )
    }

    fun updateQuizShuffle(shuffleQuestions: Boolean, shuffleOptions: Boolean) {
        _quizSession.update { it.copy(shuffleQuestions = shuffleQuestions, shuffleOptions = shuffleOptions) }
    }

    fun startRetryIncorrectQuiz() {
        val ids = _workspace.value.incorrectQuestionIds
        val pool = combinedQuizBank().filter { it.id in ids }
        if (pool.isEmpty()) {
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
                "पुनः प्रयास हेतु कोई गलत प्रश्न नहीं मिला!"
            } else {
                "No incorrect questions queued to retry yet!"
            }
            return
        }
        val prepared = PracticeEngine.prepareQuizQuestions(
            questions = pool,
            shuffleQuestions = true,
            shuffleOptions = _quizSession.value.shuffleOptions
        )
        markWeakMissionPracticed()
        _quizSession.value = QuizSessionState(
            filter = QuizFilter.MIXED,
            titleOverride = if (currentLanguage() == AppLanguage.HI) "गलत प्रश्नों का पुनः अभ्यास" else "Retry Incorrect Questions",
            questions = prepared,
            timedMode = false,
            shuffleQuestions = true,
            shuffleOptions = _quizSession.value.shuffleOptions
        )
    }

    fun markWeakMissionPracticed() {
        val today = todayKey()
        mutatePrefs { cur ->
            val sameDay = cur.missionDateKey == today
            cur.copy(
                missionDateKey = today,
                missionChapterRevised = if (sameDay) cur.missionChapterRevised else false,
                missionWeakPracticed = true
            )
        }
    }

    fun startWeakTopicPracticeQuiz() {
        val snap = _workspace.value
        if (snap.incorrectQuestionIds.isNotEmpty()) {
            startRetryIncorrectQuiz()
            return
        }
        val weakest = snap.weakTopics.values
            .filter { it.totalAttempted >= 1 }
            .minByOrNull { it.accuracyPercent }
        val bank = combinedQuizBank()
        val pool = if (weakest != null) {
            bank.filter {
                it.subject.en.contains(weakest.subject, ignoreCase = true) ||
                    weakest.subject.contains(it.subject.en, ignoreCase = true)
            }.ifEmpty { bank }
        } else {
            bank
        }
        markWeakMissionPracticed()
        val prepared = PracticeEngine.prepareQuizQuestions(
            questions = pool,
            shuffleQuestions = true,
            shuffleOptions = _quizSession.value.shuffleOptions
        ).take(5)
        val title = if (weakest != null) {
            if (currentLanguage() == AppLanguage.HI) "${weakest.subject} अभ्यास" else "${weakest.subject} Weak-Topic Practice"
        } else {
            if (currentLanguage() == AppLanguage.HI) "प्रारंभिक विषय जाँच" else "Quick Baseline Check"
        }
        _quizSession.value = QuizSessionState(
            filter = QuizFilter.MIXED,
            titleOverride = title,
            questions = prepared,
            timedMode = false,
            shuffleQuestions = true,
            shuffleOptions = _quizSession.value.shuffleOptions
        )
    }

    fun retakeCurrentQuiz() {
        val cur = _quizSession.value
        if (cur.isDailyChallenge) {
            startDailyChallenge(shuffleOptions = cur.shuffleOptions)
        } else if (cur.titleOverride != null && cur.questions.isNotEmpty()) {
            val prepared = PracticeEngine.prepareQuizQuestions(
                questions = cur.questions,
                shuffleQuestions = cur.shuffleQuestions,
                shuffleOptions = cur.shuffleOptions
            )
            _quizSession.value = cur.copy(
                questions = prepared,
                currentIndex = 0,
                selectedOption = null,
                answers = emptyMap(),
                completed = false,
                score = 0,
                remainingSeconds = if (cur.timedMode) prepared.size * 45 else 0,
                updatedStreak = null,
                wrongCount = 0,
                unansweredCount = 0,
                negativePenalty = 0.0,
                netScore = 0.0
            )
        } else {
            startQuiz(cur.filter, cur.timedMode, cur.shuffleQuestions, cur.shuffleOptions)
        }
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
                    refundAiUsage()
                    _snackbarMessage.value = AiErrorMapper.emptyReplyError(lang).message
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _snackbarMessage.value = AiErrorMapper.fromThrowable(e, lang).message
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _snackbarMessage.value = mapped.message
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
        if (session.completed) return
        val currentQ = session.questions.getOrNull(session.currentIndex) ?: return

        if (session.examMode) {
            // Exam Mode: allow changing selected answer freely until Submit Test
            _quizSession.update {
                it.copy(
                    selectedOption = optionIndex,
                    answers = it.answers + (it.currentIndex to optionIndex)
                )
            }
            return
        }

        if (session.selectedOption != null) return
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

    fun previousQuizQuestion() {
        val session = _quizSession.value
        if (session.questions.isEmpty() || session.completed) return
        if (session.currentIndex > 0) {
            val prevIdx = session.currentIndex - 1
            _quizSession.update {
                it.copy(
                    currentIndex = prevIdx,
                    selectedOption = it.answers[prevIdx]
                )
            }
        }
    }

    fun jumpToQuizQuestion(index: Int) {
        val session = _quizSession.value
        if (session.questions.isEmpty() || session.completed) return
        val clamped = index.coerceIn(0, session.questions.lastIndex)
        _quizSession.update {
            it.copy(
                currentIndex = clamped,
                selectedOption = it.answers[clamped]
            )
        }
    }

    fun nextQuizQuestion() {
        val session = _quizSession.value
        if (session.questions.isEmpty() || session.completed) return
        if (session.currentIndex + 1 < session.questions.size) {
            val nextIdx = session.currentIndex + 1
            _quizSession.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOption = it.answers[nextIdx]
                )
            }
        } else if (!session.examMode) {
            finishQuiz()
        }
    }

    fun submitQuizNow() {
        finishQuiz()
    }

    private fun finishQuiz() {
        val session = _quizSession.value
        if (session.completed || session.questions.isEmpty()) return
        val today = todayKey()
        val total = session.questions.size.coerceAtLeast(1)

        var correctTotal = 0
        var wrongTotal = 0
        var unansweredTotal = 0
        session.questions.forEachIndexed { idx, q ->
            val chosen = session.answers[idx]
            when {
                chosen == null -> unansweredTotal++
                chosen == q.correctIndex -> correctTotal++
                else -> wrongTotal++
            }
        }
        val computedScore = if (session.examMode) correctTotal else session.score
        val computedWrong = if (session.examMode) wrongTotal else (session.answers.size - session.score).coerceAtLeast(0)
        val computedUnanswered = if (session.examMode) unansweredTotal else (total - session.answers.size).coerceAtLeast(0)
        val negPerWrong = session.negativeMarkPerWrong.coerceAtLeast(0.0)
        val penalty = ((computedWrong * negPerWrong) * 100.0).toInt() / 100.0
        val netScore = (((computedScore - penalty).coerceAtLeast(0.0)) * 100.0).toInt() / 100.0

        val accuracy = ((computedScore.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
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
            score = computedScore.toLong(),
            totalQuestions = total.toLong(),
            accuracyPercent = accuracy.toLong(),
            language = currentLanguage().code,
            dateKey = today
        )
        mutateWorkspace { snap ->
            var nextWeak = snap.weakTopics
            var nextIncorrect = snap.incorrectQuestionIds
            if (session.examMode) {
                session.questions.forEachIndexed { idx, q ->
                    val chosen = session.answers[idx]
                    val isCorrect = chosen != null && chosen == q.correctIndex
                    val subjKey = q.subject.en
                    val prev = nextWeak[subjKey] ?: WeakTopicStat(subjKey, 0, 0)
                    nextWeak = nextWeak + (subjKey to prev.copy(
                        totalAttempted = prev.totalAttempted + 1,
                        correctCount = prev.correctCount + if (isCorrect) 1 else 0
                    ))
                    nextIncorrect = if (isCorrect) {
                        nextIncorrect - q.id
                    } else {
                        nextIncorrect + q.id
                    }
                }
            }
            snap.copy(
                weakTopics = nextWeak,
                incorrectQuestionIds = nextIncorrect,
                quizAttempts = listOf(attempt) + snap.quizAttempts,
                preferences = snap.preferences.copy(
                    streakCount = newStreak,
                    lastQuizDate = today,
                    lastDailyChallengeDate = if (session.isDailyChallenge) today else snap.preferences.lastDailyChallengeDate,
                    xpPoints = snap.preferences.xpPoints + (computedScore * 10) + if (session.isDailyChallenge) 30 else 15
                )
            )
        }
        _quizSession.update {
            it.copy(
                score = computedScore,
                completed = true,
                updatedStreak = newStreak,
                isSaving = false,
                wrongCount = computedWrong,
                unansweredCount = computedUnanswered,
                negativePenalty = penalty,
                netScore = netScore
            )
        }
        cloudRepository?.let { repo ->
            val cloudFilter = runCatching { QuizFilter.valueOf(session.filter.toCloudSafeId()) }
                .getOrDefault(QuizFilter.MIXED)
            viewModelScope.launch {
                repo.recordQuizAttempt(cloudFilter, computedScore, total, currentLanguage(), cloudProfile)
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
        mutateWorkspace { it.copy(examGoals = listOf(goal) + it.examGoals) }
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
                if (suggestion.isNotBlank()) {
                    _aiStudySuggestion.value = AiTaskState.Success(suggestion)
                } else {
                    refundAiUsage()
                    _aiStudySuggestion.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _aiStudySuggestion.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study suggestion error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _aiStudySuggestion.value = AiTaskState.Error(mapped.message)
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

    fun sendAiMessage(prompt: String, appendUserMessage: Boolean = true) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_aiChatState.value is AiTaskState.Loading || _aiChatState.value is AiTaskState.Streaming) return
        val lang = currentLanguage()
        if (!_isOnline.value) {
            lastChatPrompt = clean
            _aiChatState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return

        lastChatPrompt = clean
        val ctx = _aiTrackContext.value
        val mode = _aiLearningMode.value
        val activeId = _activeThreadId.value
        val currentThread = _workspace.value.chatThreads.firstOrNull { it.id == activeId }
            ?: ChatThread(id = activeId, title = clean.take(30), contextTag = ctx)

        val historySnapshot = if (appendUserMessage) {
            currentThread.messages
        } else {
            // When retrying, drop trailing unanswered user turn from history snapshot so Gemini never gets [user, user]
            currentThread.messages.dropLastWhile { it.role == ChatRole.USER.id }
        }

        if (appendUserMessage) {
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
        }

        val activePrefs = _workspace.value.preferences
        val effectiveLevel = PersonalizationEngine.deriveEffectiveLearningLevel(
            selected = activePrefs.learningLevel,
            attempts = _workspace.value.quizAttempts,
            weakTopics = _workspace.value.weakTopics
        )
        val memoryForPrompt = if (activePrefs.aiMemoryEnabled) {
            activePrefs.aiMemorySummary.takeIf { it.isNotBlank() }
        } else null

        viewModelScope.launch {
            _aiChatState.value = AiTaskState.Loading
            try {
                val reply = aiRepository.streamChatReply(
                    historyMessages = historySnapshot,
                    userPrompt = clean,
                    trackContext = ctx,
                    language = lang,
                    learningMode = mode,
                    learningLevel = effectiveLevel,
                    memorySummary = memoryForPrompt,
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
                    // Update rolling AI memory strictly when opted in
                    if (_workspace.value.preferences.aiMemoryEnabled) {
                        mutatePrefs { cur ->
                            cur.copy(
                                aiMemorySummary = PersonalizationEngine.updateMemorySummary(cur.aiMemorySummary, clean)
                            )
                        }
                    }
                    addXp(10)
                    lastChatPrompt = null
                    _aiChatState.value = AiTaskState.Idle
                } else {
                    refundAiUsage()
                    _aiChatState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _aiChatState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _aiChatState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun retryLastAiMessage() {
        val last = lastChatPrompt ?: _workspace.value.chatThreads
            .firstOrNull { it.id == _activeThreadId.value }
            ?.messages?.lastOrNull { it.role == ChatRole.USER.id }?.text
        if (!last.isNullOrBlank()) {
            sendAiMessage(last, appendUserMessage = false)
        }
    }

    private fun upsertThread(thread: ChatThread) {
        mutateWorkspace { snap ->
            val rest = snap.chatThreads.filterNot { it.id == thread.id }
            snap.copy(chatThreads = listOf(thread) + rest)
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
        lastPhotoBitmap = bitmap
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _photoOcrState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _photoOcrState.value = AiTaskState.Loading
            _photoSolverState.value = AiTaskState.Idle
            try {
                val extracted = aiRepository.extractQuestionTextFromPhoto(bitmap, lang, _photoSolveMode.value)
                if (extracted.isNotBlank()) {
                    _photoExtractedText.value = extracted
                    _photoOcrState.value = AiTaskState.Success(extracted)
                } else {
                    refundAiUsage()
                    _photoOcrState.value = AiTaskState.Error(
                        if (lang == AppLanguage.HI) "फ़ोटो से प्रश्न साफ़ नहीं पढ़ा जा सका। आप नीचे स्वयं लिख सकते हैं या पुनः प्रयास करें।"
                        else "Could not read text clearly. Try a brighter photo, edit manually below, or tap Retry."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _photoOcrState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo OCR error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _photoOcrState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun retryLastPhotoOcr() {
        val bmp = lastPhotoBitmap ?: return
        extractPhotoQuestionText(bmp)
    }

    fun updateExtractedPhotoText(text: String) {
        _photoExtractedText.value = text
    }

    fun solveVerifiedPhotoText(track: MainTrack) {
        val qText = _photoExtractedText.value.trim()
        if (qText.isEmpty()) return
        lastPhotoSolveTrack = track
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _photoSolverState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _photoSolverState.value = AiTaskState.Loading
            try {
                val solution = aiRepository.solveQuestionTextStream(
                    questionText = qText,
                    trackContext = "${_aiTrackContext.value} • ${track.id}",
                    language = lang,
                    learningMode = _aiLearningMode.value,
                    photoMode = _photoSolveMode.value,
                    onPartialText = { partial -> _photoSolverState.value = AiTaskState.Streaming(partial) }
                )
                if (solution.isNotBlank()) {
                    _photoSolverState.value = AiTaskState.Success(solution)
                    addXp(15)
                } else {
                    refundAiUsage()
                    _photoSolverState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _photoSolverState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo solve error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _photoSolverState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun retryLastPhotoSolve() {
        solveVerifiedPhotoText(lastPhotoSolveTrack)
    }

    fun resetPhotoSolver() {
        lastPhotoBitmap = null
        _photoOcrState.value = AiTaskState.Idle
        _photoSolverState.value = AiTaskState.Idle
        _photoExtractedText.value = ""
        _similarQuestionsState.value = AiTaskState.Idle
        _similarQuestions.value = emptyList()
    }

    fun generateSimilarQuestionsFromDoubt(questionText: String) {
        val clean = questionText.trim()
        if (clean.isEmpty()) return
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _similarQuestionsState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _similarQuestionsState.value = AiTaskState.Loading
            try {
                val qs = aiRepository.generateSimilarQuestions(clean, _aiTrackContext.value, lang, count = 3)
                if (qs.isNotEmpty()) {
                    _similarQuestions.value = qs
                    _similarQuestionsState.value = AiTaskState.Success(
                        if (lang == AppLanguage.HI) "${qs.size} समान अभ्यास प्रश्न तैयार हैं।"
                        else "${qs.size} similar practice questions ready."
                    )
                } else {
                    refundAiUsage()
                    _similarQuestionsState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _similarQuestionsState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Similar Qs error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _similarQuestionsState.value = AiTaskState.Error(mapped.message)
            }
        }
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
        mutateWorkspace { it.copy(solvedDoubts = listOf(doubt) + it.solvedDoubts) }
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
        val cleanSubj = subject.trim().ifBlank { "General" }
        lastNoteRequest = Triple(cleanSubj, cleanTopic, noteType)
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _notesMakerState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        val p = _workspace.value.preferences
        val classOrExam = "Class ${p.selectedClass} (${p.selectedBoard.id})"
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
                    mutateWorkspace { it.copy(savedAiNotes = listOf(saved) + it.savedAiNotes) }
                    addXp(20)
                    _notesMakerState.value = AiTaskState.Success(content)
                } else {
                    refundAiUsage()
                    _notesMakerState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _notesMakerState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Notes maker error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _notesMakerState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun retryLastNoteGeneration() {
        val req = lastNoteRequest ?: return
        generateAiNote(req.first, req.second, req.third)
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

    // --- Opt-In AI Memory, Learning Level, Saved Answers & Flashcards From Notes ---
    fun setAiMemoryEnabled(enabled: Boolean) {
        mutatePrefs { it.copy(aiMemoryEnabled = enabled) }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            if (enabled) "AI सत्र मेमोरी चालू की गई" else "AI सत्र मेमोरी रोकी गई"
        } else {
            if (enabled) "AI session memory enabled" else "AI session memory paused"
        }
    }

    fun clearAiMemory() {
        mutatePrefs { it.copy(aiMemorySummary = "") }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            "सहेजी गई AI मेमोरी साफ़ की गई"
        } else {
            "Saved AI memory cleared"
        }
    }

    fun setLearningLevel(level: LearningLevel) {
        mutatePrefs { it.copy(learningLevel = level) }
    }

    fun computeEffectiveLearningLevel(): LearningLevel {
        val snap = _workspace.value
        return PersonalizationEngine.deriveEffectiveLearningLevel(
            selected = snap.preferences.learningLevel,
            attempts = snap.quizAttempts,
            weakTopics = snap.weakTopics
        )
    }

    fun saveAiAnswer(title: String, content: String, contextTag: String = _aiTrackContext.value) {
        val cleanContent = content.trim()
        if (cleanContent.isEmpty()) return
        val ans = SavedAiAnswer(
            id = "ans_${System.currentTimeMillis()}",
            title = title.trim().ifBlank { "AI Explanation" }.take(64),
            contextTag = contextTag.take(48),
            content = cleanContent,
            language = currentLanguage().code
        )
        mutateWorkspace { snap ->
            val deduped = snap.savedAiAnswers.filterNot { it.content == cleanContent }
            snap.copy(savedAiAnswers = listOf(ans) + deduped)
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            "मेरी लर्निंग लाइब्रेरी में सहेजा गया"
        } else {
            "Saved to My Learning Library"
        }
    }

    fun deleteSavedAiAnswer(answerId: String) {
        mutateWorkspace { snap ->
            snap.copy(savedAiAnswers = snap.savedAiAnswers.filterNot { it.id == answerId })
        }
    }

    fun generateFlashcardsForSavedNote(noteId: String) {
        val note = _workspace.value.savedAiNotes.firstOrNull { it.id == noteId } ?: return
        if (_noteFlashcardsBusyId.value != null) return
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _snackbarMessage.value = AiErrorMapper.offlineError(lang).message
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _noteFlashcardsBusyId.value = noteId
            try {
                val cards = aiRepository.generateFlashcardsFromNote(
                    noteTitle = note.title,
                    subject = note.subject,
                    noteContent = note.content,
                    language = lang
                )
                if (cards.isNotEmpty()) {
                    mutateWorkspace { snap ->
                        snap.copy(
                            savedAiNotes = snap.savedAiNotes.map {
                                if (it.id == noteId) it.copy(flashcards = cards) else it
                            }
                        )
                    }
                    addXp(15)
                    _snackbarMessage.value = if (lang == AppLanguage.HI) {
                        "${cards.size} फ़्लैशकार्ड इस नोट से तैयार!"
                    } else {
                        "${cards.size} flashcards generated from this note!"
                    }
                } else {
                    refundAiUsage()
                    _snackbarMessage.value = AiErrorMapper.emptyReplyError(lang).message
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _snackbarMessage.value = AiErrorMapper.fromThrowable(e, lang).message
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Flashcards from note error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _snackbarMessage.value = mapped.message
            } finally {
                _noteFlashcardsBusyId.value = null
            }
        }
    }

    fun computeDailyStudyMission(): DailyStudyMission {
        val snap = _workspace.value
        return PersonalizationEngine.buildDailyStudyMission(
            prefs = snap.preferences,
            todayKey = todayKey(),
            allChapters = ExtendedCatalog.allChaptersCombined,
            chapterProgress = snap.chapterProgress,
            timetableSlots = snap.timetableSlots,
            weakTopics = snap.weakTopics,
            incorrectCount = snap.incorrectQuestionIds.size,
            language = currentLanguage()
        )
    }

    fun computeSmartLearningPath(track: MainTrack = MainTrack.SCHOOL, subjectFilter: String? = null): List<RoadmapStep> {
        val snap = _workspace.value
        return PersonalizationEngine.buildSmartLearningPath(
            allChapters = ExtendedCatalog.allChaptersCombined,
            progressList = snap.chapterProgress,
            weakTopics = snap.weakTopics,
            selectedClass = snap.preferences.selectedClass,
            selectedBoard = snap.preferences.selectedBoard,
            track = track,
            subjectFilter = subjectFilter
        )
    }

    fun generatePreExamRevisionSchedule() {
        val snap = _workspace.value
        val lang = currentLanguage()
        val weakestSubjects = snap.weakTopics.values
            .filter { it.totalAttempted >= 1 }
            .sortedBy { it.accuracyPercent }
            .map { it.subject }
            .ifEmpty {
                listOfNotNull(
                    snap.examGoals.firstOrNull()?.prioritySubject?.takeIf { it.isNotBlank() },
                    "Mathematics",
                    "Science"
                ).distinct()
            }
        val cal = Calendar.getInstance()
        val baseDay = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        val newSlots = mutableListOf<TimetableSlot>()
        weakestSubjects.take(3).forEachIndexed { i, subj ->
            val day = (baseDay + i) % 7
            val label = if (lang == AppLanguage.HI) "$subj परीक्षा रिवीज़न" else "$subj Exam Revision"
            val exists = snap.timetableSlots.any { it.dayOfWeek.toInt() == day && it.title.equals(label, ignoreCase = true) }
            if (!exists) {
                newSlots.add(
                    TimetableSlot(
                        id = "rev_${System.currentTimeMillis()}_$i",
                        userId = signedInUserId ?: "guest",
                        title = label,
                        subject = subj,
                        track = MainTrack.SCHOOL.id,
                        dayOfWeek = day.toLong(),
                        startTime = "06:30 PM",
                        endTime = "07:15 PM",
                        completed = false
                    )
                )
            }
        }
        if (newSlots.isEmpty()) {
            _snackbarMessage.value = if (lang == AppLanguage.HI) {
                "रिवीज़न स्लॉट पहले से प्लानर में मौजूद हैं।"
            } else {
                "Revision slots are already scheduled in your planner."
            }
            return
        }
        mutateWorkspace { cur ->
            cur.copy(timetableSlots = (cur.timetableSlots + newSlots).sortedWith(compareBy({ it.dayOfWeek }, { it.startTime })))
        }
        _snackbarMessage.value = if (lang == AppLanguage.HI) {
            "${newSlots.size} प्री-एग्ज़ाम रिवीज़न स्लॉट जोड़े गए!"
        } else {
            "Added ${newSlots.size} pre-exam revision slot(s) to Planner!"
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

    // --- Revision Question Bookmarks (Unbounded Local) ---
    fun toggleSaveRevisionQuestion(
        sourceId: String,
        subject: String,
        prompt: String,
        answerOrExplanation: String,
        provenance: ContentProvenance
    ) {
        val existing = _workspace.value.savedRevisionQuestions.firstOrNull { it.sourceId == sourceId }
        if (existing != null) {
            mutateWorkspace { snap ->
                snap.copy(savedRevisionQuestions = snap.savedRevisionQuestions.filterNot { it.sourceId == sourceId })
            }
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "रिवीज़न सूची से हटाया गया" else "Removed from revision list"
        } else {
            val item = SavedRevisionQuestion(
                id = "revq_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}",
                sourceId = sourceId,
                subject = subject,
                prompt = prompt,
                answerOrExplanation = answerOrExplanation,
                provenance = provenance
            )
            mutateWorkspace { snap ->
                snap.copy(savedRevisionQuestions = listOf(item) + snap.savedRevisionQuestions)
            }
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) "रिवीज़न के लिए सहेजा गया" else "Saved for revision"
        }
    }

    fun deleteSavedRevisionQuestion(id: String) {
        mutateWorkspace { snap ->
            snap.copy(savedRevisionQuestions = snap.savedRevisionQuestions.filterNot { it.id == id })
        }
    }

    // --- AI Important Question Generator (Practice Only) ---
    fun generateImportantQuestionsWithAi(
        board: BoardType,
        classLevel: Int,
        subject: String,
        chapter: String
    ) {
        val lang = currentLanguage()
        val cleanSubj = subject.trim().ifBlank { "Science" }
        val cleanChap = chapter.trim().ifBlank { "Key Concepts" }
        if (!_isOnline.value) {
            _aiImportantQsState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return

        viewModelScope.launch {
            _aiImportantQsState.value = AiTaskState.Loading
            try {
                val items = aiRepository.generateImportantQuestions(
                    board = board,
                    classLevel = classLevel,
                    subject = cleanSubj,
                    chapter = cleanChap,
                    language = lang,
                    count = 5
                )
                if (items.isNotEmpty()) {
                    mutateWorkspace { snap ->
                        snap.copy(customImportantQuestions = items + snap.customImportantQuestions)
                    }
                    addXp(20)
                    _aiImportantQsState.value = AiTaskState.Success(
                        if (lang == AppLanguage.HI) "${items.size} AI अभ्यास प्रश्न जोड़े गए (परीक्षा में आने की गारंटी नहीं)।"
                        else "Added ${items.size} AI practice questions (not guaranteed in exams)."
                    )
                } else {
                    refundAiUsage()
                    _aiImportantQsState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _aiImportantQsState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI important questions error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _aiImportantQsState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun clearImportantQsState() {
        _aiImportantQsState.value = AiTaskState.Idle
    }

    // --- Admin Content Management (Original / Licensed vs AI Practice) & Daily AI Limit ---
    fun updateDailyAiLimit(limit: Int) {
        val safe = limit.coerceIn(1, 500)
        mutatePrefs { it.copy(dailyAiLimit = safe) }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            "दैनिक AI सीमा $safe अपडेट की गई"
        } else {
            "Daily AI limit updated to $safe"
        }
    }

    fun addOrUpdateAdminQuestion(
        existingId: String?,
        board: BoardType,
        classLevel: Int,
        subject: String,
        chapter: String,
        type: ImportantQuestionType,
        questionText: String,
        answerText: String,
        explanationText: String,
        marks: Int,
        provenance: ContentProvenance,
        sourceLabel: String,
        sourceYear: Int?,
        mcqOptions: List<String> = emptyList(),
        correctIndex: Int = 0
    ) {
        val cleanQ = questionText.trim()
        val cleanA = answerText.trim()
        if (cleanQ.isEmpty() || cleanA.isEmpty()) return
        val cleanSubj = subject.trim().ifBlank { "General" }
        val cleanChap = chapter.trim().ifBlank { "General" }
        val safeProvenance = if (provenance == ContentProvenance.VERIFIED_PYQ && sourceYear == null) {
            ContentProvenance.ORIGINAL_LICENSED
        } else {
            provenance
        }
        val safeLabel = sourceLabel.trim().ifBlank {
            when (safeProvenance) {
                ContentProvenance.VERIFIED_PYQ -> "Verified PYQ ($sourceYear)"
                ContentProvenance.ORIGINAL_LICENSED -> "Admin Original / Licensed"
                ContentProvenance.SAMPLE_PRACTICE -> "Sample Practice"
                ContentProvenance.AI_PRACTICE -> "AI Practice • Not Guaranteed"
            }
        }
        val item = ImportantQuestionItem(
            id = existingId ?: "adm_q_${System.currentTimeMillis()}",
            board = board,
            classLevel = classLevel,
            subject = BiText(cleanSubj, cleanSubj),
            chapter = BiText(cleanChap, cleanChap),
            type = type,
            question = BiText(cleanQ, cleanQ),
            answer = BiText(cleanA, cleanA),
            explanation = BiText(explanationText.trim(), explanationText.trim()),
            options = mcqOptions.map { it.trim() }.filter { it.isNotEmpty() }.take(4).map { BiText(it, it) },
            correctIndex = correctIndex.coerceIn(0, 3),
            marks = marks.coerceIn(1, 10),
            provenance = safeProvenance,
            sourceLabel = safeLabel,
            sourceYear = sourceYear
        )
        mutateWorkspace { snap ->
            val rest = snap.customImportantQuestions.filterNot { it.id == item.id }
            snap.copy(customImportantQuestions = listOf(item) + rest)
        }
        _snackbarMessage.value = if (existingId == null) "Question saved (local draft)" else "Question updated"
    }

    fun deleteAdminQuestion(id: String) {
        mutateWorkspace { snap ->
            snap.copy(customImportantQuestions = snap.customImportantQuestions.filterNot { it.id == id })
        }
    }

    fun addOrUpdateCustomTestSeries(
        existingId: String?,
        title: String,
        category: String,
        classLevel: Int,
        durationMinutes: Int,
        questionIds: List<String>,
        sourceAttribution: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val series = CustomTestSeries(
            id = existingId ?: "ts_${System.currentTimeMillis()}",
            title = cleanTitle,
            category = category.trim().ifBlank { "MP_BOARD" },
            classLevel = classLevel.coerceIn(0, 12),
            durationMinutes = durationMinutes.coerceIn(1, 180),
            questionIds = questionIds,
            provenance = ContentProvenance.ORIGINAL_LICENSED,
            sourceAttribution = sourceAttribution.trim().ifBlank { "Admin Original / Licensed Draft" }
        )
        mutateWorkspace { snap ->
            val rest = snap.customTestSeries.filterNot { it.id == series.id }
            snap.copy(customTestSeries = listOf(series) + rest)
        }
        _snackbarMessage.value = if (existingId == null) "Test series saved" else "Test series updated"
    }

    fun deleteCustomTestSeries(id: String) {
        mutateWorkspace { snap ->
            snap.copy(customTestSeries = snap.customTestSeries.filterNot { it.id == id })
        }
    }

    fun updateReminderPreferences(enabled: Boolean, hour: Int, minute: Int) {
        mutatePrefs {
            it.copy(
                reminderEnabled = enabled,
                reminderHour = hour.coerceIn(0, 23),
                reminderMinute = minute.coerceIn(0, 59)
            )
        }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            if (enabled) "रिवीज़न रिमाइंडर चालू किया गया" else "रिवीज़न रिमाइंडर बंद किया गया"
        } else {
            if (enabled) "Revision reminder enabled" else "Revision reminder turned off"
        }
    }

    fun computeWeeklyProgress(): WeeklyProgressReport =
        PracticeEngine.computeWeeklyProgressReport(
            attempts = _workspace.value.quizAttempts,
            weakTopics = _workspace.value.weakTopics
        )

    // --- Mind Maps, Model Papers & Descriptive Answer Evaluation ---
    fun generateMindMap(subject: String, topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return
        val cleanSubj = subject.trim().ifBlank { "General" }
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _mindMapState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        val classLevel = _workspace.value.preferences.selectedClass
        viewModelScope.launch {
            _mindMapState.value = AiTaskState.Loading
            try {
                val map = aiRepository.generateMindMap(cleanTopic, cleanSubj, classLevel, lang)
                if (map != null) {
                    _latestMindMap.value = map
                    mutateWorkspace { snap -> snap.copy(savedMindMaps = listOf(map) + snap.savedMindMaps) }
                    addXp(20)
                    _mindMapState.value = AiTaskState.Success(map.centralTopic)
                } else {
                    refundAiUsage()
                    _mindMapState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _mindMapState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mind map error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _mindMapState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun selectMindMap(map: MindMapData) {
        _latestMindMap.value = map
    }

    fun deleteMindMap(id: String) {
        mutateWorkspace { snap -> snap.copy(savedMindMaps = snap.savedMindMaps.filterNot { it.id == id }) }
        if (_latestMindMap.value?.id == id) _latestMindMap.value = _workspace.value.savedMindMaps.firstOrNull()
    }

    fun generateModelPaper(board: BoardType, classLevel: Int, subject: String, totalMarks: Int = 80) {
        val cleanSubj = subject.trim().ifBlank { "Science" }
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _modelPaperState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _modelPaperState.value = AiTaskState.Loading
            try {
                val paper = aiRepository.generateModelPaper(board, classLevel, cleanSubj, totalMarks, lang)
                if (paper != null) {
                    _latestModelPaper.value = paper
                    mutateWorkspace { snap -> snap.copy(savedModelPapers = listOf(paper) + snap.savedModelPapers) }
                    addXp(25)
                    _modelPaperState.value = AiTaskState.Success(paper.title)
                } else {
                    refundAiUsage()
                    _modelPaperState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _modelPaperState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Model paper error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _modelPaperState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    fun selectModelPaper(paper: AiModelPaper) {
        _latestModelPaper.value = paper
    }

    fun deleteModelPaper(id: String) {
        mutateWorkspace { snap -> snap.copy(savedModelPapers = snap.savedModelPapers.filterNot { it.id == id }) }
        if (_latestModelPaper.value?.id == id) _latestModelPaper.value = _workspace.value.savedModelPapers.firstOrNull()
    }

    fun evaluateDescriptiveAnswer(question: String, studentAnswer: String, maxMarks: Int = 5) {
        val cleanQ = question.trim()
        val cleanA = studentAnswer.trim()
        if (cleanQ.isEmpty() || cleanA.isEmpty()) return
        val lang = currentLanguage()
        if (!_isOnline.value) {
            _descriptiveEvalState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _descriptiveEvalState.value = AiTaskState.Loading
            try {
                val eval = aiRepository.evaluateDescriptiveAnswer(cleanQ, cleanA, maxMarks, lang)
                if (eval != null) {
                    _latestDescriptiveEval.value = eval
                    addXp(15)
                    _descriptiveEvalState.value = AiTaskState.Success(eval.feedbackSummary.ifBlank { "${eval.score}/${eval.maxMarks}" })
                } else {
                    refundAiUsage()
                    _descriptiveEvalState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _descriptiveEvalState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Descriptive eval error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _descriptiveEvalState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    // --- Feedback, Bug & AI Answer Reporting ---
    fun submitFeedback(category: String, message: String, relatedContext: String = "") {
        val clean = message.trim()
        if (clean.isEmpty()) return
        val item = UserFeedbackItem(
            id = "fb_${System.currentTimeMillis()}",
            category = category.ifBlank { "FEEDBACK" },
            message = clean,
            relatedContext = relatedContext.take(180)
        )
        mutateWorkspace { snap -> snap.copy(feedbackItems = listOf(item) + snap.feedbackItems) }
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            "फ़ीडबैक सहेजा गया। धन्यवाद!"
        } else {
            "Feedback saved locally for review. Thank you!"
        }
    }

    fun reportAiAnswer(snippet: String, reason: String = "Inaccurate or unclear AI explanation") {
        submitFeedback(category = "AI_ERROR", message = reason, relatedContext = snippet.take(160))
        reportQuestionOrNote("ai_reply_${System.currentTimeMillis()}", "AI Teacher Reply", reason)
    }

    fun toggleFeedbackResolved(id: String) {
        mutateWorkspace { snap ->
            snap.copy(
                feedbackItems = snap.feedbackItems.map {
                    if (it.id == id) it.copy(status = if (it.status == "OPEN") "RESOLVED" else "OPEN") else it
                }
            )
        }
    }

    fun deleteFeedback(id: String) {
        mutateWorkspace { snap -> snap.copy(feedbackItems = snap.feedbackItems.filterNot { it.id == id }) }
    }

    // --- Adaptive Learning Recommendations & Exam Countdown ---
    fun nextExamCountdown(): Pair<ExamGoal, Int>? {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayMs = runCatching { sdf.parse(todayKey())?.time }.getOrNull() ?: return null
        val upcoming = _workspace.value.examGoals.mapNotNull { goal ->
            val targetMs = runCatching { sdf.parse(goal.targetDateIso)?.time }.getOrNull() ?: return@mapNotNull null
            val days = ((targetMs - todayMs) / (1000L * 60L * 60L * 24L)).toInt()
            if (days >= 0) goal to days else null
        }
        return upcoming.minByOrNull { it.second }
    }

    fun computeAdaptiveRecommendations(): List<String> {
        val snap = _workspace.value
        val lang = currentLanguage()
        val tips = mutableListOf<String>()
        val weakest = snap.weakTopics.values
            .filter { it.totalAttempted >= 1 }
            .minByOrNull { it.accuracyPercent }
        if (weakest != null && weakest.accuracyPercent < 70) {
            tips += when (lang) {
                AppLanguage.HI -> "${weakest.subject} में सटीकता ${weakest.accuracyPercent}% है — आज इसका 15 मिनट रिवीज़न करें।"
                AppLanguage.HINGLISH -> "${weakest.subject} me accuracy ${weakest.accuracyPercent}% hai — aaj iska 15-min revision aur Whiteboard mode try karo."
                AppLanguage.EN -> "Focus on ${weakest.subject} (${weakest.accuracyPercent}% accuracy) with a 15-min Whiteboard session today."
            }
        }
        if (snap.incorrectQuestionIds.isNotEmpty()) {
            val n = snap.incorrectQuestionIds.size
            tips += when (lang) {
                AppLanguage.HI -> "$n गलत प्रश्नों का पुनः अभ्यास बाकी है। Tests टैब से Retry करें।"
                AppLanguage.HINGLISH -> "$n incorrect questions pending hain — Tests tab se Retry Incorrect start karo."
                AppLanguage.EN -> "You have $n missed questions queued — clear them via Retry Incorrect in Tests."
            }
        }
        if (snap.preferences.lastDailyChallengeDate != todayKey()) {
            tips += when (lang) {
                AppLanguage.HI -> "आज का 5-प्रश्न दैनिक चैलेंज पूरा करके +30 बोनस XP पाएँ।"
                AppLanguage.HINGLISH -> "Aaj ka Daily 5-Question Challenge solve karke +30 bonus XP kamao."
                AppLanguage.EN -> "Complete today's Daily 5-Question Challenge for +30 bonus XP."
            }
        }
        if (tips.isEmpty()) {
            tips += when (lang) {
                AppLanguage.HI -> "बढ़िया गति! आज एक नए अध्याय का Mind Map या Model Paper बनाएँ।"
                AppLanguage.HINGLISH -> "Great streak! Aaj ek naye chapter ka Mind Map ya Model Paper generate karo."
                AppLanguage.EN -> "Great momentum! Generate a Mind Map or AI Model Paper for your next chapter."
            }
        }
        return tips
    }

    // --- Gamification Badges ---
    fun computeBadges(): List<BadgeItem> {
        val snap = _workspace.value
        val completed = snap.chapterProgress.count { it.completed }
        val quizzes = snap.quizAttempts.size
        val streak = snap.preferences.streakCount
        val notes = snap.savedAiNotes.size + snap.savedMindMaps.size
        return listOf(
            BadgeItem("first_step", BiText("First Chapter", "पहला अध्याय"), BiText("Complete 1 chapter note", "1 अध्याय पूरा करें"), completed >= 1),
            BadgeItem("quiz_starter", BiText("Quiz Starter", "क्विज़ शुरुआत"), BiText("Finish 1 practice quiz", "1 क्विज़ पूरा करें"), quizzes >= 1),
            BadgeItem("streak_3", BiText("3-Day Streak", "3-दिन स्ट्रीक"), BiText("Study 3 days in a row", "लगातार 3 दिन अभ्यास करें"), streak >= 3),
            BadgeItem("ai_scholar", BiText("AI Note Maker", "AI नोट्स मेकर"), BiText("Create 1 AI note, mind map or deck", "1 AI नोट, माइंड मैप या कार्ड बनाएँ"), notes >= 1),
            BadgeItem("xp_250", BiText("Rising Scholar", "उभरता छात्र"), BiText("Reach Level 2 (250 XP)", "लेवल 2 (250 XP) प्राप्त करें"), snap.preferences.xpPoints >= 250)
        )
    }

    // --- Real Gemini Daily Digest (Current Affairs + Static GK + Vocab, cached by date) ---
    fun generateDailyDigest(forceRefresh: Boolean = false) {
        val today = todayKey()
        val lang = currentLanguage()
        val existing = _workspace.value.dailyDigest
        if (!forceRefresh && existing != null && existing.dateKey == today && existing.language == lang.code) {
            _dailyDigestState.value = AiTaskState.Success(today)
            return
        }
        if (!_isOnline.value) {
            _dailyDigestState.value = AiTaskState.Error(AiErrorMapper.offlineError(lang).message)
            return
        }
        if (!checkAndIncrementAiUsage()) return
        viewModelScope.launch {
            _dailyDigestState.value = AiTaskState.Loading
            try {
                val digest = aiRepository.generateDailyDigest(today, lang)
                if (digest != null) {
                    mutateWorkspace { it.copy(dailyDigest = digest) }
                    addXp(10)
                    _dailyDigestState.value = AiTaskState.Success(today)
                } else {
                    refundAiUsage()
                    _dailyDigestState.value = AiTaskState.Error(AiErrorMapper.emptyReplyError(lang).message)
                }
            } catch (e: TimeoutCancellationException) {
                refundAiUsage()
                _dailyDigestState.value = AiTaskState.Error(AiErrorMapper.fromThrowable(e, lang).message)
            } catch (e: CancellationException) {
                refundAiUsage()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Daily digest error", e)
                val mapped = AiErrorMapper.fromThrowable(e, lang)
                if (mapped.shouldRefundQuota) refundAiUsage()
                _dailyDigestState.value = AiTaskState.Error(mapped.message)
            }
        }
    }

    // --- Government Exam Readiness Dashboard ---
    fun computeExamReadiness(exam: GovtExamCategory): ExamReadinessSummary {
        val snap = _workspace.value
        val examChapters = ExtendedCatalog.allChaptersCombined.filter { it.govtCategory == exam }
        val completedIds = snap.chapterProgress.filter { it.completed }.map { it.chapterId }.toSet()
        val completedCount = examChapters.count { it.id in completedIds }
        val totalCount = examChapters.size

        val safeTrackKey = runCatching { QuizFilter.valueOf(exam.name).toCloudSafeId() }.getOrDefault("GOVT")
        val matchingAttempts = snap.quizAttempts.filter {
            it.track.equals(exam.name, ignoreCase = true) ||
                it.track.equals(safeTrackKey, ignoreCase = true)
        }
        val avgAcc = if (matchingAttempts.isNotEmpty()) {
            matchingAttempts.map { it.accuracyPercent.toInt() }.average().toInt().coerceIn(0, 100)
        } else 0

        val chapterRatio = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        val readiness = if (matchingAttempts.isNotEmpty()) {
            ((chapterRatio * 0.5) + (avgAcc * 0.5)).toInt().coerceIn(0, 100)
        } else {
            chapterRatio.coerceIn(0, 100)
        }
        val examSubjects = examChapters.map { it.subject.en }.toSet()
        val weakest = snap.weakTopics.values
            .filter { it.totalAttempted > 0 && (examSubjects.isEmpty() || it.subject in examSubjects) }
            .minByOrNull { it.accuracyPercent }?.subject

        return ExamReadinessSummary(
            exam = exam,
            totalChapters = totalCount,
            completedChapters = completedCount,
            quizAttemptsCount = matchingAttempts.size,
            avgAccuracyPercent = avgAcc,
            readinessPercent = readiness,
            weakestSubject = weakest
        )
    }

    // --- Audience Growth: Referral Code & Sharing ---
    fun ensureReferralCode(): String {
        val existing = _workspace.value.preferences.referralCode.trim()
        if (existing.isNotBlank()) return existing
        val seed = (_workspace.value.preferences.displayName + "_" + (signedInUserId ?: "LOCAL")).hashCode()
        val suffix = ((seed.toLong() and 0x7FFFFFFFL) % 9000L + 1000L).toString()
        val code = "SMGYAN-$suffix"
        mutatePrefs { it.copy(referralCode = code) }
        return code
    }

    fun recordSharedResult() {
        mutatePrefs { it.copy(sharedResultsCount = it.sharedResultsCount + 1) }
        addXp(10)
        _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
            "शेयर करने के लिए धन्यवाद! (+10 XP)"
        } else {
            "Thanks for sharing! (+10 XP)"
        }
    }

    fun startHomeworkAssist(subject: String) {
        val p = _workspace.value.preferences
        val cleanSubj = subject.trim().ifBlank { "General" }
        _aiLearningMode.value = AiLearningMode.STEP_BY_STEP
        _aiTrackContext.value = "Class ${p.selectedClass} • ${p.selectedBoard.id} • Homework Help • $cleanSubj"
        _pendingChatDraft.value = if (p.language == AppLanguage.HI) {
            "कक्षा ${p.selectedClass} ($cleanSubj) होमवर्क मदद: कृपया मेरा प्रश्न चरण-दर-चरण हल करें — "
        } else {
            "Class ${p.selectedClass} ($cleanSubj) Homework Help: Please solve my question step-by-step — "
        }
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
            _mindMapState.value = AiTaskState.Idle
            _latestMindMap.value = null
            _modelPaperState.value = AiTaskState.Idle
            _latestModelPaper.value = null
            _descriptiveEvalState.value = AiTaskState.Idle
            _latestDescriptiveEval.value = null
            _similarQuestions.value = emptyList()
            _similarQuestionsState.value = AiTaskState.Idle
            _dailyDigestState.value = AiTaskState.Idle
            _snackbarMessage.value = if (currentLanguage() == AppLanguage.HI) {
                "आपका सभी व्यक्तिगत डेटा हटा दिया गया है।"
            } else {
                "All personal data has been deleted."
            }
            onFinished()
        }
    }
}
