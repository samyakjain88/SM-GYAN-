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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.AiChatMessage
import com.example.data.AppLanguage
import com.example.data.ChatRole
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.SolvedDoubt
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.InfoChipPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint
import com.example.viewmodel.AiTaskState
import java.io.File

enum class AiStudioTab { CHAT, PHOTO }

@Composable
fun AiSolverScreen(
    initialTab: AiStudioTab,
    language: AppLanguage,
    trackContext: String,
    messages: List<AiChatMessage>,
    aiChatState: AiTaskState,
    photoSolverState: AiTaskState,
    solvedDoubts: List<SolvedDoubt>,
    pendingDraft: String,
    onConsumeDraft: () -> Unit,
    onSelectTrackContext: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onSendChat: (String) -> Unit,
    onClearChatError: () -> Unit,
    onClearChatHistory: () -> Unit,
    onSolvePhoto: (Bitmap, String, MainTrack) -> Unit,
    onResetPhotoSolver: () -> Unit,
    onSavePhotoDoubt: (MainTrack, String, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    onSwitchToChatWithPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "AI Study Studio", "AI अध्ययन स्टूडियो"),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = tr(language, "Bilingual Teacher & Photo Solver", "द्विभाषी AI गुरु एवं फ़ोटो हल"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }

            // Segmented Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AiStudioTab.entries.forEach { tab ->
                        val active = activeTab == tab
                        val label = if (tab == AiStudioTab.CHAT) {
                            tr(language, "AI Teacher", "AI गुरु चैट")
                        } else {
                            tr(language, "Photo Solver", "फ़ोटो प्रश्न हल")
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) BrandBlue else Color.Transparent)
                                .clickable { activeTab = tab }
                                .testTag("ai_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (tab == AiStudioTab.CHAT) Icons.Rounded.AutoAwesome else Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = if (active) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == AiStudioTab.CHAT) {
            AiTeacherChatPane(
                language = language,
                trackContext = trackContext,
                messages = messages,
                aiChatState = aiChatState,
                pendingDraft = pendingDraft,
                onConsumeDraft = onConsumeDraft,
                onSelectTrackContext = onSelectTrackContext,
                onSendChat = onSendChat,
                onClearChatError = onClearChatError,
                onClearChatHistory = onClearChatHistory,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 760.dp)
            )
        } else {
            PhotoSolverPane(
                language = language,
                photoSolverState = photoSolverState,
                solvedDoubts = solvedDoubts,
                onSolvePhoto = onSolvePhoto,
                onResetPhotoSolver = onResetPhotoSolver,
                onSavePhotoDoubt = onSavePhotoDoubt,
                onDeleteDoubt = onDeleteDoubt,
                onAskFollowUp = { prompt ->
                    activeTab = AiStudioTab.CHAT
                    onSwitchToChatWithPrompt(prompt)
                },
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 760.dp)
            )
        }
    }
}

