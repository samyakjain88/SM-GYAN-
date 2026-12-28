package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.example.ui.components.CircularMasteryRing
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyBlueAccent
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.example.ui.components.CircularMasteryRing
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SkyBlueAccent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.PictureAsPdf
import com.example.core.PdfExporter
import com.example.core.PracticeEngine
import com.example.data.AiModelPaper
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.ContentProvenance
import com.example.data.CustomTestSeries
import com.example.data.DescriptiveEvaluation
import com.example.data.ExamGoal
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.WeakTopicStat
import com.example.data.LocalizedStrings.tri
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.QuizSessionState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    language: AppLanguage,
    isOnline: Boolean,
    session: QuizSessionState,
    recentAttempts: List<QuizAttempt>,
    weakTopics: Map<String, WeakTopicStat>,
    incorrectCount: Int,
    savedQuestionSourceIds: Set<String>,
    customTestSeries: List<CustomTestSeries>,
    dailyChallengeCompleted: Boolean,
    aiQuizLoading: Boolean,
    examGoals: List<ExamGoal>,
    aiStudySuggestion: AiTaskState,
    onToggleLanguage: () -> Unit,
    onSelectFilter: (QuizFilter, Boolean) -> Unit,
    onUpdateShuffle: (shuffleQuestions: Boolean, shuffleOptions: Boolean) -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartCustomSeries: (CustomTestSeries) -> Unit,
    onRetryIncorrect: () -> Unit,
    onToggleSaveQuestion: (sourceId: String, subject: String, prompt: String, explanation: String, provenance: ContentProvenance) -> Unit,
    onGenerateAiQuiz: (String) -> Unit,
    onTickTimer: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    onOpenTimetable: () -> Unit,
    onSaveExamGoal: (String, String, Int, String) -> Unit,
    onDeleteExamGoal: (String) -> Unit,
    onGenerateAiStudySuggestion: () -> Unit,
    selectedBoard: BoardType = BoardType.MP_BOARD,
    selectedClass: Int = 10,
    modelPaperState: AiTaskState = AiTaskState.Idle,
    latestModelPaper: AiModelPaper? = null,
    savedModelPapers: List<AiModelPaper> = emptyList(),
    descriptiveEvalState: AiTaskState = AiTaskState.Idle,
    latestDescriptiveEval: DescriptiveEvaluation? = null,
    onGenerateModelPaper: (BoardType, Int, String, Int) -> Unit = { _, _, _, _ -> },
    onSelectModelPaper: (AiModelPaper) -> Unit = {},
    onDeleteModelPaper: (String) -> Unit = {},
    onEvaluateDescriptive: (String, String, Int) -> Unit = { _, _, _ -> },
    onPreviousQuestion: () -> Unit = {},
    onJumpToQuestion: (Int) -> Unit = {},
    onSubmitQuiz: () -> Unit = onNextQuestion,
    onShareRecorded: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var topTab by remember { mutableIntStateOf(0) } // 0 = Mock Tests, 1 = Smart Planner
    var timedToggle by remember { mutableStateOf(session.timedMode) }
    var aiTopic by remember { mutableStateOf("") }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    // Countdown timer loop when timed mode active
    LaunchedEffect(session.timedMode, session.completed, session.remainingSeconds) {
        if (session.timedMode && !session.completed && session.remainingSeconds > 0) {
            delay(1000L)
            onTickTimer()
        }
    }

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Tests & Planner", "टेस्ट व प्लानर"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }

            TabRow(selectedTabIndex = topTab) {
                Tab(selected = topTab == 0, onClick = { topTab = 0 }, text = { Text(tr(language, "Tests & Quizzes", "टेस्ट व क्विज़")) })
                Tab(selected = topTab == 1, onClick = { topTab = 1 }, text = { Text(tr(language, "Study Planner", "स्टडी प्लानर")) })
            }

            if (topTab == 0) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Daily 5-Question Challenge Banner
                    item {
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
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
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (dailyChallengeCompleted) EmeraldSuccess else AmberStreak
                                    )
                                    Column {
                                        Text(
                                            text = tr(language, "Daily 5-Question Challenge", "दैनिक 5-प्रश्न चैलेंज"),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = if (dailyChallengeCompleted) tr(language, "Completed today! Replay anytime.", "आज पूर्ण! कभी भी दोबारा खेलें।")
                                            else tr(language, "Fresh 5-Q mix • Earn +30 bonus XP", "5 नए प्रश्न • +30 बोनस XP पाएं"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Button(
                                    onClick = onStartDailyChallenge,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("start_daily_challenge_btn")
                                ) {
                                    Text(tr(language, "Start", "शुरू"))
                                }
                            }
                        }
                    }

                    // Filters + Timed & Shuffle toggles
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuizFilter.entries.forEach { f ->
                                    FilterChip(
                                        selected = session.filter == f && session.titleOverride == null,
                                        onClick = { onSelectFilter(f, timedToggle) },
                                        label = { Text(LocalizedStrings.quizFilterLabel(f, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = session.shuffleQuestions,
                                    onClick = { onUpdateShuffle(!session.shuffleQuestions, session.shuffleOptions) },
                                    leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(tr(language, "Shuffle Qs", "प्रश्न बदलें")) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("shuffle_questions_chip")
                                )
                                FilterChip(
                                    selected = session.shuffleOptions,
                                    onClick = { onUpdateShuffle(session.shuffleQuestions, !session.shuffleOptions) },
                                    leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(tr(language, "Shuffle Choices", "विकल्प बदलें")) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("shuffle_options_chip")
                                )
                                FilterChip(
                                    selected = timedToggle,
                                    onClick = {
                                        timedToggle = !timedToggle
                                        onSelectFilter(session.filter, timedToggle)
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(tr(language, "Timed", "टाइमर")) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    // Active Exam-Mode Mock Test / Completed Summary
                    item {
                        if (showSubmitConfirm) {
                            val totalQ = session.questions.size
                            val answeredCount = session.answers.size
                            val unansweredCount = (totalQ - answeredCount).coerceAtLeast(0)
                            AlertDialog(
                                onDismissRequest = { showSubmitConfirm = false },
                                title = {
                                    Text(
                                        tr(language, "Submit Test?", "टेस्ट जमा करें?"),
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Text(
                                        tr(
                                            language,
                                            "You answered $answeredCount of $totalQ questions" +
                                                if (unansweredCount > 0) " ($unansweredCount unanswered)." else ".",
                                            "आपने $totalQ में से $answeredCount प्रश्नों के उत्तर दिए हैं" +
                                                if (unansweredCount > 0) " ($unansweredCount शेष)।" else "।"
                                        )
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            showSubmitConfirm = false
                                            onSubmitQuiz()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = PureWhite)
                                    ) {
                                        Text(tr(language, "Submit Now", "जमा करें"))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showSubmitConfirm = false }) {
                                        Text(tr(language, "Keep Reviewing", "समीक्षा जारी रखें"))
                                    }
                                }
                            )
                        }

                        if (session.completed) {
                            val total = session.questions.size.coerceAtLeast(1)
                            val pct = ((session.score * 100f) / total).toInt().coerceIn(0, 100)
                            SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularMasteryRing(
                                        progress = pct / 100f,
                                        label = tr(language, "Final Score", "अंतिम स्कोर"),
                                        valueText = "$pct%",
                                        size = 112.dp,
                                        strokeWidth = 10.dp,
                                        accentColor = if (pct >= 70) EmeraldSuccess else RoyalIndigo,
                                        secondaryColor = if (pct >= 70) SkyBlueAccent else ElectricViolet
                                    )
                                    Text(
                                        "${session.score} / $total ${tr(language, "Correct", "सही")}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (session.negativeMarkPerWrong > 0.0) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    tr(language, "Raw: +${session.score}", "सही: +${session.score}"),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = EmeraldSuccess
                                                )
                                                Text(
                                                    tr(language, "Penalty: −${session.negativePenalty}", "कटौती: −${session.negativePenalty}"),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = CoralError
                                                )
                                                Text(
                                                    tr(language, "Net: ${session.netScore}", "नेट: ${session.netScore}"),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = RoyalIndigo
                                                )
                                            }
                                        }
                                    }
                                    session.updatedStreak?.let { s ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = EmeraldSuccess.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                tr(language, "Streak updated: $s day(s)!", "स्ट्रीक अपडेट: $s दिन!"),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldSuccess,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = onRestart,
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = PureWhite),
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("quiz_restart_btn")
                                        ) {
                                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(tr(language, "Retake", "पुनः प्रयास"))
                                        }
                                        if (incorrectCount > 0) {
                                            OutlinedButton(onClick = onRetryIncorrect, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text(tr(language, "Retry Wrong ($incorrectCount)", "गलत ($incorrectCount)"))
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val shareMsg = PracticeEngine.buildPrivacySafeShareText(
                                                    quizTitle = session.titleOverride ?: LocalizedStrings.quizFilterLabel(session.filter, language),
                                                    score = session.score,
                                                    totalQuestions = total,
                                                    accuracyPercent = pct,
                                                    language = language
                                                )
                                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareMsg)
                                                }
                                                onShareRecorded()
                                                context.startActivity(Intent.createChooser(sendIntent, tr(language, "Share Challenge", "चैलेंज शेयर करें")))
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("quiz_share_challenge_btn")
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(tr(language, "Share", "शेयर"))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    // Detailed Question-by-Question Review & Explanations
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = tr(language, "Detailed Answer Review", "उत्तर समीक्षा व व्याख्या"),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        session.questions.forEachIndexed { idx, rq ->
                                            val picked = session.answers[idx]
                                            val ok = picked == rq.correctIndex
                                            val isSaved = rq.id in savedQuestionSourceIds
                                            val cardTint = if (ok) EmeraldSuccess else CoralError
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = cardTint.copy(alpha = 0.11f),
                                                border = BorderStroke(1.dp, cardTint.copy(alpha = 0.35f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Q${idx + 1}. ${rq.prompt.get(language)}",
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                onToggleSaveQuestion(
                                                                    rq.id,
                                                                    rq.subject.get(language),
                                                                    rq.prompt.get(language),
                                                                    "${tr(language, "Correct:", "सही:")} ${rq.options.getOrNull(rq.correctIndex)?.get(language).orEmpty()}\n${rq.explanation.get(language)}",
                                                                    if (rq.isAiGenerated) ContentProvenance.AI_PRACTICE else ContentProvenance.SAMPLE_PRACTICE
                                                                )
                                                            }
                                                        ) {
                                                            Icon(
                                                                if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                                contentDescription = "Save for revision",
                                                                tint = if (isSaved) ElectricViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    if (picked != null && !ok) {
                                                        Text(
                                                            text = "${tr(language, "Your Answer:", "आपका उत्तर:")} ${rq.options.getOrNull(picked)?.get(language).orEmpty()}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = CoralError
                                                        )
                                                    } else if (picked == null) {
                                                        Text(
                                                            text = tr(language, "Not Answered", "उत्तर नहीं दिया"),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                            color = CoralError
                                                        )
                                                    }
                                                    Text(
                                                        text = "${tr(language, "Correct Answer:", "सही उत्तर:")} ${rq.options.getOrNull(rq.correctIndex)?.get(language).orEmpty()}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = EmeraldSuccess
                                                    )
                                                    Text(
                                                        rq.explanation.get(language),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val q = session.questions.getOrNull(session.currentIndex)
                            if (q != null) {
                                val isSaved = q.id in savedQuestionSourceIds
                                val answeredCount = session.answers.size
                                val totalQ = session.questions.size
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    // Top Row: Subject Badge + Question Counter + Timer Pill + Save
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                            ContentBadgePill("Q ${session.currentIndex + 1} / $totalQ")
                                            if (session.negativeMarkPerWrong > 0.0) {
                                                ContentBadgePill("−${session.negativeMarkPerWrong}/wrong", isSample = true)
                                            }
                                            if (q.isAiGenerated) ContentBadgePill("AI Practice", isAi = true)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (session.timedMode) {
                                                val mins = session.remainingSeconds / 60
                                                val secs = session.remainingSeconds % 60
                                                val timerColor = when {
                                                    session.remainingSeconds < 20 -> CoralError
                                                    session.remainingSeconds < 60 -> AmberStreak
                                                    else -> ElectricViolet
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = timerColor.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, timerColor.copy(alpha = 0.35f))
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = timerColor, modifier = Modifier.size(15.dp))
                                                        Text(
                                                            text = String.format("%02d:%02d", mins, secs),
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontFeatureSettings = "tnum"
                                                            ),
                                                            color = timerColor
                                                        )
                                                    }
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    onToggleSaveQuestion(
                                                        q.id,
                                                        q.subject.get(language),
                                                        q.prompt.get(language),
                                                        "${tr(language, "Correct:", "सही:")} ${q.options.getOrNull(q.correctIndex)?.get(language).orEmpty()}\n${q.explanation.get(language)}",
                                                        if (q.isAiGenerated) ContentProvenance.AI_PRACTICE else ContentProvenance.SAMPLE_PRACTICE
                                                    )
                                                },
                                                modifier = Modifier.testTag("quiz_save_q_btn")
                                            ) {
                                                Icon(
                                                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                    contentDescription = "Save question",
                                                    tint = if (isSaved) ElectricViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { answeredCount.toFloat() / totalQ.coerceAtLeast(1) },
                                        color = RoyalIndigo,
                                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                                    )

                                    // Question Navigation Palette (Exam Mode: Current / Answered / Unanswered)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        session.questions.forEachIndexed { qIdx, _ ->
                                            val isCurrent = qIdx == session.currentIndex
                                            val isAnswered = session.answers.containsKey(qIdx)
                                            val bgColor = when {
                                                isCurrent -> RoyalIndigo
                                                isAnswered -> ElectricViolet.copy(alpha = 0.20f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                            val fgColor = when {
                                                isCurrent -> PureWhite
                                                isAnswered -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(bgColor)
                                                    .clickable { onJumpToQuestion(qIdx) }
                                                    .testTag("quiz_palette_$qIdx")
                                            ) {
                                                Text(
                                                    text = "${qIdx + 1}",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = fgColor
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = q.prompt.get(language),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Option Cards (Editable Exam Mode highlight — no premature reveal!)
                                    val chosenForCurrent = session.answers[session.currentIndex]
                                    q.options.forEachIndexed { idx, opt ->
                                        val isPicked = chosenForCurrent == idx
                                        val bg = if (isPicked) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        }
                                        val borderColor = if (isPicked) RoyalIndigo else MaterialTheme.colorScheme.outline
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = bg,
                                            border = BorderStroke(if (isPicked) 2.dp else 1.dp, borderColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 5.dp)
                                                .heightIn(min = 52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectOption(idx) }
                                                .testTag("quiz_option_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPicked) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (isPicked) RoyalIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = opt.get(language),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    // Exam Mode Controls: Previous / Next / Submit Test
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = onPreviousQuestion,
                                            enabled = session.currentIndex > 0,
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("quiz_prev_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr(language, "Prev", "पिछला"))
                                        }
                                        if (session.currentIndex + 1 < totalQ) {
                                            Button(
                                                onClick = onNextQuestion,
                                                colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = PureWhite),
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("quiz_next_btn")
                                            ) {
                                                Text(tr(language, "Next", "अगला"))
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                            }
                                        } else {
                                            Button(
                                                onClick = { showSubmitConfirm = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("quiz_submit_btn")
                                            ) {
                                                Text(tr(language, "Submit Test", "टेस्ट जमा करें"))
                                            }
                                        }
                                    }
                                    if (session.currentIndex + 1 < totalQ) {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { showSubmitConfirm = true },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("quiz_submit_early_btn")
                                        ) {
                                            Text(
                                                tr(
                                                    language,
                                                    "Submit Test ($answeredCount/$totalQ answered)",
                                                    "टेस्ट जमा करें ($answeredCount/$totalQ हल)"
                                                ),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // AI Personalized Test & Retry Wrong
                    item {
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                            Text(tr(language, "AI Personalized Practice Test", "AI व्यक्तिगत अभ्यास टेस्ट"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = aiTopic,
                                onValueChange = { aiTopic = it },
                                label = { Text(tr(language, "Topic (leave blank for weakest topic)", "विषय (खाली छोड़ने पर कमज़ोर विषय)")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onGenerateAiQuiz(aiTopic) },
                                    enabled = isOnline && !aiQuizLoading,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("generate_ai_quiz_btn")
                                ) {
                                    if (aiQuizLoading) {
                                        CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    } else {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(tr(language, "Generate AI Test", "AI टेस्ट बनाएँ"))
                                    }
                                }
                                if (incorrectCount > 0) {
                                    OutlinedButton(onClick = onRetryIncorrect, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text(tr(language, "Retry ($incorrectCount)", "दोहराएँ ($incorrectCount)"))
                                    }
                                }
                            }
                        }
                    }

                    // AI Model Paper Generator (Practice Only + PDF export)
                    item {
                        var mpSubject by remember { mutableStateOf("Science") }
                        var mpMarks by remember { mutableIntStateOf(80) }
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Description, contentDescription = null, tint = BrandPurple)
                                Text(
                                    tri(language, "AI Model Paper Generator", "AI मॉडल पेपर जनरेटर", "AI Model Paper Generator"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                ContentBadgePill("AI Practice", isAi = true)
                            }
                            Text(
                                tri(
                                    language,
                                    "Practice-only blueprint paper for Class $selectedClass (${LocalizedStrings.boardLabel(selectedBoard, language)}). Not an official exam paper.",
                                    "कक्षा $selectedClass के लिए केवल अभ्यास मॉडल पेपर। यह आधिकारिक परीक्षा पत्र नहीं है।",
                                    "Class $selectedClass ke liye AI practice model paper (official exam paper nahi hai)."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = mpSubject,
                                onValueChange = { mpSubject = it },
                                label = { Text(tr(language, "Subject", "विषय")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("model_paper_subject_input")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(40, 60, 80).forEach { m ->
                                    FilterChip(
                                        selected = mpMarks == m,
                                        onClick = { mpMarks = m },
                                        label = { Text("$m Marks") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            if (modelPaperState is AiTaskState.Error) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ErrorStateBanner(message = modelPaperState.message)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onGenerateModelPaper(selectedBoard, selectedClass, mpSubject, mpMarks) },
                                enabled = isOnline && mpSubject.isNotBlank() && modelPaperState !is AiTaskState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generate_model_paper_btn")
                            ) {
                                if (modelPaperState is AiTaskState.Loading) {
                                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(language, "Generate Practice Paper", "अभ्यास पेपर बनाएँ"))
                                }
                            }
                            if (savedModelPapers.isNotEmpty()) {
                                val paper = latestModelPaper ?: savedModelPapers.first()
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    savedModelPapers.forEach { p ->
                                        FilterChip(
                                            selected = p.id == paper.id,
                                            onClick = { onSelectModelPaper(p) },
                                            label = { Text(p.subject.take(16)) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(paper.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                                            IconButton(onClick = { onDeleteModelPaper(paper.id) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete model paper", tint = CoralError)
                                            }
                                        }
                                        Text("${paper.totalMarks} Marks • ${paper.durationMinutes} Min • AI Practice", style = MaterialTheme.typography.labelSmall, color = BrandPurple)
                                        paper.sections.forEach { sec ->
                                            Text("${sec.sectionTitle} (${sec.marksEach}m each)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                            sec.questions.forEachIndexed { qi, qt ->
                                                Text("${qi + 1}. $qt", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val body = buildString {
                                                    appendLine("${paper.title} (${paper.totalMarks} Marks | ${paper.durationMinutes} Min)")
                                                    appendLine("Note: AI-generated practice paper — NOT an official board paper.")
                                                    appendLine()
                                                    paper.sections.forEach { s ->
                                                        appendLine("${s.sectionTitle} — ${s.marksEach} marks each")
                                                        s.questions.forEachIndexed { idx, q -> appendLine("${idx + 1}. $q") }
                                                        appendLine()
                                                    }
                                                }
                                                PdfExporter.exportAndShareNotePdf(context, paper.title, "Class ${paper.classLevel} • ${paper.subject} • AI Practice", body)
                                            },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("export_model_paper_pdf_btn")
                                        ) {
                                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(tr(language, "Export Paper PDF", "पेपर PDF एक्सपोर्ट करें"))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Automatic Descriptive Answer Evaluator
                    item {
                        var descQ by remember { mutableStateOf("") }
                        var descA by remember { mutableStateOf("") }
                        var descMarks by remember { mutableIntStateOf(5) }
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = BrandBlue)
                                Text(
                                    tri(language, "AI Descriptive Answer Checker", "AI वर्णनात्मक उत्तर जाँचकर्ता", "AI Answer Checker"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = descQ,
                                onValueChange = { descQ = it },
                                label = { Text(tr(language, "Question", "प्रश्न")) },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth().testTag("desc_eval_q_input")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = descA,
                                onValueChange = { descA = it },
                                label = { Text(tr(language, "Write your answer", "अपना उत्तर लिखें")) },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("desc_eval_a_input")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 5, 10).forEach { m ->
                                    FilterChip(
                                        selected = descMarks == m,
                                        onClick = { descMarks = m },
                                        label = { Text("$m Marks") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            if (descriptiveEvalState is AiTaskState.Error) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ErrorStateBanner(message = descriptiveEvalState.message)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onEvaluateDescriptive(descQ, descA, descMarks) },
                                enabled = isOnline && descQ.isNotBlank() && descA.isNotBlank() && descriptiveEvalState !is AiTaskState.Loading,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("evaluate_descriptive_btn")
                            ) {
                                if (descriptiveEvalState is AiTaskState.Loading) {
                                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(tr(language, "Check My Answer", "मेरा उत्तर जाँचें"))
                                }
                            }
                            latestDescriptiveEval?.let { eval ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Estimated Score: ${eval.score} / ${eval.maxMarks}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrandBlue
                                        )
                                        if (eval.feedbackSummary.isNotBlank()) {
                                            Text(eval.feedbackSummary, style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (eval.strengths.isNotEmpty()) {
                                            Text("Strengths:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldSuccess)
                                            eval.strengths.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        }
                                        if (eval.mistakesToFix.isNotEmpty()) {
                                            Text("Fix Next:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CoralError)
                                            eval.mistakesToFix.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                                        }
                                        if (eval.improvedModelAnswer.isNotBlank()) {
                                            Text("Model Answer:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                                            Text(eval.improvedModelAnswer, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Custom Admin Test Series (Original / Licensed)
                    if (customTestSeries.isNotEmpty()) {
                        item {
                            Text(
                                text = tr(language, "Original / Licensed Test Series", "मूल / लाइसेंस टेस्ट सीरीज़"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        items(customTestSeries, key = { it.id }) { series ->
                            SoftSectionCard(onClick = { onStartCustomSeries(series) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(series.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            "${series.category} • ${series.durationMinutes} min • ${series.sourceAttribution}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    ContentBadgePill(tr(language, "Start", "शुरू"))
                                }
                            }
                        }
                    }

                    // Weak Topic Analysis
                    if (weakTopics.isNotEmpty()) {
                        item {
                            SoftSectionCard {
                                Text(tr(language, "Weak Topic Analysis", "कमज़ोर विषय विश्लेषण"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(6.dp))
                                weakTopics.values.sortedBy { it.accuracyPercent }.take(5).forEach { w ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(w.subject, style = MaterialTheme.typography.bodySmall)
                                        Text("${w.accuracyPercent}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (w.accuracyPercent < 60) CoralError else EmeraldSuccess)
                                    }
                                }
                            }
                        }
                    }

                    // Recent History
                    if (recentAttempts.isNotEmpty()) {
                        item { Text(tr(language, "Recent Test History", "हाल का टेस्ट इतिहास"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)) }
                        items(recentAttempts.take(5), key = { it.id }) { a ->
                            SoftSectionCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${a.track} • ${a.dateKey}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                    Text("${a.score}/${a.totalQuestions} (${a.accuracyPercent}%)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BrandBlue)
                                }
                            }
                        }
                    }
                }
            } else {
                // Smart Study Planner Tab
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(onClick = onOpenTimetable, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(language, "Open Full Editable Weekly Timetable", "साप्ताहिक टाइमटेबल खोलें"))
                        }
                    }

                    item {
                        var gTitle by remember { mutableStateOf("") }
                        var gDate by remember { mutableStateOf("2027-02-15") }
                        var gMinutes by remember { mutableStateOf("120") }
                        var gSubj by remember { mutableStateOf("Mathematics") }

                        SoftSectionCard {
                            Text(tr(language, "Add Exam Date Goal", "परीक्षा लक्ष्य तिथि जोड़ें"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = gTitle, onValueChange = { gTitle = it }, label = { Text(tr(language, "Exam / Goal Name", "परीक्षा नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = gDate, onValueChange = { gDate = it }, label = { Text("YYYY-MM-DD") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = gMinutes, onValueChange = { gMinutes = it }, label = { Text(tr(language, "Min/Day", "मिनट/दिन")) }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = gSubj, onValueChange = { gSubj = it }, label = { Text(tr(language, "Priority Subject", "प्राथमिक विषय")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (gTitle.isNotBlank()) {
                                        onSaveExamGoal(gTitle, gDate, gMinutes.toIntOrNull() ?: 120, gSubj)
                                        gTitle = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text(tr(language, "Save Exam Goal", "लक्ष्य सहेजें")) }
                        }
                    }

                    items(examGoals, key = { it.id }) { goal ->
                        SoftSectionCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${goal.targetDateIso} • ${goal.dailyTargetMinutes} min/day • ${goal.prioritySubject}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteExamGoal(goal.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = CoralError)
                                }
                            }
                        }
                    }

                    item {
                        SoftSectionCard {
                            Text(tr(language, "AI Study Plan Suggestion", "AI अध्ययन योजना सुझाव"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onGenerateAiStudySuggestion,
                                enabled = isOnline && aiStudySuggestion !is AiTaskState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                if (aiStudySuggestion is AiTaskState.Loading) {
                                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(language, "Get 7-Day AI Revision Plan", "7-दिवसीय AI योजना बनाएँ"))
                                }
                            }
                            if (aiStudySuggestion is AiTaskState.Success) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(aiStudySuggestion.text, style = MaterialTheme.typography.bodySmall)
                            }
                            if (aiStudySuggestion is AiTaskState.Error) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ErrorStateBanner(message = aiStudySuggestion.message)
                            }
                        }
                    }
                }
            }
        }
    }
}
