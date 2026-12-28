package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.StudyStream
import com.example.ui.components.BrandAsyncImage
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyHighlight
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(600, easing = FastOutSlowInEasing))
        delay(1100)
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(MidnightNavy, BrandBlueDark, BrandPurpleDark)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(340.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(BrandPurple.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = DeepNavy,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.28f)),
                shadowElevation = 14.dp,
                modifier = Modifier.size(124.dp)
            ) {
                BrandAsyncImage(
                    resId = R.drawable.img_sm_gyan_logo,
                    contentDescription = "SM GYAN logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "SM GYAN",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 36.sp,
                    letterSpacing = 2.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Learn Smart. Achieve More.",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = SkyHighlight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "School • MP Board • CBSE • Govt Exams • AI Teacher",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    language: AppLanguage,
    darkMode: Boolean,
    initialName: String,
    initialClass: Int,
    initialBoard: BoardType,
    initialStream: StudyStream,
    initialExam: GovtExamCategory,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onContinueGuest: (String, Int, BoardType, StudyStream, GovtExamCategory) -> Unit,
    onGoogleSignedIn: (String, Int, BoardType, StudyStream, GovtExamCategory) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var name by remember { mutableStateOf(if (initialName == "SM GYAN Learner") "" else initialName) }
    var selectedClass by remember { mutableIntStateOf(initialClass) }
    var selectedBoard by remember { mutableStateOf(initialBoard) }
    var selectedStream by remember { mutableStateOf(initialStream) }
    var selectedExam by remember { mutableStateOf(initialExam) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        BrandAsyncImage(R.drawable.img_sm_gyan_logo, "SM GYAN", Modifier.fillMaxSize())
                    }
                    Text(
                        text = "SM GYAN",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ThemeToggleIconButton(darkMode = darkMode, onToggle = onToggleDarkMode)
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(BrandBlue, BrandPurple)),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(language, "Learn Smart. Achieve More.", "स्मार्ट सीखें। अधिक हासिल करें।"),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Set up your bilingual study workspace in 10 seconds. Start right away in Guest mode — optional Google Sign-In enables cloud sync.",
                                    "10 सेकंड में अपना अध्ययन सेट करें। गेस्ट मोड में तुरंत शुरू करें — क्लाउड सिंक के लिए Google साइन इन वैकल्पिक है।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(tr(language, "Your Name (optional)", "आपका नाम (वैकल्पिक)")) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                        )

                        Text(
                            text = tr(language, "Select Class", "कक्षा चुनें"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..12).forEach { cls ->
                                FilterChip(
                                    selected = selectedClass == cls,
                                    onClick = { selectedClass = cls },
                                    label = { Text(tr(language, "Class $cls", "कक्षा $cls")) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Text(
                            text = tr(language, "Select Board", "बोर्ड चुनें"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BoardType.entries.forEach { board ->
                                FilterChip(
                                    selected = selectedBoard == board,
                                    onClick = { selectedBoard = board },
                                    label = { Text(LocalizedStrings.boardLabel(board, language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        if (selectedClass >= 11) {
                            Text(
                                text = tr(language, "Stream", "संकाय"),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(StudyStream.PCM, StudyStream.PCB, StudyStream.COMMERCE, StudyStream.ARTS).forEach { st ->
                                    FilterChip(
                                        selected = selectedStream == st,
                                        onClick = { selectedStream = st },
                                        label = { Text(LocalizedStrings.streamLabel(st, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = tr(language, "Target Govt Exam (optional)", "लक्षित सरकारी परीक्षा (वैकल्पिक)"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GovtExamCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedExam == cat,
                                    onClick = { selectedExam = cat },
                                    label = { Text(LocalizedStrings.govtExamLabel(cat, language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(18.dp))
                            Text(
                                text = tr(language, "Guest mode saves locally. AI tools work online.", "गेस्ट मोड डिवाइस पर सहेजता है। AI टूल ऑनलाइन चलते हैं।"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            ErrorStateBanner(message = errorMessage!!)
                        }

                        Button(
                            onClick = {
                                val finalName = name.trim().ifBlank { "SM GYAN Learner" }
                                onContinueGuest(finalName, selectedClass, selectedBoard, selectedStream, selectedExam)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = PureWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("continue_guest_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(language, "Start Learning (Guest Mode)", "पढ़ाई शुरू करें (गेस्ट मोड)"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        val finalName = name.trim().ifBlank { "SM GYAN Learner" }
                                        onGoogleSignedIn(finalName, selectedClass, selectedBoard, selectedStream, selectedExam)
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("onboarding_google_signin_btn")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(tr(language, "Signing in…", "साइन इन हो रहा है…"))
                            } else {
                                Text(tr(language, "Sign in with Google (Cloud Sync)", "Google साइन इन (क्लाउड सिंक)"))
                            }
                        }
                    }
                }
            }
        }
    }
}
