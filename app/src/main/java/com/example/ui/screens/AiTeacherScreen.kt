package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.PdfExporter
import com.example.core.VoiceTeacherController
import com.example.data.AiLearningMode
import com.example.data.AiNoteType
import com.example.data.AppLanguage
import com.example.data.ChatRole
import com.example.data.ChatThread
import androidx.compose.material.icons.rounded.Flag
import com.example.data.DoubtSource
import com.example.data.LearningLevel
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.MindMapData
import com.example.data.PhotoSolveMode
import com.example.data.QuizQuestion
import com.example.data.SavedAiNote
import com.example.data.SolvedDoubt
import com.example.data.LocalizedStrings.tri
import androidx.compose.material.icons.rounded.Psychology
import com.example.R
import com.example.ui.components.AiTeacherAvatar
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.FormattedAiText
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.components.SoftSectionCard
import com.example.ui.components.StudentInitialAvatar
import com.example.ui.components.WhiteboardParser
import com.example.ui.components.WhiteboardStepCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalIndigo
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.viewmodel.AiTaskState
import java.io.File

enum class AiStudioTab { CHAT, PHOTO, NOTES, HISTORY }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTeacherScreen(
    initialTab: AiStudioTab,
    language: AppLanguage,
    isOnline: Boolean,
    aiUsageToday: Int,
    aiDailyLimit: Int,
    trackContext: String,
    learningMode: AiLearningMode,
    threads: List<ChatThread>,
    activeThreadId: String,
    aiChatState: AiTaskState,
    photoOcrState: AiTaskState,
    photoExtractedText: String,
    photoSolverState: AiTaskState,
    photoSolveMode: PhotoSolveMode = PhotoSolveMode.GENERAL,
    similarQuestionsState: AiTaskState = AiTaskState.Idle,
    similarQuestions: List<QuizQuestion> = emptyList(),
    notesMakerState: AiTaskState,
    savedAiNotes: List<SavedAiNote>,
    mindMapState: AiTaskState = AiTaskState.Idle,
    latestMindMap: MindMapData? = null,
    savedMindMaps: List<MindMapData> = emptyList(),
    solvedDoubts: List<SolvedDoubt>,
    pendingDraft: String,
    aiMemoryEnabled: Boolean = false,
    aiMemorySummary: String = "",
    learningLevel: LearningLevel = LearningLevel.AUTO,
    effectiveLearningLevel: LearningLevel = LearningLevel.STANDARD,
    noteFlashcardsBusyId: String? = null,
    onConsumeDraft: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectLearningMode: (AiLearningMode) -> Unit,
    onSelectPhotoSolveMode: (PhotoSolveMode) -> Unit = {},
    onToggleAiMemory: (Boolean) -> Unit = {},
    onClearAiMemory: () -> Unit = {},
    onSelectLearningLevel: (LearningLevel) -> Unit = {},
    onSaveAiAnswer: (String, String, String) -> Unit = { _, _, _ -> },
    onGenerateFlashcardsFromNote: (String) -> Unit = {},
    onNewThread: () -> Unit,
    onSelectThread: (String) -> Unit,
    onClearThread: () -> Unit,
    onSendChat: (String) -> Unit,
    onRetryChat: () -> Unit,
    onClearChatError: () -> Unit,
    onReportAiAnswer: (String) -> Unit = {},
    onExtractPhotoText: (Bitmap) -> Unit,
    onRetryPhotoOcr: () -> Unit,
    onUpdateExtractedText: (String) -> Unit,
    onSolvePhotoText: (MainTrack) -> Unit,
    onRetryPhotoSolve: () -> Unit,
    onResetPhotoSolver: () -> Unit,
    onGenerateSimilarQuestions: (String) -> Unit = {},
    onSaveDoubt: (DoubtSource, MainTrack, String, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    onGenerateNote: (String, String, AiNoteType) -> Unit,
    onRetryNote: () -> Unit,
    onGenerateMindMap: (String, String) -> Unit = { _, _ -> },
    onSelectMindMap: (MindMapData) -> Unit = {},
    onDeleteMindMap: (String) -> Unit = {},
    onUpdateSavedNote: (String, String, String) -> Unit,
    onToggleNoteBookmark: (String) -> Unit,
    onDeleteSavedNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showExtraModes by remember { mutableStateOf(false) }
    var showMemoryControls by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoTrack by remember { mutableStateOf(MainTrack.SCHOOL) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val voiceController = remember { VoiceTeacherController(context) }
    val isListening by voiceController.isListening.collectAsStateWithLifecycle()
    val isSpeaking by voiceController.isSpeaking.collectAsStateWithLifecycle()
    val isPaused by voiceController.isPaused.collectAsStateWithLifecycle()
    val voiceError by voiceController.voiceError.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { voiceController.release() }
    }

    LaunchedEffect(pendingDraft) {
        if (pendingDraft.isNotBlank()) {
            draftText = pendingDraft
            selectedTab = AiStudioTab.CHAT
            onConsumeDraft()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceController.startListening(language) { spoken ->
                draftText = spoken
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            if (bmp != null) {
                selectedBitmap = bmp
                onExtractPhotoText(bmp)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bmp = decodeBitmapFromUri(context, uri)
            if (bmp != null) {
                selectedBitmap = bmp
                onExtractPhotoText(bmp)
            }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val camDir = File(context.cacheDir, "camera").apply { mkdirs() }
            val photoFile = File(camDir, "q_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val activeThread = threads.firstOrNull { it.id == activeThreadId } ?: threads.firstOrNull()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AiTeacherAvatar(
                        resId = R.drawable.img_ai_teacher_avatar_1798345392436,
                        size = 42.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "AI Teacher Studio", "AI गुरु स्टूडियो"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ContentBadgePill(
                                tr(language, "$aiUsageToday today • Live AI", "$aiUsageToday आज • लाइव AI"),
                                isAi = true
                            )
                            Text(
                                text = trackContext.take(24),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }

            TabRow(selectedTabIndex = selectedTab.ordinal) {
                Tab(
                    selected = selectedTab == AiStudioTab.CHAT,
                    onClick = { selectedTab = AiStudioTab.CHAT },
                    text = { Text(tr(language, "Chat", "चैट")) },
                    modifier = Modifier.testTag("ai_tab_chat")
                )
                Tab(
                    selected = selectedTab == AiStudioTab.PHOTO,
                    onClick = { selectedTab = AiStudioTab.PHOTO },
                    text = { Text(tr(language, "Photo", "फ़ोटो")) },
                    modifier = Modifier.testTag("ai_tab_photo")
                )
                Tab(
                    selected = selectedTab == AiStudioTab.NOTES,
                    onClick = { selectedTab = AiStudioTab.NOTES },
                    text = { Text(tr(language, "Notes", "नोट्स")) },
                    modifier = Modifier.testTag("ai_tab_notes")
                )
                Tab(
                    selected = selectedTab == AiStudioTab.HISTORY,
                    onClick = { selectedTab = AiStudioTab.HISTORY },
                    text = { Text(tr(language, "Saved", "इतिहास")) },
                    modifier = Modifier.testTag("ai_tab_history")
                )
            }

            when (selectedTab) {
                AiStudioTab.CHAT -> {
                    Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        // Thread switcher + New Chat (wrapped, zero horizontal scroll)
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = onNewThread,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("new_chat_thread_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(tr(language, "New", "नई चैट"))
                            }
                            threads.take(6).forEach { thread ->
                                FilterChip(
                                    selected = thread.id == activeThread?.id,
                                    onClick = { onSelectThread(thread.id) },
                                    label = { Text(thread.title.take(18)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            if ((activeThread?.messages?.isNotEmpty()) == true) {
                                TextButton(onClick = onClearThread, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(tr(language, "Clear", "साफ करें"))
                                }
                            }
                        }

                        // Opt-In AI Memory & Adaptive Level bar
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (aiMemoryEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Psychology,
                                            contentDescription = null,
                                            tint = if (aiMemoryEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = if (aiMemoryEnabled) {
                                                    tr(language, "Memory ON • ${LocalizedStrings.learningLevelLabel(effectiveLearningLevel, language)} level", "मेमोरी चालू • ${LocalizedStrings.learningLevelLabel(effectiveLearningLevel, language)}")
                                                } else {
                                                    tr(language, "Session Memory OFF (Opt-in)", "सत्र मेमोरी बंद (ऐच्छिक)")
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = tr(language, "Tap Tune for level & clear controls", "स्तर व मेमोरी हेतु Tune दबाएँ"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { showMemoryControls = !showMemoryControls },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("ai_memory_tune_btn")
                                    ) {
                                        Text(if (showMemoryControls) tr(language, "Hide", "बंद करें") else tr(language, "Tune", "सेटिंग"))
                                    }
                                    Switch(
                                        checked = aiMemoryEnabled,
                                        onCheckedChange = onToggleAiMemory,
                                        modifier = Modifier.testTag("ai_memory_switch")
                                    )
                                }
                                if (showMemoryControls) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = tr(language, "Teaching Level", "शिक्षण स्तर"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        LearningLevel.entries.forEach { lvl ->
                                            FilterChip(
                                                selected = learningLevel == lvl,
                                                onClick = { onSelectLearningLevel(lvl) },
                                                label = { Text(LocalizedStrings.learningLevelLabel(lvl, language)) },
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("ai_level_${lvl.id}")
                                            )
                                        }
                                    }
                                    if (aiMemorySummary.isNotBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = tr(language, "Saved context: ", "सहेजा संदर्भ: ") + aiMemorySummary.take(120),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        TextButton(
                                            onClick = onClearAiMemory,
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("ai_clear_memory_btn")
                                        ) {
                                            Text(tr(language, "Clear Memory", "मेमोरी साफ़ करें"), color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }

                        // 7 Requested AI Learning Modes (wrapped, zero horizontal scroll)
                        val primaryModes = listOf(
                            AiLearningMode.TEACH_ME,
                            AiLearningMode.EXPLAIN_SIMPLY,
                            AiLearningMode.STEP_BY_STEP,
                            AiLearningMode.EXAM_PREP,
                            AiLearningMode.PRACTICE_WITH_ME,
                            AiLearningMode.QUICK_REVISION
                        )
                        val extraModes = listOf(
                            AiLearningMode.WHITEBOARD,
                            AiLearningMode.DETAILED_ANSWER,
                            AiLearningMode.SHORT_ANSWER,
                            AiLearningMode.PRACTICE_HINTS,
                            AiLearningMode.CHECK_UNDERSTANDING,
                            AiLearningMode.ENGLISH_COACH
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            primaryModes.forEach { mode ->
                                FilterChip(
                                    selected = learningMode == mode,
                                    onClick = { onSelectLearningMode(mode) },
                                    label = { Text(LocalizedStrings.aiModeLabel(mode, language)) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("ai_mode_${mode.id}")
                                )
                            }
                            FilterChip(
                                selected = false,
                                onClick = { selectedTab = AiStudioTab.PHOTO },
                                leadingIcon = { Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(tr(language, "Ask From Photo", "फ़ोटो से पूछें")) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("ai_mode_ASK_FROM_PHOTO")
                            )
                            TextButton(
                                onClick = { showExtraModes = !showExtraModes },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (showExtraModes) tr(language, "Less", "कम") else tr(language, "More…", "अन्य…"))
                            }
                        }
                        if (showExtraModes) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                extraModes.forEach { mode ->
                                    FilterChip(
                                        selected = learningMode == mode,
                                        onClick = { onSelectLearningMode(mode) },
                                        label = { Text(LocalizedStrings.aiModeLabel(mode, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        if (!voiceError.isNullOrBlank()) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                                ErrorStateBanner(message = voiceError!!)
                            }
                        }

                        // Speech playback bar when active/paused
                        if (isSpeaking || isPaused) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isPaused) tr(language, "Voice paused", "आवाज़ रुकी है")
                                        else tr(language, "Reading answer aloud…", "उत्तर सुनाया जा रहा है…"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandPurple
                                    )
                                    Row {
                                        IconButton(onClick = {
                                            if (isPaused) voiceController.resumeSpeech() else voiceController.pauseSpeech()
                                        }) {
                                            Icon(
                                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                                contentDescription = if (isPaused) "Play" else "Pause"
                                            )
                                        }
                                        IconButton(onClick = { voiceController.stopSpeech() }) {
                                            Icon(Icons.Rounded.Stop, contentDescription = "Stop")
                                        }
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val msgs = activeThread?.messages.orEmpty()
                            if (msgs.isEmpty() && aiChatState is AiTaskState.Idle) {
                                item {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AiTeacherAvatar(
                                            resId = R.drawable.img_ai_teacher_avatar_1798345392436,
                                            size = 76.dp
                                        )
                                        Text(
                                            text = tr(language, "Hi! I'm your SM GYAN AI Teacher", "नमस्ते! मैं आपका SM GYAN AI गुरु हूँ"),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = tr(
                                                language,
                                                "Ask any Maths, Science, Grammar or Exam doubt in Hindi, English, or Hinglish.",
                                                "गणित, विज्ञान, व्याकरण या परीक्षा से जुड़ा कोई भी प्रश्न पूछें।"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        val suggestions = listOf(
                                            tr(language, "Explain Pythagoras theorem step-by-step", "पाइथागोरस प्रमेय चरण-दर-चरण समझाएँ"),
                                            tr(language, "Difference between Speed and Velocity", "चाल और वेग में अंतर समझाएँ"),
                                            tr(language, "Practice 3 English grammar MCQs", "अंग्रेज़ी व्याकरण के 3 MCQ पूछें"),
                                            tr(language, "Short revision notes on Ohm's Law", "ओम के नियम पर संक्षिप्त नोट्स दें")
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            suggestions.forEach { prompt ->
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                                    onClick = {
                                                        if (isOnline) onSendChat(prompt) else draftText = prompt
                                                    },
                                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(18.dp))
                                                        Text(prompt, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            items(msgs, key = { it.id }) { msg ->
                                val isUser = msg.role == ChatRole.USER.id
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    if (!isUser) {
                                        AiTeacherAvatar(
                                            resId = R.drawable.img_ai_teacher_avatar_1798345392436,
                                            size = 32.dp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Surface(
                                        shape = if (isUser) {
                                            RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                                        } else {
                                            RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                                        },
                                        color = if (isUser) RoyalIndigo else MaterialTheme.colorScheme.surface,
                                        border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        shadowElevation = if (isUser) 2.dp else 1.dp,
                                        modifier = Modifier.weight(1f, fill = false).widthIn(max = 560.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = if (isUser) tr(language, "You", "आप") else "SM GYAN AI",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isUser) PureWhite.copy(alpha = 0.85f) else MaterialTheme.colorScheme.secondary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            if (isUser) {
                                                Text(
                                                    text = msg.text,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = PureWhite
                                                )
                                            } else {
                                                val useWhiteboard = learningMode == AiLearningMode.WHITEBOARD &&
                                                    WhiteboardParser.parseSteps(msg.text).isNotEmpty()
                                                if (useWhiteboard) {
                                                    WhiteboardStepCard(
                                                        rawText = msg.text,
                                                        language = language,
                                                        onCheckUnderstanding = {
                                                            onSelectLearningMode(AiLearningMode.CHECK_UNDERSTANDING)
                                                            onSendChat(
                                                                tri(
                                                                    language,
                                                                    "Please ask me 2 short questions to check my understanding of the topic above.",
                                                                    "कृपया ऊपर के विषय पर मेरी समझ जाँचने के लिए 2 छोटे प्रश्न पूछें।",
                                                                    "Upar wale topic par meri samajh check karne ke liye 2 short questions pucho."
                                                                )
                                                            )
                                                        }
                                                    )
                                                } else {
                                                    FormattedAiText(
                                                        text = msg.text,
                                                        baseColor = MaterialTheme.colorScheme.onSurface,
                                                        accentColor = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                    IconButton(onClick = { voiceController.speak(msg.text, language) }) {
                                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Read aloud", tint = MaterialTheme.colorScheme.secondary)
                                                    }
                                                    IconButton(onClick = { clipboard.setText(AnnotatedString(msg.text)) }) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy answer")
                                                    }
                                                    IconButton(onClick = {
                                                        PdfExporter.sharePlainText(context, "SM GYAN AI Answer", msg.text)
                                                    }) {
                                                        Icon(Icons.Rounded.Share, contentDescription = "Share answer")
                                                    }
                                                    IconButton(onClick = {
                                                        val title = activeThread?.title?.ifBlank { "AI Chat Answer" } ?: "AI Chat Answer"
                                                        onSaveDoubt(DoubtSource.CHAT, MainTrack.SCHOOL, title, msg.text)
                                                        onSaveAiAnswer(title, msg.text, trackContext)
                                                    }) {
                                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save answer")
                                                    }
                                                    IconButton(
                                                        onClick = { onReportAiAnswer(msg.text) },
                                                        modifier = Modifier.testTag("report_ai_answer_btn")
                                                    ) {
                                                        Icon(Icons.Rounded.Flag, contentDescription = "Report incorrect AI answer", tint = CoralError)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (isUser) {
                                        Spacer(Modifier.width(8.dp))
                                        StudentInitialAvatar(
                                            name = "You",
                                            size = 32.dp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (aiChatState is AiTaskState.Loading) {
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                        AiTeacherAvatar(resId = R.drawable.img_ai_teacher_avatar_1798345392436, size = 32.dp)
                                        ShimmerSkeletonCard(lines = 3, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            if (aiChatState is AiTaskState.Streaming) {
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                        AiTeacherAvatar(resId = R.drawable.img_ai_teacher_avatar_1798345392436, size = 32.dp)
                                        Surface(
                                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CircularProgressIndicator(
                                                        strokeWidth = 2.dp,
                                                        color = ElectricViolet,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = tr(language, "SM GYAN AI is writing…", "SM GYAN AI उत्तर लिख रहा है…"),
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                FormattedAiText(
                                                    text = aiChatState.text,
                                                    baseColor = MaterialTheme.colorScheme.onSurface,
                                                    accentColor = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (aiChatState is AiTaskState.Error) {
                                item {
                                    ErrorStateBanner(
                                        message = aiChatState.message,
                                        retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                                        onRetry = onRetryChat,
                                        modifier = Modifier.testTag("ai_chat_retry_banner")
                                    )
                                    TextButton(onClick = onClearChatError) {
                                        Text(tr(language, "Dismiss", "हटाएँ"))
                                    }
                                }
                            }
                        }

                        if (!isOnline) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                                ErrorStateBanner(
                                    message = tr(
                                        language,
                                        "Offline mode: connect to the internet to ask live Gemini AI questions.",
                                        "ऑफ़लाइन मोड: लाइव Gemini AI उत्तर के लिए कृपया इंटरनेट चालू करें।"
                                    )
                                )
                            }
                        }

                        // Sleek modern composer with Camera Upload + Voice Input + Gradient Send
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(bottom = 96.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    IconButton(
                                        onClick = { selectedTab = AiStudioTab.PHOTO },
                                        modifier = Modifier.testTag("composer_camera_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = tr(language, "Photo doubt solver", "फ़ोटो डाउट"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isListening) {
                                                voiceController.stopListening()
                                            } else {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    voiceController.startListening(language) { spoken -> draftText = spoken }
                                                } else {
                                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("voice_mic_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = tr(language, "Voice input", "आवाज़ से बोलें"),
                                            tint = if (isListening) CoralError else MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    OutlinedTextField(
                                        value = draftText,
                                        onValueChange = { draftText = it },
                                        placeholder = {
                                            Text(
                                                if (isListening) tr(language, "Listening…", "सुन रहा हूँ…")
                                                else tr(language, "Ask a doubt…", "अपना प्रश्न लिखें…")
                                            )
                                        },
                                        shape = RoundedCornerShape(24.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                            focusedContainerColor = MaterialTheme.colorScheme.background,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                                        ),
                                        maxLines = 3,
                                        modifier = Modifier.weight(1f).testTag("ai_chat_input")
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    val canSend = draftText.isNotBlank() && isOnline
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (canSend) Brush.linearGradient(listOf(RoyalIndigo, ElectricViolet))
                                                else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
                                            )
                                            .testTag("ai_chat_send_btn")
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val q = draftText.trim()
                                                if (q.isNotEmpty()) {
                                                    draftText = ""
                                                    onSendChat(q)
                                                }
                                            },
                                            enabled = canSend
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                                contentDescription = "Send question",
                                                tint = if (canSend) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AiStudioTab.PHOTO -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                Text(
                                    text = tr(language, "AI Photo Question Solver", "AI फ़ोटो प्रश्न हल"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "Step 1: Pick mode & photo → Step 2: Review & edit extracted text → Step 3: Solve step-by-step.",
                                        "चरण 1: मोड व फ़ोटो चुनें → चरण 2: पढ़े गए प्रश्न को जांचें → चरण 3: चरण-दर-चरण हल पाएँ।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PhotoSolveMode.entries.forEach { pm ->
                                        FilterChip(
                                            selected = photoSolveMode == pm,
                                            onClick = { onSelectPhotoSolveMode(pm) },
                                            label = { Text(LocalizedStrings.photoModeLabel(pm, language)) },
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("photo_mode_${pm.name.lowercase()}")
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                val camDir = File(context.cacheDir, "camera").apply { mkdirs() }
                                                val f = File(camDir, "q_${System.currentTimeMillis()}.jpg")
                                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                                                pendingCameraUri = uri
                                                cameraLauncher.launch(uri)
                                            } else {
                                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                            }
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("photo_camera_btn")
                                    ) {
                                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr(language, "Camera", "कैमरा"))
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("photo_gallery_btn")
                                    ) {
                                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr(language, "Gallery", "गैलरी"))
                                    }
                                }
                                selectedBitmap?.let { bmp ->
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Selected question photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(170.dp)
                                    )
                                    TextButton(onClick = {
                                        selectedBitmap = null
                                        onResetPhotoSolver()
                                    }) {
                                        Text(tr(language, "Clear Photo", "फ़ोटो हटाएँ"))
                                    }
                                }
                            }
                        }

                        if (photoOcrState is AiTaskState.Loading) {
                            item {
                                SoftSectionCard {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                        Text(tr(language, "Reading question text from photo…", "फ़ोटो से प्रश्न पढ़ा जा रहा है…"))
                                    }
                                }
                            }
                        }

                        if (photoOcrState is AiTaskState.Error) {
                            item {
                                ErrorStateBanner(
                                    message = photoOcrState.message,
                                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                                    onRetry = onRetryPhotoOcr
                                )
                            }
                        }

                        // Editable Question Review Box (always accessible so student can type/correct!)
                        item {
                            SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                Text(
                                    text = tr(language, "Review & Edit Question Text", "प्रश्न जांचें एवं सुधारें"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = photoExtractedText,
                                    onValueChange = onUpdateExtractedText,
                                    placeholder = {
                                        Text(tr(language, "Extracted question appears here. Fix any errors before solving…", "पढ़ा गया प्रश्न यहाँ दिखेगा। हल से पहले त्रुटि सुधारें…"))
                                    },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("photo_extracted_text_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MainTrack.entries.forEach { trk ->
                                        FilterChip(
                                            selected = photoTrack == trk,
                                            onClick = { photoTrack = trk },
                                            label = { Text(LocalizedStrings.trackLabel(trk, language)) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onSolvePhotoText(photoTrack) },
                                    enabled = isOnline && photoExtractedText.isNotBlank() && photoSolverState !is AiTaskState.Loading,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("solve_photo_text_btn")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(language, "Solve Step-by-Step", "चरण-दर-चरण हल करें"))
                                }
                            }
                        }

                        if (photoSolverState is AiTaskState.Loading || photoSolverState is AiTaskState.Streaming || photoSolverState is AiTaskState.Success) {
                            item {
                                val text = when (photoSolverState) {
                                    is AiTaskState.Streaming -> photoSolverState.text
                                    is AiTaskState.Success -> photoSolverState.text
                                    else -> tr(language, "Solving step by step…", "हल तैयार हो रहा है…")
                                }
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        ContentBadgePill(tr(language, "AI Solution", "AI हल"), isAi = true)
                                        if (photoSolverState is AiTaskState.Success) {
                                            Row {
                                                IconButton(onClick = { voiceController.speak(photoSolverState.text, language) }) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Read solution")
                                                }
                                                IconButton(onClick = { clipboard.setText(AnnotatedString(photoSolverState.text)) }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy solution")
                                                }
                                                IconButton(onClick = {
                                                    PdfExporter.sharePlainText(context, photoExtractedText.take(60), photoSolverState.text)
                                                }) {
                                                    Icon(Icons.Rounded.Share, contentDescription = "Share solution")
                                                }
                                                IconButton(onClick = {
                                                    onSaveDoubt(DoubtSource.PHOTO, photoTrack, photoExtractedText, photoSolverState.text)
                                                }) {
                                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save solution")
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    if (photoSolverState is AiTaskState.Loading) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                            Text(text, style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else {
                                        FormattedAiText(
                                            text = text,
                                            baseColor = MaterialTheme.colorScheme.onSurface,
                                            accentColor = BrandPurple
                                        )
                                    }
                                    if (photoSolverState is AiTaskState.Success) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onGenerateSimilarQuestions(photoExtractedText) },
                                            enabled = isOnline && similarQuestionsState !is AiTaskState.Loading,
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("practice_similar_qs_btn")
                                        ) {
                                            if (similarQuestionsState is AiTaskState.Loading) {
                                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                            } else {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(tri(language, "Practice Similar Questions", "समान प्रश्न अभ्यास करें", "Similar Questions Practice Karo"))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (similarQuestions.isNotEmpty()) {
                            item {
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)) {
                                    Text(
                                        text = tri(language, "Similar Practice Questions (AI Practice)", "समान अभ्यास प्रश्न (AI अभ्यास)", "Similar Practice Questions"),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    similarQuestions.forEachIndexed { idx, sq ->
                                        Column(modifier = Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("Q${idx + 1}. ${sq.prompt.get(language)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                            Text(
                                                "Ans: ${sq.options.getOrNull(sq.correctIndex)?.get(language).orEmpty()} — ${sq.explanation.get(language)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (photoSolverState is AiTaskState.Error) {
                            item {
                                ErrorStateBanner(
                                    message = photoSolverState.message,
                                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                                    onRetry = onRetryPhotoSolve
                                )
                            }
                        }
                    }
                }

                AiStudioTab.NOTES -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        item {
                            AiNotesMakerPanel(
                                language = language,
                                isOnline = isOnline,
                                notesState = notesMakerState,
                                savedNotes = savedAiNotes,
                                mindMapState = mindMapState,
                                latestMindMap = latestMindMap,
                                savedMindMaps = savedMindMaps,
                                busyFlashcardsNoteId = noteFlashcardsBusyId,
                                onGenerateNote = onGenerateNote,
                                onRetryNote = onRetryNote,
                                onGenerateMindMap = onGenerateMindMap,
                                onSelectMindMap = onSelectMindMap,
                                onDeleteMindMap = onDeleteMindMap,
                                onUpdateNote = onUpdateSavedNote,
                                onToggleBookmark = onToggleNoteBookmark,
                                onDeleteNote = onDeleteSavedNote,
                                onGenerateFlashcardsFromNote = onGenerateFlashcardsFromNote
                            )
                        }
                    }
                }

                AiStudioTab.HISTORY -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (solvedDoubts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.BookmarkAdd,
                                    title = tr(language, "No saved doubts yet", "अभी कोई सहेजा डाउट नहीं"),
                                    subtitle = tr(language, "Save AI Chat or Photo solutions to revisit them offline anytime.", "ऑफ़लाइन दोबारा पढ़ने हेतु AI हल सहेजें।")
                                )
                            }
                        } else {
                            items(solvedDoubts, key = { it.id }) { doubt ->
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ContentBadgePill(doubt.source, isAi = true)
                                        IconButton(onClick = { onDeleteDoubt(doubt.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete doubt", tint = CoralError)
                                        }
                                    }
                                    Text(
                                        text = doubt.questionText,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FormattedAiText(
                                        text = doubt.solutionText,
                                        baseColor = MaterialTheme.colorScheme.onSurface,
                                        accentColor = BrandPurple
                                    )
                                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                        IconButton(onClick = { voiceController.speak(doubt.solutionText, language) }) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Read saved doubt")
                                        }
                                        IconButton(onClick = { clipboard.setText(AnnotatedString(doubt.solutionText)) }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy saved doubt")
                                        }
                                        IconButton(onClick = {
                                            PdfExporter.sharePlainText(context, doubt.questionText, doubt.solutionText)
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Share saved doubt")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
}.getOrNull()