@Composable
private fun AiTeacherChatPane(
    language: AppLanguage,
    trackContext: String,
    messages: List<AiChatMessage>,
    aiChatState: AiTaskState,
    pendingDraft: String,
    onConsumeDraft: () -> Unit,
    onSelectTrackContext: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onClearChatError: () -> Unit,
    onClearChatHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(pendingDraft) {
        if (pendingDraft.isNotBlank()) {
            inputText = pendingDraft
            onConsumeDraft()
        }
    }

    LaunchedEffect(messages.size, aiChatState) {
        if (messages.isNotEmpty() || aiChatState is AiTaskState.Streaming) {
            val target = (messages.size + if (aiChatState is AiTaskState.Streaming) 1 else 0).coerceAtLeast(1) - 1
            listState.animateScrollToItem(target)
        }
    }

    val contextOptions = listOf("SCHOOL", "MP_BOARD", "SSC", "RAILWAY", "POLICE", "PATWARI", "BANKING")
    val starterPrompts = if (language == AppLanguage.HI) {
        listOf(
            "ओम का नियम सरल उदाहरण के साथ समझाएँ",
            "द्विघात समीकरण के मूलों की प्रकृति बताइए",
            "SSC प्रतिशत के तेज शॉर्टकट दें"
        )
    } else {
        listOf(
            "Explain Ohm's Law with a simple example",
            "Nature of roots in quadratic equations",
            "Give 3 fast SSC percentage shortcuts"
        )
    }
    val isBusy = aiChatState is AiTaskState.Loading || aiChatState is AiTaskState.Streaming

    Column(modifier = modifier.fillMaxSize()) {
        // Track Context Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            contextOptions.forEach { opt ->
                FilterChip(
                    selected = trackContext == opt,
                    onClick = { onSelectTrackContext(opt) },
                    label = { Text(opt.replace("_", " ")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepNavy,
                        selectedLabelColor = PureWhite
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClearChatHistory) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear chat history")
                }
            }
        }

        // Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && aiChatState is AiTaskState.Idle) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = tr(language, "Ask Your AI Teacher Anything", "अपने AI गुरु से कुछ भी पूछें"),
                        subtitle = tr(
                            language,
                            "Get step-by-step explanations in English or Hindi for School, MP Board, and Govt Exams.",
                            "स्कूल, एमपी बोर्ड और सरकारी परीक्षाओं के लिए हिंदी या अंग्रेज़ी में सरल चरणबद्ध उत्तर पाएँ।"
                        )
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        starterPrompts.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSendChat(prompt) }
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                ChatBubble(
                    isUser = msg.role == ChatRole.USER.id,
                    text = msg.text
                )
            }

            when (aiChatState) {
                is AiTaskState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = tr(language, "AI Teacher is thinking…", "AI गुरु सोच रहे हैं…"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                is AiTaskState.Streaming -> {
                    item {
                        ChatBubble(isUser = false, text = aiChatState.text)
                    }
                }
                is AiTaskState.Error -> {
                    item {
                        ErrorStateBanner(
                            message = aiChatState.message,
                            retryLabel = tr(language, "Dismiss", "बंद करें"),
                            onRetry = onClearChatError
                        )
                    }
                }
                else -> Unit
            }
        }

        // Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(tr(language, "Type your doubt…", "अपना प्रश्न लिखें…"))
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Surface(
                    shape = CircleShape,
                    color = if (!isBusy && inputText.isNotBlank()) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isBusy && inputText.isNotBlank()) {
                            val toSend = inputText
                            inputText = ""
                            onSendChat(toSend)
                        }
                        .testTag("ai_chat_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (!isBusy && inputText.isNotBlank()) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(isUser: Boolean, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) BrandBlue else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) PureWhite else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
            )
        }
    }
}

