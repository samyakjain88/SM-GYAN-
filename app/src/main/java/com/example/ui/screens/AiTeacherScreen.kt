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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.example.core.VoiceTeacherController
import com.example.data.AiLearningMode
import com.example.data.AiNoteType
import com.example.data.AppLanguage
import com.example.data.ChatRole
import com.example.data.ChatThread
import com.example.data.DoubtSource
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.SavedAiNote
import com.example.data.SolvedDoubt
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralError
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AiTaskState
import java.io.File

enum class AiStudioTab { CHAT, PHOTO, NOTES, HISTORY }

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
    notesMakerState: AiTaskState,
    savedAiNotes: List<SavedAiNote>,
    solvedDoubts: List<SolvedDoubt>,
    pendingDraft: String,
    onConsumeDraft: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectLearningMode: (AiLearningMode) -> Unit,
    onNewThread: () -> Unit,
    onSelectThread: (String) -> Unit,
    onClearThread: () -> Unit,
    onSendChat: (String) -> Unit,
    onClearChatError: () -> Unit,
    onExtractPhotoText: (Bitmap) -> Unit,
    onUpdateExtractedText: (String) -> Unit,
    onSolvePhotoText: (MainTrack) -> Unit,
    onResetPhotoSolver: () -> Unit,
    onSaveDoubt: (DoubtSource, MainTrack, String, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    onGenerateNote: (String, String, AiNoteType) -> Unit,
    onUpdateSavedNote: (String, String, String) -> Unit,
    onToggleNoteBookmark: (String) -> Unit,
    onDeleteSavedNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "AI Teacher Studio", "AI गुरु स्टूडियो"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ContentBadgePill("$aiUsageToday / $aiDailyLimit AI", isAi = true)
                        Text(
                            text = trackContext.take(28),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                        // Thread switcher + New Chat
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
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

                        // 6 Learning Modes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AiLearningMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = learningMode == mode,
                                    onClick = { onSelectLearningMode(mode) },
                                    label = { Text(LocalizedStrings.aiModeLabel(mode, language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val msgs = activeThread?.messages.orEmpty()
                            if (msgs.isEmpty() && aiChatState is AiTaskState.Idle) {
                                item {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = tr(language, "Ask anything in Hindi or English", "हिंदी या अंग्रेज़ी में कुछ भी पूछें"),
                                        subtitle = tr(
                                            language,
                                            "Pick a learning mode above, type a question, or tap the mic for Voice Teacher.",
                                            "ऊपर शिक्षण मोड चुनें, प्रश्न लिखें या आवाज़ से पूछने हेतु माइक दबाएँ।"
                                        )
                                    )
                                }
                            }
                            items(msgs, key = { it.id }) { msg ->
                                val isUser = msg.role == ChatRole.USER.id
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isUser) BrandBlue else MaterialTheme.colorScheme.surface,
                                    border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (isUser) tr(language, "You", "आप") else "SM GYAN AI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isUser) PureWhite.copy(alpha = 0.85f) else BrandPurple
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isUser) PureWhite else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (!isUser) {
                                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                IconButton(onClick = { voiceController.speak(msg.text, language) }) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Read aloud", tint = BrandPurple)
                                                }
                                                IconButton(onClick = { clipboard.setText(AnnotatedString(msg.text)) }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy answer")
                                                }
                                                IconButton(onClick = {
                                                    onSaveDoubt(DoubtSource.CHAT, MainTrack.SCHOOL, "AI Chat Answer", msg.text)
                                                }) {
                                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save answer")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (aiChatState is AiTaskState.Loading || aiChatState is AiTaskState.Streaming) {
                                item {
                                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (aiChatState is AiTaskState.Streaming) aiChatState.text
                                                else tr(language, "Thinking…", "सोच रहा हूँ…"),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                            if (aiChatState is AiTaskState.Error) {
                                item {
                                    ErrorStateBanner(message = aiChatState.message)
                                    TextButton(onClick = onClearChatError) {
                                        Text(tr(language, "Dismiss", "हटाएँ"))
                                    }
                                }
                            }
                        }

                        // Composer with Mic (Voice Teacher) + Send
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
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
                                        tint = if (isListening) CoralError else BrandPurple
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
                                    maxLines = 3,
                                    modifier = Modifier.weight(1f).testTag("ai_chat_input")
                                )
                                IconButton(
                                    onClick = {
                                        val q = draftText.trim()
                                        if (q.isNotEmpty()) {
                                            draftText = ""
                                            onSendChat(q)
                                        }
                                    },
                                    enabled = draftText.isNotBlank() && isOnline,
                                    modifier = Modifier.testTag("ai_chat_send_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Send question",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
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
                                        "Step 1: Capture/pick a photo → Step 2: Review & edit extracted text → Step 3: Solve step-by-step.",
                                        "चरण 1: फ़ोटो लें/चुनें → चरण 2: पढ़े गए प्रश्न को जांचें/सुधारें → चरण 3: चरण-दर-चरण हल पाएँ।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                            item { ErrorStateBanner(message = photoOcrState.message) }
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
                                                IconButton(onClick = {
                                                    onSaveDoubt(DoubtSource.PHOTO, photoTrack, photoExtractedText, photoSolverState.text)
                                                }) {
                                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save solution")
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        if (photoSolverState is AiTaskState.Error) {
                            item { ErrorStateBanner(message = photoSolverState.message) }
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
                                onGenerateNote = onGenerateNote,
                                onUpdateNote = onUpdateSavedNote,
                                onToggleBookmark = onToggleNoteBookmark,
                                onDeleteNote = onDeleteSavedNote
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
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = doubt.solutionText, style = MaterialTheme.typography.bodySmall)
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
