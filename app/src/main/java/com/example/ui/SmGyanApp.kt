package com.example.ui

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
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
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiStudioTab
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.ChapterNoteDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MonetizationPreviewScreen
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

private sealed interface SubRoute {
    data object None : SubRoute
    data object Papers : SubRoute
    data object Timetable : SubRoute
    data object AdminPanel : SubRoute
    data object MonetizationPreview : SubRoute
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
    val notesMakerState by viewModel.notesMakerState.collectAsStateWithLifecycle()
    val aiQuizLoading by viewModel.aiQuizLoading.collectAsStateWithLifecycle()
    val aiStudySuggestion by viewModel.aiStudySuggestion.collectAsStateWithLifecycle()
    val pendingDraft by viewModel.pendingChatDraft.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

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
        var govtCategory by remember { mutableStateOf(prefs.targetGovtExam) }
        var aiInitialTab by remember { mutableStateOf(AiStudioTab.CHAT) }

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

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val contentSlot: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod) {
                    OfflineStatusBanner(isOnline = isOnline, language = language)
                    Box(modifier = Modifier.weight(1f)) {
                        when (val route = subRoute) {
                            is SubRoute.Papers -> PapersScreen(
                                language = language,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAskAi = { prompt -> openAiWithPrompt(prompt, "MP_BOARD") },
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
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.AdminPanel -> AdminPanelScreen(
                                signedInEmail = signedInEmail,
                                language = language,
                                announcements = workspace.announcements,
                                customLessons = workspace.customLessons,
                                reports = workspace.reports,
                                aiUsageToday = prefs.aiRequestsToday,
                                completedChaptersCount = workspace.chapterProgress.count { it.completed },
                                quizAttemptsCount = workspace.quizAttempts.size,
                                onAddAnnouncement = viewModel::addAnnouncement,
                                onDeleteAnnouncement = viewModel::deleteAnnouncement,
                                onAddLesson = viewModel::addCustomAdminLesson,
                                onDeleteLesson = viewModel::deleteCustomAdminLesson,
                                onToggleReportResolved = viewModel::toggleReportResolved,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
                            )
                            is SubRoute.MonetizationPreview -> MonetizationPreviewScreen(
                                language = language,
                                onBack = { subRoute = SubRoute.None },
                                modifier = Modifier.fillMaxSize()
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
                            SubRoute.None -> when (activeTab) {
                                MainTab.HOME -> HomeDashboardScreen(
                                    prefs = prefs,
                                    chapterProgress = workspace.chapterProgress,
                                    timetableSlots = workspace.timetableSlots,
                                    announcements = workspace.announcements,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onOpenTrack = { track ->
                                        studyTrack = track
                                        activeTab = MainTab.LEARN
                                    },
                                    onOpenGovtCategory = { cat ->
                                        studyTrack = MainTrack.GOVT
                                        govtCategory = cat
                                        activeTab = MainTab.LEARN
                                    },
                                    onOpenChapter = { ch -> subRoute = SubRoute.ChapterDetail(ch) },
                                    onOpenAiTab = { tab ->
                                        aiInitialTab = tab
                                        activeTab = MainTab.AI
                                    },
                                    onOpenQuiz = { activeTab = MainTab.TESTS },
                                    onOpenPapers = { subRoute = SubRoute.Papers },
                                    onOpenTimetable = { subRoute = SubRoute.Timetable },
                                    onToggleSlotDone = viewModel::toggleTimetableDone,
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
                                    onOpenChapter = { ch -> subRoute = SubRoute.ChapterDetail(ch) },
                                    onToggleChapterComplete = viewModel::toggleChapterCompleted,
                                    onToggleBookmark = viewModel::toggleChapterBookmarked,
                                    onToggleOffline = viewModel::toggleOfflineChapter,
                                    onOpenPapers = { subRoute = SubRoute.Papers },
                                    onStartTrackQuiz = { filter ->
                                        viewModel.startQuiz(filter, timedMode = false)
                                        activeTab = MainTab.TESTS
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                                MainTab.AI -> AiTeacherScreen(
                                    initialTab = aiInitialTab,
                                    language = language,
                                    isOnline = isOnline,
                                    aiUsageToday = prefs.aiRequestsToday,
                                    aiDailyLimit = prefs.dailyAiLimit,
                                    trackContext = aiTrackContext,
                                    learningMode = aiLearningMode,
                                    threads = workspace.chatThreads,
                                    activeThreadId = activeThreadId,
                                    aiChatState = aiChatState,
                                    photoOcrState = photoOcrState,
                                    photoExtractedText = photoExtractedText,
                                    photoSolverState = photoSolverState,
                                    notesMakerState = notesMakerState,
                                    savedAiNotes = workspace.savedAiNotes,
                                    solvedDoubts = workspace.solvedDoubts,
                                    pendingDraft = pendingDraft,
                                    onConsumeDraft = viewModel::consumePendingChatDraft,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectLearningMode = viewModel::setAiLearningMode,
                                    onNewThread = viewModel::createNewChatThread,
                                    onSelectThread = viewModel::selectChatThread,
                                    onClearThread = viewModel::clearCurrentChatThread,
                                    onSendChat = viewModel::sendAiMessage,
                                    onClearChatError = viewModel::clearAiChatError,
                                    onExtractPhotoText = viewModel::extractPhotoQuestionText,
                                    onUpdateExtractedText = viewModel::updateExtractedPhotoText,
                                    onSolvePhotoText = viewModel::solveVerifiedPhotoText,
                                    onResetPhotoSolver = viewModel::resetPhotoSolver,
                                    onSaveDoubt = viewModel::saveSolvedDoubt,
                                    onDeleteDoubt = viewModel::deleteSolvedDoubt,
                                    onGenerateNote = viewModel::generateAiNote,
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
                                    aiQuizLoading = aiQuizLoading,
                                    examGoals = workspace.examGoals,
                                    aiStudySuggestion = aiStudySuggestion,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectFilter = viewModel::startQuiz,
                                    onRetryIncorrect = viewModel::startRetryIncorrectQuiz,
                                    onGenerateAiQuiz = viewModel::generateAiPersonalizedQuiz,
                                    onTickTimer = viewModel::tickQuizTimer,
                                    onSelectOption = viewModel::selectQuizOption,
                                    onNextQuestion = viewModel::nextQuizQuestion,
                                    onRestart = { viewModel.startQuiz(quizSession.filter, quizSession.timedMode) },
                                    onOpenTimetable = { subRoute = SubRoute.Timetable },
                                    onSaveExamGoal = viewModel::addOrUpdateExamGoal,
                                    onDeleteExamGoal = viewModel::deleteExamGoal,
                                    onGenerateAiStudySuggestion = viewModel::generateAiStudySuggestion,
                                    modifier = Modifier.fillMaxSize()
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    prefs = prefs,
                                    signedInEmail = signedInEmail,
                                    syncStatus = syncStatus,
                                    chapterProgress = workspace.chapterProgress,
                                    offlineCount = workspace.offlineChapterIds.size,
                                    savedAiNotesCount = workspace.savedAiNotes.size,
                                    quizAttempts = workspace.quizAttempts,
                                    weakTopics = workspace.weakTopics,
                                    badges = badges,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onUpdateProfile = viewModel::updateAcademicProfile,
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
                                    modifier = Modifier.fillMaxSize()
                                )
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
                        if (subRoute is SubRoute.None) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab == MainTab.AI) aiInitialTab = AiStudioTab.CHAT
                                            activeTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel(tab, language)
                                            )
                                        },
                                        label = { Text(tabLabel(tab, language)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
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
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (subRoute is SubRoute.None) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab == MainTab.AI) aiInitialTab = AiStudioTab.CHAT
                                            activeTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel(tab, language)
                                            )
                                        },
                                        label = { Text(tabLabel(tab, language)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    contentSlot(Modifier.fillMaxSize().padding(innerPadding))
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
