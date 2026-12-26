package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ExamGoal
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.WeakTopicStat
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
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

@Composable
fun QuizScreen(
    language: AppLanguage,
    isOnline: Boolean,
    session: QuizSessionState,
    recentAttempts: List<QuizAttempt>,
    weakTopics: Map<String, WeakTopicStat>,
    incorrectCount: Int,
    aiQuizLoading: Boolean,
    examGoals: List<ExamGoal>,
    aiStudySuggestion: AiTaskState,
    onToggleLanguage: () -> Unit,
    onSelectFilter: (QuizFilter, Boolean) -> Unit,
    onRetryIncorrect: () -> Unit,
    onGenerateAiQuiz: (String) -> Unit,
    onTickTimer: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    onOpenTimetable: () -> Unit,
    onSaveExamGoal: (String, String, Int, String) -> Unit,
    onDeleteExamGoal: (String) -> Unit,
    onGenerateAiStudySuggestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    var topTab by remember { mutableIntStateOf(0) } // 0 = Mock Tests, 1 = Smart Planner
    var timedToggle by remember { mutableStateOf(session.timedMode) }
    var aiTopic by remember { mutableStateOf("") }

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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Filters + Timed toggle
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuizFilter.entries.forEach { f ->
                                    FilterChip(
                                        selected = session.filter == f && session.titleOverride == null,
                                        onClick = { onSelectFilter(f, timedToggle) },
                                        label = { Text(LocalizedStrings.quizFilterLabel(f, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(18.dp))
                                    Text(tr(language, "Timed Mock Mode", "टाइम्ड मॉक मोड"), style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = timedToggle,
                                    onCheckedChange = {
                                        timedToggle = it
                                        onSelectFilter(session.filter, it)
                                    }
                                )
                            }
                        }
                    }

                    // Active Quiz / Completed Summary
                    item {
                        if (session.completed) {
                            val total = session.questions.size.coerceAtLeast(1)
                            val pct = ((session.score * 100f) / total).toInt()
                            SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("${session.score} / $total ($pct%)", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = BrandBlue)
                                    session.updatedStreak?.let { s ->
                                        Text(tr(language, "Streak updated: $s day(s)!", "स्ट्रीक अपडेट: $s दिन!"), style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(onClick = onRestart, modifier = Modifier.heightIn(min = 48.dp)) {
                                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(tr(language, "Restart", "पुनः प्रयास"))
                                        }
                                        if (incorrectCount > 0) {
                                            OutlinedButton(onClick = onRetryIncorrect, modifier = Modifier.heightIn(min = 48.dp)) {
                                                Text(tr(language, "Retry Wrong ($incorrectCount)", "गलत प्रश्न ($incorrectCount)"))
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val q = session.questions.getOrNull(session.currentIndex)
                            if (q != null) {
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ContentBadgePill(session.titleOverride ?: q.subject.get(language))
                                            if (q.isAiGenerated) ContentBadgePill("AI", isAi = true)
                                        }
                                        if (session.timedMode) {
                                            val mins = session.remainingSeconds / 60
                                            val secs = session.remainingSeconds % 60
                                            Text(
                                                text = String.format("%02d:%02d", mins, secs),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (session.remainingSeconds < 30) CoralError else BrandPurple
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { (session.currentIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1) },
                                        color = BrandBlue,
                                        trackColor = SoftBlueTint,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Q${session.currentIndex + 1}/${session.questions.size}: ${q.prompt.get(language)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    q.options.forEachIndexed { idx, opt ->
                                        val isPicked = session.selectedOption == idx
                                        val isCorrect = idx == q.correctIndex
                                        val answered = session.selectedOption != null
                                        val bg = when {
                                            answered && isCorrect -> EmeraldContainer
                                            answered && isPicked && !isCorrect -> CoralContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (answered && isCorrect) EmeraldSuccess else MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .heightIn(min = 48.dp)
                                                .clickable(enabled = !answered) { onSelectOption(idx) }
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(opt.get(language), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                                if (answered && isCorrect) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                                if (answered && isPicked && !isCorrect) Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CoralError, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    if (session.selectedOption != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                            Text(tr(language, "Explanation", "व्याख्या"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                                            Text(q.explanation.get(language), style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(onClick = onNextQuestion, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                            Text(
                                                if (session.currentIndex + 1 == session.questions.size) tr(language, "Finish Test", "टेस्ट समाप्त करें")
                                                else tr(language, "Next Question →", "अगला प्रश्न →")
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
                    contentPadding = PaddingValues(16.dp),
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
