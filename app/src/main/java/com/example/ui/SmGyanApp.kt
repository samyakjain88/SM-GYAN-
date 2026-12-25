package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.InsertChartOutlined
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertChart
import androidx.compose.material.icons.rounded.MenuBook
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
import com.example.core.signOutFromGoogle
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.MainTrack
import com.example.data.SmGyanRepository
import com.example.ui.screens.AiSolverScreen
import com.example.ui.screens.AiStudioTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChapterNoteDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PapersScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.SmGyanTheme
import com.example.ui.theme.SoftBlueTint
import com.example.viewmodel.SmGyanViewModel
import com.example.viewmodel.StreamState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    STUDY(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_study"),
    AI(Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
    QUIZ(Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_quiz"),
    PROGRESS(Icons.Rounded.InsertChart, Icons.Outlined.InsertChartOutlined, "nav_progress")
}

private sealed interface SubRoute {
    data object None : SubRoute
    data object Papers : SubRoute
    data object Timetable : SubRoute
    data class ChapterDetail(val chapter: ChapterNote) : SubRoute
}

@Composable
fun SmGyanRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var preAuthLanguage by remember { mutableStateOf(AppLanguage.EN) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (showSplash) {
        SmGyanTheme(useDevanagari = false) {
            SplashScreen(onFinished = { showSplash = false })
        }
    } else if (currentUser == null) {
        SmGyanTheme(useDevanagari = preAuthLanguage == AppLanguage.HI) {
            AuthScreen(
                language = preAuthLanguage,
                onToggleLanguage = {
                    preAuthLanguage = if (preAuthLanguage == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
                },
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
    } else {
        val user = currentUser!!
        val uid = user.uid
        val displayName = user.displayName.orEmpty().ifBlank {
            user.email?.substringBefore("@").orEmpty().ifBlank { "Student" }
        }
        val email = user.email.orEmpty()

        // Scope authenticated ViewModel & Firestore listeners strictly to current UID
        key(uid) {
            AuthenticatedSmGyanApp(
                uid = uid,
                displayName = displayName,
                email = email,
                onSignedOut = {
                    currentUser = Firebase.auth.currentUser
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSmGyanApp(
    uid: String,
    displayName: String,
    email: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: SmGyanViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                SmGyanViewModel(
                    userId = uid,
                    displayName = displayName,
                    repository = SmGyanRepository(context.applicationContext)
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val chapterProgressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val timetableState by viewModel.timetableState.collectAsStateWithLifecycle()
    val solvedDoubtsState by viewModel.solvedDoubtsState.collectAsStateWithLifecycle()
    val aiMessagesState by viewModel.aiMessagesState.collectAsStateWithLifecycle()
    val aiTrackContext by viewModel.aiTrackContext.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val photoSolverState by viewModel.photoSolverState.collectAsStateWithLifecycle()
    val pendingDraft by viewModel.pendingChatDraft.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val profile = (profileState as? StreamState.Success)?.data
    val streakCount = (profile?.streakCount ?: 0L).toInt()
    val chapterProgress = (chapterProgressState as? StreamState.Success)?.data.orEmpty()
    val quizAttempts = (quizAttemptsState as? StreamState.Success)?.data.orEmpty()
    val timetableSlots = (timetableState as? StreamState.Success)?.data.orEmpty()
    val solvedDoubts = (solvedDoubtsState as? StreamState.Success)?.data.orEmpty()
    val aiMessages = (aiMessagesState as? StreamState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var studyTrack by remember { mutableStateOf(MainTrack.SCHOOL) }
    var govtCategory by remember { mutableStateOf(GovtExamCategory.SSC) }
    var aiInitialTab by remember { mutableStateOf(AiStudioTab.CHAT) }

    fun openAiChatWithPrompt(prompt: String, contextTag: String = "SCHOOL") {
        viewModel.setAiTrackContext(contextTag)
        viewModel.setPendingChatDraft(prompt)
        aiInitialTab = AiStudioTab.CHAT
        subRoute = SubRoute.None
        activeTab = MainTab.AI
    }

    SmGyanTheme(useDevanagari = language == AppLanguage.HI) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val contentSlot: @Composable (Modifier) -> Unit = { mod ->
                when (val route = subRoute) {
                    is SubRoute.Papers -> PapersScreen(
                        language = language,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onAskAi = { prompt -> openAiChatWithPrompt(prompt, "MP_BOARD") },
                        onBack = { subRoute = SubRoute.None },
                        modifier = mod
                    )
                    is SubRoute.Timetable -> TimetableScreen(
                        language = language,
                        slots = timetableSlots,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onAddSlot = viewModel::addTimetableSlot,
                        onUpdateSlot = viewModel::updateTimetableSlot,
                        onToggleDone = viewModel::toggleTimetableDone,
                        onDeleteSlot = viewModel::deleteTimetableSlot,
                        onBack = { subRoute = SubRoute.None },
                        modifier = mod
                    )
                    is SubRoute.ChapterDetail -> {
                        val currentProgress = chapterProgress.firstOrNull { it.chapterId == route.chapter.id }
                        ChapterNoteDetailScreen(
                            chapter = route.chapter,
                            progress = currentProgress,
                            language = language,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleCompleted = { viewModel.toggleChapterCompleted(route.chapter, currentProgress) },
                            onToggleBookmark = { viewModel.toggleChapterBookmarked(route.chapter, currentProgress) },
                            onAskAi = { prompt -> openAiChatWithPrompt(prompt, route.chapter.track.id) },
                            onBack = { subRoute = SubRoute.None },
                            modifier = mod
                        )
                    }
                    SubRoute.None -> when (activeTab) {
                        MainTab.HOME -> HomeDashboardScreen(
                            displayName = displayName,
                            language = language,
                            streakCount = streakCount,
                            chapterProgress = chapterProgress,
                            timetableSlots = timetableSlots,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenTrack = { track ->
                                studyTrack = track
                                activeTab = MainTab.STUDY
                            },
                            onOpenGovtCategory = { cat ->
                                studyTrack = MainTrack.GOVT
                                govtCategory = cat
                                activeTab = MainTab.STUDY
                            },
                            onOpenAiTeacher = {
                                aiInitialTab = AiStudioTab.CHAT
                                activeTab = MainTab.AI
                            },
                            onOpenPhotoSolver = {
                                aiInitialTab = AiStudioTab.PHOTO
                                activeTab = MainTab.AI
                            },
                            onOpenQuiz = { activeTab = MainTab.QUIZ },
                            onOpenPapers = { subRoute = SubRoute.Papers },
                            onOpenTimetable = { subRoute = SubRoute.Timetable },
                            onToggleSlotDone = viewModel::toggleTimetableDone,
                            modifier = mod
                        )
                        MainTab.STUDY -> StudyHubScreen(
                            selectedTrack = studyTrack,
                            selectedGovtCategory = govtCategory,
                            language = language,
                            chapterProgress = chapterProgress,
                            onSelectTrack = { studyTrack = it },
                            onSelectGovtCategory = { govtCategory = it },
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenChapter = { chapter -> subRoute = SubRoute.ChapterDetail(chapter) },
                            onToggleBookmark = viewModel::toggleChapterBookmarked,
                            onOpenPapers = { subRoute = SubRoute.Papers },
                            onStartTrackQuiz = { filter ->
                                viewModel.startQuiz(filter)
                                activeTab = MainTab.QUIZ
                            },
                            modifier = mod
                        )
                        MainTab.AI -> AiSolverScreen(
                            initialTab = aiInitialTab,
                            language = language,
                            trackContext = aiTrackContext,
                            messages = aiMessages,
                            aiChatState = aiChatState,
                            photoSolverState = photoSolverState,
                            solvedDoubts = solvedDoubts,
                            pendingDraft = pendingDraft,
                            onConsumeDraft = viewModel::consumePendingChatDraft,
                            onSelectTrackContext = viewModel::setAiTrackContext,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSendChat = viewModel::sendAiMessage,
                            onClearChatError = viewModel::clearAiChatError,
                            onClearChatHistory = viewModel::clearAiChatHistory,
                            onSolvePhoto = viewModel::solveQuestionPhoto,
                            onResetPhotoSolver = viewModel::resetPhotoSolver,
                            onSavePhotoDoubt = viewModel::saveSolvedPhotoDoubt,
                            onDeleteDoubt = viewModel::deleteSolvedDoubt,
                            onSwitchToChatWithPrompt = { prompt ->
                                viewModel.setPendingChatDraft(prompt)
                            },
                            modifier = mod
                        )
                        MainTab.QUIZ -> QuizScreen(
                            language = language,
                            session = quizSession,
                            recentAttempts = quizAttempts,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSelectFilter = viewModel::startQuiz,
                            onSelectOption = viewModel::selectQuizOption,
                            onNextQuestion = viewModel::nextQuizQuestion,
                            onRestart = { viewModel.startQuiz(quizSession.filter) },
                            modifier = mod
                        )
                        MainTab.PROGRESS -> ProgressScreen(
                            displayName = displayName,
                            email = email,
                            language = language,
                            streakCount = streakCount,
                            chapterProgress = chapterProgress,
                            quizAttempts = quizAttempts,
                            timetableSlots = timetableSlots,
                            solvedDoubts = solvedDoubts,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenTimetable = { subRoute = SubRoute.Timetable },
                            onSignOut = {
                                signOutFromGoogle(credentialManager, scope, onSignedOut)
                            },
                            modifier = mod
                        )
                    }
                }
            }

            if (useRail) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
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
                                            selectedIconColor = BrandBlue,
                                            selectedTextColor = BrandBlue,
                                            indicatorColor = SoftBlueTint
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
                                            selectedIconColor = BrandBlue,
                                            selectedTextColor = BrandBlue,
                                            indicatorColor = SoftBlueTint
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    contentSlot(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

private fun tabLabel(tab: MainTab, lang: AppLanguage): String = when (tab) {
    MainTab.HOME -> LocalizedStrings.navHome(lang)
    MainTab.STUDY -> LocalizedStrings.navStudy(lang)
    MainTab.AI -> LocalizedStrings.navAi(lang)
    MainTab.QUIZ -> LocalizedStrings.navQuiz(lang)
    MainTab.PROGRESS -> LocalizedStrings.navProgress(lang)
}
