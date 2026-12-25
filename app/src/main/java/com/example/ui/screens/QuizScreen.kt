package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.ui.components.InfoChipPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint
import com.example.viewmodel.QuizSessionState

@Composable
fun QuizScreen(
    language: AppLanguage,
    session: QuizSessionState,
    recentAttempts: List<QuizAttempt>,
    onToggleLanguage: () -> Unit,
    onSelectFilter: (QuizFilter) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Daily Quiz", "दैनिक क्विज़"),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = tr(language, "Instant explanations & streak tracking", "तुरंत व्याख्या और स्ट्रीक ट्रैकिंग"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            // Track Filters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuizFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = session.filter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(LocalizedStrings.quizFilterLabel(filter, language)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            if (session.completed) {
                item {
                    val total = session.questions.size.coerceAtLeast(1)
                    val pct = (session.score * 100) / total
                    SoftSectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(if (pct >= 60) EmeraldContainer else SoftBlueTint)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Quiz complete",
                                    tint = if (pct >= 60) EmeraldSuccess else BrandBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Text(
                                text = tr(language, "Quiz Complete!", "क्विज़ पूर्ण हुआ!"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = DeepNavy
                            )
                            Text(
                                text = "${session.score} / $total  ($pct%)",
                                style = MaterialTheme.typography.displayLarge,
                                color = BrandBlue
                            )
                            session.updatedStreak?.let { streak ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = AmberContainer
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, null, tint = AmberStreak, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = tr(language, "Streak: $streak days", "स्ट्रीक: $streak दिन"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF92400E)
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = onRestart,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("quiz_restart_button")
                            ) {
                                Icon(Icons.Rounded.Replay, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr(language, "Practice Again", "फिर से अभ्यास करें"))
                            }
                        }
                    }
                }
            } else {
                val question = session.questions.getOrNull(session.currentIndex)
                if (question != null) {
                    val total = session.questions.size
                    val progress = (session.currentIndex + 1).toFloat() / total.toFloat()

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tr(
                                        language,
                                        "Question ${session.currentIndex + 1} of $total",
                                        "प्रश्न ${session.currentIndex + 1} / $total"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandBlue
                                )
                                Text(
                                    text = tr(language, "Score: ${session.score}", "अंक: ${session.score}"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = BrandBlue,
                                trackColor = SoftBlueTint,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }

                    item {
                        SoftSectionCard {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                InfoChipPill(text = question.subject.get(language))
                                Text(
                                    text = question.prompt.get(language),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )

                                question.options.forEachIndexed { idx, opt ->
                                    val selected = session.selectedOption == idx
                                    val isAnswered = session.selectedOption != null
                                    val isCorrect = idx == question.correctIndex

                                    val bg = when {
                                        isAnswered && isCorrect -> EmeraldContainer
                                        isAnswered && selected && !isCorrect -> CoralContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                    val border = when {
                                        isAnswered && isCorrect -> EmeraldSuccess
                                        isAnswered && selected && !isCorrect -> CoralError
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                    val labelColor = when {
                                        isAnswered && isCorrect -> EmeraldSuccess
                                        isAnswered && selected && !isCorrect -> CoralError
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(1.2.dp, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isAnswered) { onSelectOption(idx) }
                                            .testTag("quiz_option_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = labelColor
                                            )
                                            Text(
                                                text = opt.get(language),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = labelColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isAnswered && isCorrect) {
                                                Icon(Icons.Rounded.CheckCircle, "Correct", tint = EmeraldSuccess)
                                            } else if (isAnswered && selected) {
                                                Icon(Icons.Rounded.ErrorOutline, "Incorrect", tint = CoralError)
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = session.selectedOption != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = SoftBlueTint,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = tr(language, "Explanation", "व्याख्या"),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = BrandBlue
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = question.explanation.get(language),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = DeepNavy
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = onNextQuestion,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 52.dp)
                                                .testTag("quiz_next_button")
                                        ) {
                                            val isLast = session.currentIndex + 1 >= total
                                            Text(
                                                if (isLast) tr(language, "Finish & Save Score", "समाप्त करें व अंक सहेजें")
                                                else tr(language, "Next Question", "अगला प्रश्न")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (recentAttempts.isNotEmpty()) {
                item {
                    Text(
                        text = tr(language, "Recent Quiz Scores", "हाल के क्विज़ परिणाम"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                items(recentAttempts.take(5), key = { it.id.ifBlank { "${it.dateKey}_${it.score}_${it.createdAt}" } }) { attempt ->
                    SoftSectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = attempt.track.replace("_", " "),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${attempt.dateKey} • ${attempt.score}/${attempt.totalQuestions}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            InfoChipPill(
                                text = "${attempt.accuracyPercent}%",
                                containerColor = if (attempt.accuracyPercent >= 70) EmeraldContainer else SoftBlueTint,
                                contentColor = if (attempt.accuracyPercent >= 70) EmeraldSuccess else BrandBlue
                            )
                        }
                    }
                }
            }
        }
    }
}
