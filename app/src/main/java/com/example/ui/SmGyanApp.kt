package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.ConnectivityObserver
import com.example.core.signOutFromGoogle
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.GovtExamCategory
import com.example.data.LocalGyanStore
import com.example.data.LocalizedStrings
import com.example.data.MainTrack
import com.example.data.SmGyanRepository
import com.example.data.AiLearningMode
import com.example.ui.components.DockedBottomNavBar
import com.example.ui.components.FloatingDockItem
import com.example.ui.components.OfflineStatusBanner
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiStudioTab
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.ChapterNoteDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImportantQuestionsScreen
import com.example.ui.screens.LearningLibraryScreen
import com.example.ui.screens.LibraryFilter
import com.example.ui.screens.MonetizationPreviewScreen
import com.example.ui.screens.MyProgressScreen
import com.example.ui.screens.OfficialInfoScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PapersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.theme.SmGyanTheme
import com.example.viewmodel.SmGyanViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    LEARN(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_learn"),
    AI(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    TESTS(Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_tests"),
    PROFILE(Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

private enum class RailDestination(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, "rail_home"),
    AI(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "rail_ai"),
    DOUBT_SOLVER(Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt, "rail_doubt_solver"),
    STUDY_TOOLS(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "rail_study_tools"),
    TESTS(Icons.Rounded.Quiz, Icons.Outlined.Quiz, "rail_tests"),
    PROGRESS(Icons.Rounded.Assessment, Icons.Outlined.Assessment, "rail_progress"),
    PROFILE(Icons.Rounded.Person, Icons.Outlined.Person, "rail_profile")
}

private sealed interface SubRoute {
    data object None : SubRoute
    data object Papers : SubRoute
    data object ImportantQuestions : SubRoute
    data object Timetable : SubRoute
    data object AdminPanel : SubRoute
    data object MonetizationPreview : SubRoute
    data object MyProgress : SubRoute
    data object LearningLibrary : SubRoute
    data object OfficialInfo : SubRoute
    data class ChapterDetail(val chapter: ChapterNote) : SubRoute
}

@Composable
fun SmGyanRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (showSplash) {
        SmGyanTheme(darkTheme = false, useDevanagari = false) {
            SplashScreen(onFinished = { showSplash = false })
        }
    } else {
        val uid = currentUser?.uid
        val displayName = currentUser?.displayName.orEmpty().ifBlank {
            currentUser?.email?.substringBefore("@").orEmpty()
        }.ifBlank { null }
        val email = currentUser?.email

        // Guest mode uses key="guest" with null cloudRepository (ZERO Firestore calls)
        // Signed-in mode scopes ViewModel cleanly to current Firebase UID
        key(uid ?: "guest") {
            SmGyanWorkspaceHost(
                signedInUserId = uid,
                signedInDisplayName = displayName,
                signedInEmail = email,
                onAuthChanged = { currentUser = Firebase.auth.currentUser }
            )
        }
    }
}

@Composable
private fun SmGyanWorkspaceHost(
    signedInUserId: String?,
    signedInDisplayName: String?,
    signedInEmail: String?,
    onAuthChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: SmGyanViewModel = viewModel(
        key = signedInUserId ?: "guest",
        factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                SmGyanViewModel(
                    localStore = LocalGyanStore(appCtx),
                    connectivityObserver = ConnectivityObserver(appCtx),
                    cloudRepository = if (signedInUserId != null) SmGyanRepository(appCtx) else null,
                    signedInUserId = signedInUserId,
                    signedInDisplayName = signedInDisplayName
                )
            }
        }
    )

    val workspace by viewModel.workspace.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val activeThreadId by viewModel.activeThreadId.collectAsStateWithLifecycle()
    val aiLearningMode by viewModel.aiLearningMode.collectAsStateWithLifecycle()
    val aiTrackContext by viewModel.aiTrackContext.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val photoOcrState by viewModel.photoOcrState.collectAsStateWithLifecycle()
    val photoExtractedText by viewModel.photoExtractedText.collectAsStateWithLifecycle()
    val photoSolverState by viewModel.photoSolverState.collectAsStateWithLifecycle()
    val photoSolveMode by viewModel.photoSolveMode.collectAsStateWithLifecycle()
    val similarQuestionsState by viewModel.similarQuestionsState.collectAsStateWithLifecycle()
    val similarQuestions by viewModel.similarQuestions.collectAsStateWithLifecycle()
    val notesMakerState by viewModel.notesMakerState.collectAsStateWithLifecycle()
    val mindMapState by viewModel.mindMapState.collectAsStateWithLifecycle()
    val latestMindMap by viewModel.latestMindMap.collectAsStateWithLifecycle()
    val modelPaperState by viewModel.modelPaperState.collectAsStateWithLifecycle()
    val latestModelPaper by viewModel.latestModelPaper.collectAsStateWithLifecycle()
    val descriptiveEvalState by viewModel.descriptiveEvalState.collectAsStateWithLifecycle()
    val latestDescriptiveEval by viewModel.latestDescriptiveEval.collectAsStateWithLifecycle()
    val aiQuizLoading by viewModel.aiQuizLoading.collectAsStateWithLifecycle()
    val aiImportantQsState by viewModel.aiImportantQsState.collectAsStateWithLifecycle()
    val aiStudySuggestion by viewModel.aiStudySuggestion.collectAsStateWithLifecycle()
    val pendingDraft by viewModel.pendingChatDraft.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val noteFlashcardsBusyId by viewModel.noteFlashcardsBusyId.collectAsStateWithLifecycle()
    val dailyDigestState by viewModel.dailyDigestState.collectAsStateWithLifecycle()

    val prefs = workspace.preferences
    val language = prefs.language
    val darkMode = prefs.darkMode

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearSnackbar()
        }
    }

    SmGyanTheme(darkTheme = darkMode, useDevanagari = language == AppLanguage.HI) {
        if (!prefs.onboardingCompleted) {
            OnboardingScreen(
                language = language,
                darkMode = darkMode,
                initialName = prefs.displayName,
                initialClass = prefs.selectedClass,
                initialBoard = prefs.selectedBoard,
                initialStream = prefs.selectedStream,
                initialExam = prefs.targetGovtExam,
                onToggleLanguage = viewModel::toggleLanguage,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onContinueGuest = { name, cls, board, stream, exam ->
                    viewModel.completeOnboarding(name, language, darkMode, cls, board, stream, exam)
                },
                onGoogleSignedIn = { name, cls, board, stream, exam ->
                    viewModel.completeOnboarding(name, language, darkMode, cls, board, stream, exam)
                    onAuthChanged()
                }
            )
            return@SmGyanTheme
        }

        var activeTab by remember { mutableStateOf(MainTab.HOME) }
        var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
        var studyTrack by remember { mutableStateOf(MainTrack.SCHOOL) }
        var studySubjectFilter by remember { mutableStateOf<String?>(null) }
        var govtCategory by remember { mutableStateOf(prefs.targetGovtExam) }
        var aiInitialTab by remember { mutableStateOf(AiStudioTab.CHAT) }
        var openStudyHubRoadmap by remember { mutableStateOf(false) }
        var libraryInitialFilter by remember { mutableStateOf(LibraryFilter.SAVED_AI) }

        BackHandler(enabled = subRoute is SubRoute.None && activeTab != MainTab.HOME) {
            activeTab = MainTab.HOME
        }

        fun openAiWithPrompt(prompt: String, contextTag: String) {
            viewModel.setAiTrackContext(contextTag)
            viewModel.setPendingChatDraft(prompt)
            aiInitialTab = AiStudioTab.CHAT
            subRoute = SubRoute.None
            activeTab = MainTab.AI
        }

        val badges = remember(workspace.chapterProgress, workspace.quizAttempts, workspace.savedAiNotes, prefs.xpPoints, prefs.streakCount) {
            viewModel.computeBadges()
        }
        val weeklyReport = remember(workspace.quizAttempts, workspace.weakTopics) {
            viewModel.computeWeeklyProgress()
        }
        val adaptiveTips = remember(workspace.weakTopics, workspace.incorrectQuestionIds, prefs.lastDailyChallengeDate, language) {
            viewModel.computeAdaptiveRecommendations()
        }
        val countdown = remember(workspace.examGoals) {
            viewModel.nextExamCountdown()
        }
        val dailyMission = remember(
            prefs.streakCount,
            prefs.lastDailyChallengeDate,
            prefs.missionDateKey,
            prefs.missionChapterRevised,
            prefs.missionWeakPracticed,
            workspace.chapterProgress,
            workspace.weakTopics,
            workspace.incorrectQuestionIds,
            workspace.quizAttempts,
            language
        ) {
            viewModel.computeDailyStudyMission()
        }
        val libraryItemCount = remember(
            workspace.savedAiAnswers,
            workspace.savedAiNotes,
            workspace.chapterProgress,
            workspace.solvedDoubts,
            workspace.quizAttempts,
            workspace.offlineChapterIds
        ) {
            workspace.savedAiAnswers.size +
                workspace.savedAiNotes.size +
                workspace.chapterProgress.count { it.bookmarked } +
                workspace.solvedDoubts.size +
                workspace.quizAttempts.size +
                workspace.offlineChapterIds.size
        }
        val todayStamp = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        val dailyChallengeDone = prefs.lastDailyChallengeDate == todayStamp
        val savedQuestionSourceIds = remember(workspace.savedRevisionQuestions) {
            workspace.savedRevisionQuestions.map { it.sourceId }.toSet()
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val contentSlot: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod) {
                    OfflineStatusBanner(
                        isOnline = isOnline,
                        language = language,
                        onRetryConnection = viewModel::refreshConnectivity,
                        onOpenSavedNotes = {
                            libraryInitialFilter = LibraryFilter.OFFLINE
                            subRoute = SubRoute.LearningLibrary
                        }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        when (val route = subRoute) {
                            is SubRoute.Papers -> PapersScreen(
                                language = language,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAskAi = { prompt -> openAiWithPrompt(prompt, "MP_BOARD") },
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.ImportantQuestions -> ImportantQuestionsScreen(
                                language = language,
                                isOnline = isOnline,
                                initialBoard = prefs.selectedBoard,
                                initialClass = prefs.selectedClass,
                                customQuestions = workspace.customImportantQuestions,
                                savedRevisionQuestions = workspace.savedRevisionQuestions,
                                aiState = aiImportantQsState,
                                aiUsageToday = viewModel.effectiveAiUsageToday(),
                                aiDailyLimit = prefs.dailyAiLimit,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onGenerateAiQuestions = viewModel::generateImportantQuestionsWithAi,
                                onToggleSaveQuestion = viewModel::toggleSaveRevisionQuestion,
                                onDeleteSavedQuestion = viewModel::deleteSavedRevisionQuestion,
                                onOpenPapers = { subRoute = SubRoute.Papers },
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.Timetable -> TimetableScreen(
                                language = language,
                                slots = workspace.timetableSlots,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAddSlot = viewModel::addTimetableSlot,
                                onUpdateSlot = viewModel::updateTimetableSlot,
                                onToggleDone = viewModel::toggleTimetableDone,
                                onDeleteSlot = viewModel::deleteTimetableSlot,
                                onGenerateRevisionPlan = viewModel::generatePreExamRevisionSchedule,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.AdminPanel -> AdminPanelScreen(
                                signedInEmail = signedInEmail,
                                language = language,
                                announcements = workspace.announcements,
                                customLessons = workspace.customLessons,
                                customQuestions = workspace.customImportantQuestions,
                                customTestSeries = workspace.customTestSeries,
                                reports = workspace.reports,
                                aiUsageToday = viewModel.effectiveAiUsageToday(),
                                dailyAiLimit = prefs.dailyAiLimit,
                                completedChaptersCount = workspace.chapterProgress.count { it.completed },
                                quizAttemptsCount = workspace.quizAttempts.size,
                                onUpdateDailyAiLimit = viewModel::updateDailyAiLimit,
                                onAddOrUpdateQuestion = viewModel::addOrUpdateAdminQuestion,
                                onDeleteQuestion = viewModel::deleteAdminQuestion,
                                onAddOrUpdateTestSeries = viewModel::addOrUpdateCustomTestSeries,
                                onDeleteTestSeries = viewModel::deleteCustomTestSeries,
                                onAddAnnouncement = viewModel::addAnnouncement,
                                onDeleteAnnouncement = viewModel::deleteAnnouncement,
                                onAddLesson = viewModel::addCustomAdminLesson,
                                onDeleteLesson = viewModel::deleteCustomAdminLesson,
                                onToggleReportResolved = viewModel::toggleReportResolved,
                                feedbackItems = workspace.feedbackItems,
                                onToggleFeedbackResolved = viewModel::toggleFeedbackResolved,
                                onDeleteFeedback = viewModel::deleteFeedback,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.MonetizationPreview -> MonetizationPreviewScreen(
                                language = language,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.MyProgress -> MyProgressScreen(
                                snapshot = workspace,
                                language = language,
                                weeklyReport = weeklyReport,
                                badges = badges,
                                recommendations = adaptiveTips,
                                countdown = countdown,
                                onBack = { subRoute = SubRoute.None },
                                onOpenAiTeacher = {
                                    aiInitialTab = AiStudioTab.CHAT
                                    subRoute = SubRoute.None
                                    activeTab = MainTab.AI
                                },
                                onStartDailyQuiz = {
                                    viewModel.startDailyChallenge()
                                    subRoute = SubRoute.None
                                    activeTab = MainTab.TESTS
                                }
                            )
                            is SubRoute.LearningLibrary -> LearningLibraryScreen(
                                snapshot = workspace,
                                language = language,
                                isOnline = isOnline,
                                busyFlashcardsNoteId = noteFlashcardsBusyId,
                                initialFilter = libraryInitialFilter,
                                onOpenChapter = { ch ->
                                    viewModel.markChapterStudied(ch.id)
                                    subRoute = SubRoute.ChapterDetail(ch)
                                },
                                onDeleteSavedAiAnswer = viewModel::deleteSavedAiAnswer,
                                onDeleteSavedNote = viewModel::deleteSavedAiNote,
                                onDeleteSolvedDoubt = viewModel::deleteSolvedDoubt,
                                onGenerateFlashcardsFromNote = viewModel::generateFlashcardsForSavedNote,
                                onRemoveOfflineChapter = viewModel::toggleOfflineChapter,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.OfficialInfo -> OfficialInfoScreen(
                                language = language,
                                onSubmitFeedback = viewModel::submitFeedback,
                                onBack = { subRoute = SubRoute.None }
                            )
                            is SubRoute.ChapterDetail -> {
                                val prog = workspace.chapterProgress.firstOrNull { it.chapterId == route.chapter.id }
                                ChapterNoteDetailScreen(
                                    chapter = route.chapter,
                                    progress = prog,
                                    isOfflineSaved = route.chapter.id in workspace.offlineChapterIds,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleCompleted = { viewModel.toggleChapterCompleted(route.chapter, prog) },
                                    onToggleBookmark = { viewModel.toggleChapterBookmarked(route.chapter, prog) },
                                    onToggleOffline = { viewModel.toggleOfflineChapter(route.chapter.id) },
                                    onReportIssue = { reason ->
                                        viewModel.reportQuestionOrNote(route.chapter.id, route.chapter.title.en, reason)
                                    },
                                    onAskAi = { prompt -> openAiWithPrompt(prompt, route.chapter.track.id) },
                                    onBack = { subRoute = SubRoute.None },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            SubRoute.None -> AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                                },
                                label = "main_tab_transition"
                            ) { currentTab ->
                                when (currentTab) {
                                    MainTab.HOME -> HomeDashboardScreen(
                                        prefs = prefs,
                                        chapterProgress = workspace.chapterProgress,
                                        timetableSlots = workspace.timetableSlots,
                                        announcements = workspace.announcements,
                                        dailyChallengeCompleted = dailyChallengeDone,
                                        weeklyReport = weeklyReport,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onOpenTrack = { track ->
                                            studySubjectFilter = null
                                            studyTrack = track
                                            activeTab = MainTab.LEARN
                                        },
                                        onOpenGovtCategory = { cat ->
                                            studySubjectFilter = null
                                            studyTrack = MainTrack.GOVT
                                            govtCategory = cat
                                            activeTab = MainTab.LEARN
                                        },
                                        onOpenChapter = { ch ->
                                            viewModel.markChapterStudied(ch.id)
                                            subRoute = SubRoute.ChapterDetail(ch)
                                        },
                                        onOpenImportantQuestions = { subRoute = SubRoute.ImportantQuestions },
                                        onOpenAiTab = { tab ->
                                            aiInitialTab = tab
                                            activeTab = MainTab.AI
                                        },
                                        onStartDailyChallenge = {
                                            viewModel.startDailyChallenge()
                                            activeTab = MainTab.TESTS
                                        },
                                        onOpenQuiz = { activeTab = MainTab.TESTS },
                                        onOpenPapers = { subRoute = SubRoute.Papers },
                                        onOpenTimetable = { subRoute = SubRoute.Timetable },
                                        onOpenProfile = { activeTab = MainTab.PROFILE },
                                        onToggleSlotDone = viewModel::toggleTimetableDone,
                                        examCountdownLabel = countdown?.let { (g, d) -> "${g.title}: ${d}d left" },
                                        onOpenProgress = { subRoute = SubRoute.MyProgress },
                                        onOpenOfficialInfo = { subRoute = SubRoute.OfficialInfo },
                                        savedAiNotes = workspace.savedAiNotes,
                                        examGoals = workspace.examGoals,
                                        onOpenSubject = { subj ->
                                            studyTrack = MainTrack.SCHOOL
                                            studySubjectFilter = subj
                                            activeTab = MainTab.LEARN
                                        },
                                        onOpenPdfLearning = { subRoute = SubRoute.Papers },
                                        onOpenRevisionTools = { subRoute = SubRoute.ImportantQuestions },
                                        adaptiveTips = adaptiveTips,
                                        weakTopics = workspace.weakTopics,
                                        incorrectCount = workspace.incorrectQuestionIds.size,
                                        lastChatTitle = workspace.chatThreads
                                            .firstOrNull { it.messages.isNotEmpty() }
                                            ?.title,
                                        hasPreviousChat = workspace.chatThreads.any { it.messages.isNotEmpty() },
                                        onContinueLastChat = {
                                            val lastWithMsgs = workspace.chatThreads.firstOrNull { it.messages.isNotEmpty() }
                                            if (lastWithMsgs != null) viewModel.selectChatThread(lastWithMsgs.id)
                                            aiInitialTab = AiStudioTab.CHAT
                                            activeTab = MainTab.AI
                                        },
                                        onOpenAiStepByStep = {
                                            viewModel.setAiLearningMode(AiLearningMode.STEP_BY_STEP)
                                            aiInitialTab = AiStudioTab.CHAT
                                            activeTab = MainTab.AI
                                        },
                                        onOpenFormulas = { subRoute = SubRoute.ImportantQuestions },
                                        onOpenFlashcards = {
                                            aiInitialTab = AiStudioTab.NOTES
                                            activeTab = MainTab.AI
                                        },
                                        onPracticeWeakTopics = {
                                            viewModel.startWeakTopicPracticeQuiz()
                                            activeTab = MainTab.TESTS
                                        },
                                        dailyMission = dailyMission,
                                        recommendedNextChapter = dailyMission.recommendedChapter,
                                        libraryItemCount = libraryItemCount,
                                        onOpenLearningLibrary = {
                                            libraryInitialFilter = LibraryFilter.SAVED_AI
                                            subRoute = SubRoute.LearningLibrary
                                        },
                                        onOpenSmartPath = {
                                            studySubjectFilter = null
                                            studyTrack = MainTrack.SCHOOL
                                            openStudyHubRoadmap = true
                                            activeTab = MainTab.LEARN
                                        },
                                        isOnline = isOnline,
                                        dailyDigest = workspace.dailyDigest,
                                        dailyDigestState = dailyDigestState,
                                        onGenerateDailyDigest = viewModel::generateDailyDigest,
                                        onHomeworkAssist = { subj ->
                                            viewModel.startHomeworkAssist(subj)
                                            aiInitialTab = AiStudioTab.CHAT
                                            activeTab = MainTab.AI
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    MainTab.LEARN -> StudyHubScreen(
                                        selectedTrack = studyTrack,
                                        selectedGovtCategory = govtCategory,
                                        selectedBoard = prefs.selectedBoard,
                                        language = language,
                                        chapterProgress = workspace.chapterProgress,
                                        offlineChapterIds = workspace.offlineChapterIds,
                                        onSelectTrack = { studyTrack = it },
                                        onSelectGovtCategory = { govtCategory = it },
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onOpenChapter = { ch ->
                                            viewModel.markChapterStudied(ch.id)
                                            subRoute = SubRoute.ChapterDetail(ch)
                                        },
                                        onToggleChapterComplete = viewModel::toggleChapterCompleted,
                                        onToggleBookmark = viewModel::toggleChapterBookmarked,
                                        onToggleOffline = viewModel::toggleOfflineChapter,
                                        onOpenPapers = { subRoute = SubRoute.Papers },
                                        onStartTrackQuiz = { filter ->
                                            viewModel.startQuiz(filter, timedMode = filter != com.example.data.QuizFilter.MIXED)
                                            activeTab = MainTab.TESTS
                                        },
                                        initialSubjectFilter = studySubjectFilter,
                                        onClearSubjectFilter = { studySubjectFilter = null },
                                        weakTopics = workspace.weakTopics,
                                        initialRoadmapView = openStudyHubRoadmap,
                                        onHomeworkAssist = { subj ->
                                            viewModel.startHomeworkAssist(subj)
                                            aiInitialTab = AiStudioTab.CHAT
                                            activeTab = MainTab.AI
                                        },
                                        examReadinessProvider = viewModel::computeExamReadiness,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                MainTab.AI -> AiTeacherScreen(
                                    initialTab = aiInitialTab,
                                    language = language,
                                    isOnline = isOnline,
                                    aiUsageToday = viewModel.effectiveAiUsageToday(),
                                    aiDailyLimit = prefs.dailyAiLimit,
                                    trackContext = aiTrackContext,
                                    learningMode = aiLearningMode,
                                    threads = workspace.chatThreads,
                                    activeThreadId = activeThreadId,
                                    aiChatState = aiChatState,
                                    photoOcrState = photoOcrState,
                                    photoExtractedText = photoExtractedText,
                                    photoSolverState = photoSolverState,
                                    photoSolveMode = photoSolveMode,
                                    similarQuestionsState = similarQuestionsState,
                                    similarQuestions = similarQuestions,
                                    notesMakerState = notesMakerState,
                                    savedAiNotes = workspace.savedAiNotes,
                                    mindMapState = mindMapState,
                                    latestMindMap = latestMindMap,
                                    savedMindMaps = workspace.savedMindMaps,
                                    solvedDoubts = workspace.solvedDoubts,
                                    pendingDraft = pendingDraft,
                                    aiMemoryEnabled = prefs.aiMemoryEnabled,
                                    aiMemorySummary = prefs.aiMemorySummary,
                                    learningLevel = prefs.learningLevel,
                                    effectiveLearningLevel = viewModel.computeEffectiveLearningLevel(),
                                    noteFlashcardsBusyId = noteFlashcardsBusyId,
                                    onConsumeDraft = viewModel::consumePendingChatDraft,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectLearningMode = viewModel::setAiLearningMode,
                                    onSelectPhotoSolveMode = viewModel::setPhotoSolveMode,
                                    onToggleAiMemory = viewModel::setAiMemoryEnabled,
                                    onClearAiMemory = viewModel::clearAiMemory,
                                    onSelectLearningLevel = viewModel::setLearningLevel,
                                    onSaveAiAnswer = viewModel::saveAiAnswer,
                                    onGenerateFlashcardsFromNote = viewModel::generateFlashcardsForSavedNote,
                                    onNewThread = viewModel::createNewChatThread,
                                    onSelectThread = viewModel::selectChatThread,
                                    onClearThread = viewModel::clearCurrentChatThread,
                                    onSendChat = viewModel::sendAiMessage,
                                    onRetryChat = viewModel::retryLastAiMessage,
                                    onClearChatError = viewModel::clearAiChatError,
                                    onReportAiAnswer = { snippet -> viewModel.reportAiAnswer(snippet) },
                                    onExtractPhotoText = viewModel::extractPhotoQuestionText,
                                    onRetryPhotoOcr = viewModel::retryLastPhotoOcr,
                                    onUpdateExtractedText = viewModel::updateExtractedPhotoText,
                                    onSolvePhotoText = viewModel::solveVerifiedPhotoText,
                                    onRetryPhotoSolve = viewModel::retryLastPhotoSolve,
                                    onResetPhotoSolver = viewModel::resetPhotoSolver,
                                    onGenerateSimilarQuestions = viewModel::generateSimilarQuestionsFromDoubt,
                                    onSaveDoubt = viewModel::saveSolvedDoubt,
                                    onDeleteDoubt = viewModel::deleteSolvedDoubt,
                                    onGenerateNote = viewModel::generateAiNote,
                                    onRetryNote = viewModel::retryLastNoteGeneration,
                                    onGenerateMindMap = viewModel::generateMindMap,
                                    onSelectMindMap = viewModel::selectMindMap,
                                    onDeleteMindMap = viewModel::deleteMindMap,
                                    onUpdateSavedNote = viewModel::updateSavedAiNote,
                                    onToggleNoteBookmark = viewModel::toggleSavedAiNoteBookmark,
                                    onDeleteSavedNote = viewModel::deleteSavedAiNote,
                                    modifier = Modifier.fillMaxSize()
                                )
                                MainTab.TESTS -> QuizScreen(
                                    language = language,
                                    isOnline = isOnline,
                                    session = quizSession,
                                    recentAttempts = workspace.quizAttempts,
                                    weakTopics = workspace.weakTopics,
                                    incorrectCount = workspace.incorrectQuestionIds.size,
                                    savedQuestionSourceIds = savedQuestionSourceIds,
                                    customTestSeries = workspace.customTestSeries,
                                    dailyChallengeCompleted = dailyChallengeDone,
                                    aiQuizLoading = aiQuizLoading,
                                    examGoals = workspace.examGoals,
                                    aiStudySuggestion = aiStudySuggestion,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectFilter = { filter, timed -> viewModel.startQuiz(filter, timedMode = timed) },
                                    onUpdateShuffle = viewModel::updateQuizShuffle,
                                    onStartDailyChallenge = { viewModel.startDailyChallenge() },
                                    onStartCustomSeries = viewModel::startCustomTestSeries,
                                    onRetryIncorrect = viewModel::startRetryIncorrectQuiz,
                                    onToggleSaveQuestion = viewModel::toggleSaveRevisionQuestion,
                                    onGenerateAiQuiz = viewModel::generateAiPersonalizedQuiz,
                                    onTickTimer = viewModel::tickQuizTimer,
                                    onSelectOption = viewModel::selectQuizOption,
                                    onNextQuestion = viewModel::nextQuizQuestion,
                                    onRestart = viewModel::retakeCurrentQuiz,
                                    onOpenTimetable = { subRoute = SubRoute.Timetable },
                                    onSaveExamGoal = viewModel::addOrUpdateExamGoal,
                                    onDeleteExamGoal = viewModel::deleteExamGoal,
                                    onGenerateAiStudySuggestion = viewModel::generateAiStudySuggestion,
                                    selectedBoard = prefs.selectedBoard,
                                    selectedClass = prefs.selectedClass,
                                    modelPaperState = modelPaperState,
                                    latestModelPaper = latestModelPaper,
                                    savedModelPapers = workspace.savedModelPapers,
                                    descriptiveEvalState = descriptiveEvalState,
                                    latestDescriptiveEval = latestDescriptiveEval,
                                    onGenerateModelPaper = viewModel::generateModelPaper,
                                    onSelectModelPaper = viewModel::selectModelPaper,
                                    onDeleteModelPaper = viewModel::deleteModelPaper,
                                    onEvaluateDescriptive = viewModel::evaluateDescriptiveAnswer,
                                    onPreviousQuestion = viewModel::previousQuizQuestion,
                                    onJumpToQuestion = viewModel::jumpToQuizQuestion,
                                    onSubmitQuiz = viewModel::submitQuizNow,
                                    onShareRecorded = viewModel::recordSharedResult,
                                    modifier = Modifier.fillMaxSize()
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    prefs = prefs,
                                    signedInEmail = signedInEmail,
                                    syncStatus = syncStatus,
                                    chapterProgress = workspace.chapterProgress,
                                    offlineCount = workspace.offlineChapterIds.size,
                                    savedAiNotesCount = workspace.savedAiNotes.size,
                                    savedRevisionQuestionsCount = workspace.savedRevisionQuestions.size,
                                    quizAttempts = workspace.quizAttempts,
                                    weakTopics = workspace.weakTopics,
                                    weeklyReport = weeklyReport,
                                    badges = badges,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onUpdateProfile = viewModel::updateAcademicProfile,
                                    onUpdateReminder = viewModel::updateReminderPreferences,
                                    onToggleLeaderboardOptIn = viewModel::toggleLeaderboardOptIn,
                                    onManualSync = viewModel::triggerManualCloudSync,
                                    onGoogleSignedIn = onAuthChanged,
                                    onSignOut = {
                                        signOutFromGoogle(credentialManager, scope, onAuthChanged)
                                    },
                                    onDeleteAllData = {
                                        viewModel.deleteAllPersonalData {
                                            if (signedInUserId != null) {
                                                signOutFromGoogle(credentialManager, scope, onAuthChanged)
                                            }
                                        }
                                    },
                                    onOpenAdminPanel = { subRoute = SubRoute.AdminPanel },
                                    onOpenMonetizationPreview = { subRoute = SubRoute.MonetizationPreview },
                                    onOpenProgress = { subRoute = SubRoute.MyProgress },
                                    onOpenOfficialInfo = { subRoute = SubRoute.OfficialInfo },
                                    onSelectLanguage = viewModel::setLanguage,
                                    libraryItemCount = libraryItemCount,
                                    onOpenLearningLibrary = {
                                        libraryInitialFilter = LibraryFilter.SAVED_AI
                                        subRoute = SubRoute.LearningLibrary
                                    },
                                    onToggleAiMemory = viewModel::setAiMemoryEnabled,
                                    onClearAiMemory = viewModel::clearAiMemory,
                                    referralCode = prefs.referralCode,
                                    onEnsureReferralCode = viewModel::ensureReferralCode,
                                    onShareRecorded = viewModel::recordSharedResult,
                                    modifier = Modifier.fillMaxSize()
                                )
                                }
                            }
                        }
                    }
                }
            }

            if (useRail) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        if (subRoute is SubRoute.None || subRoute is SubRoute.MyProgress) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                RailDestination.entries.forEach { dest ->
                                    val selected = when (dest) {
                                        RailDestination.HOME -> subRoute is SubRoute.None && activeTab == MainTab.HOME
                                        RailDestination.AI -> subRoute is SubRoute.None && activeTab == MainTab.AI && aiInitialTab != AiStudioTab.PHOTO
                                        RailDestination.DOUBT_SOLVER -> subRoute is SubRoute.None && activeTab == MainTab.AI && aiInitialTab == AiStudioTab.PHOTO
                                        RailDestination.STUDY_TOOLS -> subRoute is SubRoute.None && activeTab == MainTab.LEARN
                                        RailDestination.TESTS -> subRoute is SubRoute.None && activeTab == MainTab.TESTS
                                        RailDestination.PROGRESS -> subRoute is SubRoute.MyProgress
                                        RailDestination.PROFILE -> subRoute is SubRoute.None && activeTab == MainTab.PROFILE
                                    }
                                    val label = railLabel(dest, language)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            when (dest) {
                                                RailDestination.HOME -> { subRoute = SubRoute.None; activeTab = MainTab.HOME }
                                                RailDestination.AI -> { subRoute = SubRoute.None; aiInitialTab = AiStudioTab.CHAT; activeTab = MainTab.AI }
                                                RailDestination.DOUBT_SOLVER -> { subRoute = SubRoute.None; aiInitialTab = AiStudioTab.PHOTO; activeTab = MainTab.AI }
                                                RailDestination.STUDY_TOOLS -> { subRoute = SubRoute.None; activeTab = MainTab.LEARN }
                                                RailDestination.TESTS -> { subRoute = SubRoute.None; activeTab = MainTab.TESTS }
                                                RailDestination.PROGRESS -> { subRoute = SubRoute.MyProgress }
                                                RailDestination.PROFILE -> { subRoute = SubRoute.None; activeTab = MainTab.PROFILE }
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            contentSlot(Modifier.fillMaxSize())
                        }
                    }
                }
            } else {
                val dockItems = remember(language) {
                    MainTab.entries.map { tab ->
                        FloatingDockItem(
                            id = tab.name,
                            label = tabLabel(tab, language),
                            selectedIcon = tab.selectedIcon,
                            unselectedIcon = tab.unselectedIcon,
                            testTag = tab.tag,
                            isCenterHighlight = tab == MainTab.AI
                        )
                    }
                }
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.padding(bottom = if (subRoute is SubRoute.None) 88.dp else 0.dp)
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        contentSlot(Modifier.fillMaxSize())
                        if (subRoute is SubRoute.None) {
                            DockedBottomNavBar(
                                items = dockItems,
                                selectedId = activeTab.name,
                                onSelect = { id ->
                                    val picked = MainTab.valueOf(id)
                                    if (picked == MainTab.AI) aiInitialTab = AiStudioTab.CHAT
                                    activeTab = picked
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabLabel(tab: MainTab, lang: AppLanguage): String = when (tab) {
    MainTab.HOME -> LocalizedStrings.navHome(lang)
    MainTab.LEARN -> LocalizedStrings.navLearn(lang)
    MainTab.AI -> LocalizedStrings.navAi(lang)
    MainTab.TESTS -> LocalizedStrings.navTests(lang)
    MainTab.PROFILE -> LocalizedStrings.navProfile(lang)
}

private fun railLabel(dest: RailDestination, lang: AppLanguage): String = when (dest) {
    RailDestination.HOME -> LocalizedStrings.navHome(lang)
    RailDestination.AI -> LocalizedStrings.navAi(lang)
    RailDestination.DOUBT_SOLVER -> LocalizedStrings.navDoubtSolver(lang)
    RailDestination.STUDY_TOOLS -> LocalizedStrings.navLearn(lang)
    RailDestination.TESTS -> LocalizedStrings.navTests(lang)
    RailDestination.PROGRESS -> LocalizedStrings.navProgress(lang)
    RailDestination.PROFILE -> LocalizedStrings.navProfile(lang)
}
