package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BadgeItem
import com.example.data.ExamGoal
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.WeeklyProgressReport
import com.example.data.LocalizedStrings.tri
import com.example.ui.components.AnimatedWeeklyActivityChart
import com.example.ui.components.CircularMasteryRing
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.SkyBlueAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProgressScreen(
    snapshot: LocalWorkspaceSnapshot,
    language: AppLanguage,
    weeklyReport: WeeklyProgressReport,
    badges: List<BadgeItem>,
    recommendations: List<String>,
    countdown: Pair<ExamGoal, Int>?,
    onBack: (() -> Unit)? = null,
    onOpenAiTeacher: () -> Unit,
    onStartDailyQuiz: () -> Unit
) {
    if (onBack != null) BackHandler(onBack = onBack)
    val prefs = snapshot.preferences
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val level = (prefs.xpPoints / 250) + 1
    val xpIntoLevel = prefs.xpPoints % 250
    val completedChapters = snapshot.chapterProgress.count { it.completed }
    val weakList = snapshot.weakTopics.values.sortedBy { it.accuracyPercent }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tri(language, "My Progress & Analytics", "मेरी प्रगति एवं रिपोर्ट", "My Progress & Analytics"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("progress_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("my_progress_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero XP / Streak / Level card
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(RoyalIndigoDark, RoyalIndigo, ElectricViolet, SkyBlueAccent)),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = prefs.displayName,
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Class ${prefs.selectedClass} • Level $level • ${prefs.xpPoints} XP",
                                            color = Color.White.copy(alpha = 0.88f),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.18f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "${prefs.streakCount}d",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { xpIntoLevel / 250f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = Color(0xFFFFD166),
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                                Text(
                                    text = "$xpIntoLevel / 250 XP to Level ${level + 1}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                // 3 Circular Progress Indicators (Real Data Only)
                item {
                    val activeDaysPct = ((weeklyReport.activeDays * 100f) / 7f).toInt().coerceIn(0, 100)
                    val quizAccPct = weeklyReport.overallAccuracyPercent.coerceIn(0, 100)
                    val chapTarget = 20f
                    val chapRatio = (completedChapters / chapTarget).coerceIn(0f, 1f)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularMasteryRing(
                                progress = quizAccPct / 100f,
                                label = tri(language, "Accuracy", "सटीकता", "Accuracy"),
                                valueText = "$quizAccPct%",
                                size = 84.dp,
                                strokeWidth = 8.dp,
                                accentColor = RoyalIndigo,
                                secondaryColor = ElectricViolet
                            )
                            CircularMasteryRing(
                                progress = activeDaysPct / 100f,
                                label = tri(language, "Active Days", "सक्रिय दिन", "Active Days"),
                                valueText = "${weeklyReport.activeDays}/7",
                                size = 84.dp,
                                strokeWidth = 8.dp,
                                accentColor = SkyBlueAccent,
                                secondaryColor = EmeraldSuccess
                            )
                            CircularMasteryRing(
                                progress = chapRatio,
                                label = tri(language, "Chapters", "अध्याय", "Chapters"),
                                valueText = "$completedChapters",
                                size = 84.dp,
                                strokeWidth = 8.dp,
                                accentColor = ElectricViolet,
                                secondaryColor = AmberStreak
                            )
                        }
                    }
                }

                // Exam Countdown Card (if configured)
                if (countdown != null) {
                    val (goal, daysLeft) = countdown
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(secondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        tri(
                                            language,
                                            "Target: ${goal.targetDateIso} • ${goal.dailyTargetMinutes} min/day",
                                            "लक्ष्य: ${goal.targetDateIso} • ${goal.dailyTargetMinutes} मिनट/दिन",
                                            "Target: ${goal.targetDateIso} • ${goal.dailyTargetMinutes} min/day"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${daysLeft}d",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = secondary
                                )
                            }
                        }
                    }
                }

                // Real 7-Day Accuracy Chart (Compose Canvas)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = primary)
                                Text(
                                    tri(language, "7-Day Quiz Accuracy", "7-दिवसीय क्विज़ सटीकता", "7-Day Quiz Accuracy"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (weeklyReport.totalAttempts == 0) {
                                Text(
                                    tri(
                                        language,
                                        "No quiz attempts in the last 7 days yet. Take the Daily 5-Question Challenge to plot your real chart!",
                                        "पिछले 7 दिनों में कोई क्विज़ नहीं दिया गया है। अपना असली चार्ट देखने के लिए दैनिक 5-प्रश्न चैलेंज दें!",
                                        "Last 7 days me abhi koi quiz nahi diya gaya. Real chart dekhne ke liye Daily Challenge try karo!"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(onClick = onStartDailyQuiz, modifier = Modifier.testTag("progress_start_quiz_btn")) {
                                    Text(tri(language, "Start Daily Quiz", "दैनिक क्विज़ शुरू करें", "Daily Quiz Shuru Karo"))
                                }
                            } else {
                                AnimatedWeeklyActivityChart(
                                    labels = weeklyReport.days.map { it.shortLabel },
                                    percentages = weeklyReport.days.map { it.avgAccuracyPercent },
                                    modifier = Modifier.testTag("weekly_accuracy_chart")
                                )
                            }
                        }
                    }
                }

                // Subject-wise Strong & Weak Topic Mastery
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = secondary)
                                Text(
                                    tri(language, "Subject Mastery (Strong & Weak)", "विषय-वार प्रगति (मजबूत व कमज़ोर)", "Subject Mastery"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (weakList.isEmpty()) {
                                Text(
                                    tri(
                                        language,
                                        "Answer practice quizzes to unlock real subject accuracy insights.",
                                        "विषय-वार सटीकता देखने के लिए अभ्यास क्विज़ हल करें।",
                                        "Subject accuracy dekhne ke liye quizzes attempt karo."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                val strongTopics = weakList.filter { it.accuracyPercent >= 70 }.sortedByDescending { it.accuracyPercent }
                                val focusTopics = weakList.filter { it.accuracyPercent < 70 }.sortedBy { it.accuracyPercent }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ProgressStatChip(
                                        title = tri(language, "Strong", "मज़बूत", "Strong"),
                                        value = "${strongTopics.size}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProgressStatChip(
                                        title = tri(language, "Focus", "ध्यान दें", "Focus"),
                                        value = "${focusTopics.size}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ProgressStatChip(
                                        title = tri(language, "Completed", "पूर्ण अध्याय", "Completed"),
                                        value = "$completedChapters",
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (focusTopics.isNotEmpty()) {
                                    Text(
                                        tri(language, "Needs Practice (< 70%)", "अभ्यास आवश्यक (< 70%)", "Practice Needed (< 70%)"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    focusTopics.forEach { stat ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(stat.subject, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "${stat.accuracyPercent}% (${stat.correctCount}/${stat.totalAttempted})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (stat.accuracyPercent / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                                                color = MaterialTheme.colorScheme.error,
                                                trackColor = trackColor
                                            )
                                        }
                                    }
                                }

                                if (strongTopics.isNotEmpty()) {
                                    Text(
                                        tri(language, "Strong Topics (≥ 70%)", "मज़बूत विषय (≥ 70%)", "Strong Topics (≥ 70%)"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldSuccess
                                    )
                                    strongTopics.forEach { stat ->
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(stat.subject, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "${stat.accuracyPercent}% (${stat.correctCount}/${stat.totalAttempted})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = EmeraldSuccess
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { (stat.accuracyPercent / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                                                color = EmeraldSuccess,
                                                trackColor = trackColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Adaptive Recommendations
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = primary)
                                Text(
                                    tri(language, "Adaptive Next Steps", "स्मार्ट पढ़ाई सुझाव", "Adaptive Next Steps"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            recommendations.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(4.dp))
                            Button(onClick = onOpenAiTeacher, modifier = Modifier.testTag("progress_open_ai_btn")) {
                                Text(tri(language, "Practice with AI Teacher", "AI शिक्षक के साथ अभ्यास करें", "AI Teacher se Padho"))
                            }
                        }
                    }
                }

                // Achievement Badges
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706))
                                Text(
                                    tri(language, "Achievements", "उपलब्धियाँ", "Achievements"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            badges.forEach { badge ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (badge.unlocked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = if (badge.unlocked) Color(0xFFD97706) else MaterialTheme.colorScheme.outline
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(badge.title.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(badge.description.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(
                                            if (badge.unlocked) "✓" else "—",
                                            fontWeight = FontWeight.Bold,
                                            color = if (badge.unlocked) tertiary else MaterialTheme.colorScheme.outline
                                        )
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

@Composable
private fun ProgressStatChip(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