@Composable
private fun PhotoSolverPane(
    language: AppLanguage,
    photoSolverState: AiTaskState,
    solvedDoubts: List<SolvedDoubt>,
    onSolvePhoto: (Bitmap, String, MainTrack) -> Unit,
    onResetPhotoSolver: () -> Unit,
    onSavePhotoDoubt: (MainTrack, String, String) -> Unit,
    onDeleteDoubt: (String) -> Unit,
    onAskFollowUp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var noteText by remember { mutableStateOf("") }
    var selectedTrack by remember { mutableStateOf(MainTrack.SCHOOL) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            selectedBitmap = decodeBitmapFromUri(context, uri)
            onResetPhotoSolver()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            val uri = createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            permissionDeniedNote = true
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedBitmap = decodeBitmapFromUri(context, uri)
            onResetPhotoSolver()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MainTrack.entries.forEach { track ->
                FilterChip(
                    selected = selectedTrack == track,
                    onClick = { selectedTrack = track },
                    label = { Text(LocalizedStrings.trackLabel(track, language)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlue,
                        selectedLabelColor = PureWhite
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Camera & Gallery Picker Card
        SoftSectionCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(language, "Upload or Capture a Question Photo", "प्रश्न की फ़ोटो खींचें या गैलरी से चुनें"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                val bmp = selectedBitmap
                if (bmp != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Selected question photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Surface(
                            shape = CircleShape,
                            color = DeepNavy.copy(alpha = 0.8f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    selectedBitmap = null
                                    onResetPhotoSolver()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, "Remove photo", tint = PureWhite)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                permissionDeniedNote = false
                                val uri = createTempPhotoUri(context)
                                pendingCameraUri = uri
                                takePictureLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("photo_solver_camera_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(language, "Camera", "कैमरा"))
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("photo_solver_gallery_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(language, "Gallery", "गैलरी"))
                    }
                }

                if (permissionDeniedNote) {
                    ErrorStateBanner(
                        message = tr(
                            language,
                            "Camera permission denied. You can still pick a question image from the Gallery.",
                            "कैमरा अनुमति अस्वीकृत। आप अभी भी गैलरी से प्रश्न की फ़ोटो चुन सकते हैं।"
                        )
                    )
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = {
                        Text(tr(language, "Optional note (e.g. Solve Question 3)", "वैकल्पिक निर्देश (जैसे प्रश्न 3 हल करें)"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        selectedBitmap?.let { onSolvePhoto(it, noteText, selectedTrack) }
                    },
                    enabled = selectedBitmap != null &&
                        photoSolverState !is AiTaskState.Loading &&
                        photoSolverState !is AiTaskState.Streaming,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("photo_solver_submit_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(language, "Solve with AI", "AI से हल प्राप्त करें"))
                }
            }
        }

        // Solution Result Card
        when (photoSolverState) {
            is AiTaskState.Loading -> {
                SoftSectionCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Text(
                            text = tr(language, "Reading question photo & solving step-by-step…", "फ़ोटो पढ़ी जा रही है और चरणबद्ध हल तैयार हो रहा है…"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            is AiTaskState.Streaming -> {
                SoftSectionCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoChipPill(text = tr(language, "Solving…", "हल हो रहा है…"))
                        Text(photoSolverState.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is AiTaskState.Success -> {
                SoftSectionCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoChipPill(text = tr(language, "Step-by-Step Solution", "चरण-दर-चरण हल"))
                        Text(photoSolverState.text, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSavePhotoDoubt(selectedTrack, noteText, photoSolverState.text) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "Save Doubt", "सहेजें"))
                            }
                            OutlinedButton(
                                onClick = {
                                    onAskFollowUp(
                                        tr(
                                            language,
                                            "Explain this solution further: ${photoSolverState.text.take(280)}",
                                            "इस हल को और सरल ढंग से समझाएँ: ${photoSolverState.text.take(280)}"
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(tr(language, "Follow Up", "और पूछें"))
                            }
                        }
                    }
                }
            }
            is AiTaskState.Error -> {
                ErrorStateBanner(
                    message = photoSolverState.message,
                    retryLabel = tr(language, "Retry", "पुनः"),
                    onRetry = {
                        selectedBitmap?.let { onSolvePhoto(it, noteText, selectedTrack) }
                    }
                )
            }
            else -> Unit
        }

        // Recent Saved Doubts
        if (solvedDoubts.isNotEmpty()) {
            Text(
                text = tr(language, "Saved Doubts", "सहेजे गए हल"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            solvedDoubts.forEach { doubt ->
                SoftSectionCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            InfoChipPill(
                                text = "${doubt.source} • ${doubt.track}",
                                containerColor = SoftBlueTint,
                                contentColor = BrandBlue
                            )
                            IconButton(onClick = { onDeleteDoubt(doubt.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete doubt")
                            }
                        }
                        Text(
                            text = doubt.questionText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = doubt.solutionText.take(240) + if (doubt.solutionText.length > 240) "…" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                onAskFollowUp(
                                    tr(
                                        language,
                                        "Review this doubt: ${doubt.questionText}",
                                        "इस प्रश्न की समीक्षा करें: ${doubt.questionText}"
                                    )
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr(language, "Continue in AI Teacher", "AI गुरु में जारी रखें"))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun createTempPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val photoFile = File.createTempFile("smgyan_q_", ".jpg", dir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
} catch (_: Exception) {
    null
}
