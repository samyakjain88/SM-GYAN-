package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.EducationalCatalog
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.QuizAttempt
import com.example.data.SolvedDoubt
import com.example.data.TimetableSlot
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.TealAccent

@Composable
fun ProgressScreen(
    displayName: String,
    email: String,
    language: AppLanguage,
    streakCount: Int,
    chapterProgress: List<ChapterProgress>,
    quizAttempts: List<QuizAttempt>,
    timetableSlots: List<TimetableSlot>,
    solvedDoubts: List<SolvedDoubt>,
    onToggleLanguage: () -> Unit,
    onOpenTimetable: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalChapters = EducationalCatalog.chapters.size.coerceAtLeast(1)
    val completedChapters = chapterProgress.count { it.completed }
    val bookmarkedCount = chapterProgress.count { it.bookmarked }
    val overallFraction = completedChapters.toFloat() / totalChapters.toFloat()
    val overallPercent = (overallFraction * 100f).toInt()
    val progressMap = chapterProgress.associateBy { it.chapterId }

    val avgAccuracy = if (quizAttempts.isNotEmpty()) {
        quizAttempts.map { it.accuracyPercent.toInt() }.average().toInt()
    } else {
        0
    }
    val timetableDone = timetableSlots.count { it.completed }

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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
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
                            text = tr(language, "Student Progress", "विद्यार्थी प्रगति"),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "$displayName • $email",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            // Mastery Ring Card
            item {
                SoftSectionCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(110.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = SoftBlueTint,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = BrandBlue,
                                    startAngle = -90f,
                                    sweepAngle = 360f * overallFraction.coerceIn(0f, 1f),
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$overallPercent%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = DeepNavy
                                )
                                Text(
                                    text = tr(language, "Mastery", "पूर्णता"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr(language, "Overall Study Progress", "कुल अध्ययन प्रगति"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = tr(
                                    language,
                                    "$completedChapters of $totalChapters chapters completed",
                                    "$totalChapters में से $completedChapters अध्याय पूर्ण"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = AmberContainer
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = AmberStreak, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = tr(language, "$streakCount-day streak", "$streakCount दिन की स्ट्रीक"),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 KPI Stats Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniCard(
                            icon = Icons.Rounded.EmojiEvents,
                            label = tr(language, "Quiz Avg", "क्विज़ औसत"),
                            value = "$avgAccuracy%",
                            tint = BrandBlue,
                            bg = SoftBlueTint,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            icon = Icons.Rounded.Bookmark,
                            label = tr(language, "Bookmarks", "बुकमार्क"),
                            value = "$bookmarkedCount",
                            tint = AmberStreak,
                            bg = AmberContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniCard(
                            icon = Icons.Rounded.CalendarMonth,
                            label = tr(language, "Slots Done", "सत्र पूर्ण"),
                            value = "$timetableDone/${timetableSlots.size}",
                            tint = EmeraldSuccess,
                            bg = EmeraldContainer,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            icon = Icons.Rounded.PhotoCamera,
                            label = tr(language, "Saved Doubts", "सहेजे हल"),
                            value = "${solvedDoubts.size}",
                            tint = TealAccent,
                            bg = Color(0xFFE0F7FA),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Track Breakdown
            item {
                SoftSectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = tr(language, "Progress by Track", "ट्रैक अनुसार प्रगति"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        listOf(
                            Triple(MainTrack.SCHOOL, BrandBlue, SoftBlueTint),
                            Triple(MainTrack.MP_BOARD, IndigoAccent, Color(0xFFE8EAF6)),
                            Triple(MainTrack.GOVT, TealAccent, Color(0xFFE0F7FA))
                        ).forEach { (track, color, bg) ->
                            val trackChapters = EducationalCatalog.chapters.filter { it.track == track }
                            val done = trackChapters.count { progressMap[it.id]?.completed == true }
                            val fraction = if (trackChapters.isNotEmpty()) done.toFloat() / trackChapters.size else 0f
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = LocalizedStrings.trackLabel(track, language),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = "$done / ${trackChapters.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    color = color,
                                    trackColor = bg,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Quiz Accuracy Bar Chart (Compose Canvas)
            if (quizAttempts.isNotEmpty()) {
                item {
                    val chartItems = quizAttempts.take(7).reversed()
                    SoftSectionCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = tr(language, "Recent Quiz Accuracy", "हालिया क्विज़ सटीकता"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            ) {
                                val count = chartItems.size.coerceAtLeast(1)
                                val slotWidth = size.width / count
                                val barWidth = (slotWidth * 0.56f).coerceAtMost(48.dp.toPx())
                                val maxBarHeight = size.height - 16.dp.toPx()

                                chartItems.forEachIndexed { idx, attempt ->
                                    val ratio = (attempt.accuracyPercent.toFloat() / 100f).coerceIn(0.06f, 1f)
                                    val barHeight = maxBarHeight * ratio
                                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                    val top = size.height - barHeight
                                    drawRoundRect(
                                        color = SoftBlueTint,
                                        topLeft = Offset(left, 8.dp.toPx()),
                                        size = Size(barWidth, maxBarHeight),
                                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = if (attempt.accuracyPercent >= 70) EmeraldSuccess else BrandBlue,
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Milestones + Timetable Shortcut + Sign Out
            item {
                SoftSectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(language, "Study Milestones", "अध्ययन उपलब्धियाँ"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        MilestoneRow(
                            unlocked = completedChapters >= 1,
                            title = tr(language, "First Chapter Finished", "पहला अध्याय पूर्ण")
                        )
                        MilestoneRow(
                            unlocked = quizAttempts.isNotEmpty(),
                            title = tr(language, "Daily Quiz Starter", "दैनिक क्विज़ शुरुआत")
                        )
                        MilestoneRow(
                            unlocked = streakCount >= 3,
                            title = tr(language, "3-Day Consistency Streak", "3-दिन की निरंतरता")
                        )
                        MilestoneRow(
                            unlocked = solvedDoubts.isNotEmpty(),
                            title = tr(language, "AI Doubt Solver Explorer", "AI डाउट हल अन्वेषक")
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenTimetable,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(language, "Open Study Timetable", "अध्ययन टाइमटेबल खोलें"))
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(language, "Sign Out", "साइन आउट"))
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    SoftSectionCard(modifier = modifier) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg)
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MilestoneRow(unlocked: Boolean, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (unlocked) EmeraldSuccess else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
