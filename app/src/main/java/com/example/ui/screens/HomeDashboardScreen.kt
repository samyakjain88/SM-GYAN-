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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.EducationalCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.TimetableSlot
import com.example.ui.components.BrandAsyncImage
import com.example.ui.components.InfoChipPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.SoftSectionCard
import com.example.ui.components.StreakBadge
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    displayName: String,
    language: AppLanguage,
    streakCount: Int,
    chapterProgress: List<ChapterProgress>,
    timetableSlots: List<TimetableSlot>,
    onToggleLanguage: () -> Unit,
    onOpenTrack: (MainTrack) -> Unit,
    onOpenGovtCategory: (GovtExamCategory) -> Unit,
    onOpenAiTeacher: () -> Unit,
    onOpenPhotoSolver: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenPapers: () -> Unit,
    onOpenTimetable: () -> Unit,
    onToggleSlotDone: (TimetableSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstName = displayName.substringBefore(" ").ifBlank {
        tr(language, "Student", "विद्यार्थी")
    }
    val progressMap = chapterProgress.associateBy { it.chapterId }
    val totalCompleted = chapterProgress.count { it.completed }
    val totalChapters = EducationalCatalog.chapters.size.coerceAtLeast(1)

    val calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    val todayIdx = when (calDay) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }
    val todaysSlots = timetableSlots.filter { it.dayOfWeek.toInt() == todayIdx }.take(3)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SM GYAN",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = tr(language, "Hello, $firstName", "नमस्ते, $firstName"),
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StreakBadge(streakCount = streakCount)
                        LanguageTogglePill(
                            language = language,
                            onToggle = onToggleLanguage
                        )
                    }
                }
            }

            // Hero Banner with AI Teacher & Photo Question Solver
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BrandBlueDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 178.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        BrandAsyncImage(
                            resId = R.drawable.img_hero_study,
                            contentDescription = "SM GYAN study banner",
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            DeepNavy.copy(alpha = 0.92f),
                                            BrandBlueDark.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InfoChipPill(
                                text = tr(language, "AI Study Assistant", "AI अध्ययन सहायक"),
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = PureWhite
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Snap a question or\nask your AI Teacher",
                                    "फ़ोटो खींचें या अपने\nAI गुरु से तुरंत पूछें"
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                ),
                                modifier = Modifier.fillMaxWidth(0.75f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onOpenPhotoSolver,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PureWhite,
                                        contentColor = BrandBlueDark
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_photo_solver_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr(language, "Photo Solve", "फ़ोटो हल"),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onOpenAiTeacher)
                                        .testTag("home_ai_teacher_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr(language, "AI Teacher", "AI गुरु"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Three Core Study Tracks
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeadingRow(
                        title = tr(language, "Your Study Tracks", "आपके मुख्य अध्ययन ट्रैक"),
                        actionLabel = "$totalCompleted/$totalChapters",
                        onAction = { onOpenTrack(MainTrack.SCHOOL) }
                    )

                    val schoolChapters = EducationalCatalog.chapters.filter { it.track == MainTrack.SCHOOL }
                    val schoolDone = schoolChapters.count { progressMap[it.id]?.completed == true }
                    val mpChapters = EducationalCatalog.chapters.filter { it.track == MainTrack.MP_BOARD }
                    val mpDone = mpChapters.count { progressMap[it.id]?.completed == true }
                    val govtChapters = EducationalCatalog.chapters.filter { it.track == MainTrack.GOVT }
                    val govtDone = govtChapters.count { progressMap[it.id]?.completed == true }

                    TrackDashboardCard(
                        icon = Icons.Rounded.School,
                        iconBg = SoftBlueTint,
                        iconTint = BrandBlue,
                        title = LocalizedStrings.trackLabel(MainTrack.SCHOOL, language),
                        subtitle = tr(language, "Classes 9, 10, 11 & 12 • Chapter Notes", "कक्षा 9, 10, 11 व 12 • अध्याय नोट्स"),
                        done = schoolDone,
                        total = schoolChapters.size,
                        tag = "track_card_school",
                        onClick = { onOpenTrack(MainTrack.SCHOOL) }
                    )
                    TrackDashboardCard(
                        icon = Icons.Rounded.MenuBook,
                        iconBg = IndigoContainer,
                        iconTint = IndigoAccent,
                        title = LocalizedStrings.trackLabel(MainTrack.MP_BOARD, language),
                        subtitle = tr(language, "Class 10 & 12 Blueprint, Model & PYQs", "कक्षा 10 व 12 ब्लूप्रिंट, मॉडल एवं पुराने पेपर"),
                        done = mpDone,
                        total = mpChapters.size,
                        tag = "track_card_mp_board",
                        onClick = { onOpenTrack(MainTrack.MP_BOARD) }
                    )
                    TrackDashboardCard(
                        icon = Icons.Rounded.AccountBalance,
                        iconBg = TealContainer,
                        iconTint = TealAccent,
                        title = LocalizedStrings.trackLabel(MainTrack.GOVT, language),
                        subtitle = tr(language, "SSC, Railway, Police, Patwari & Banking", "एसएससी, रेलवे, पुलिस, पटवारी एवं बैंकिंग"),
                        done = govtDone,
                        total = govtChapters.size,
                        tag = "track_card_govt",
                        onClick = { onOpenTrack(MainTrack.GOVT) }
                    )
                }
            }

            // Government Exam Categories Quick Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Government Exam Categories", "सरकारी परीक्षा श्रेणियाँ"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GovtExamCategory.entries.forEach { category ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenGovtCategory(category) }
                                    .testTag("home_govt_${category.id.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(BrandBlue)
                                    )
                                    Text(
                                        text = LocalizedStrings.govtExamLabel(category, language),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tools Grid: Daily Quiz & PYQ Papers & Timetable
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Quiz,
                        title = tr(language, "Daily Quiz", "दैनिक क्विज़"),
                        subtitle = tr(language, "Test & build streak", "अभ्यास व स्ट्रीक बढ़ाएँ"),
                        accent = BrandBlue,
                        accentBg = SoftBlueTint,
                        onClick = onOpenQuiz,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_daily_quiz_card")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Description,
                        title = tr(language, "PYQ Papers", "पुराने पेपर"),
                        subtitle = tr(language, "Solved sets", "हल प्रश्नपत्र"),
                        accent = EmeraldSuccess,
                        accentBg = EmeraldContainer,
                        onClick = onOpenPapers,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_pyq_card")
                    )
                }
            }

            // Today's Study Timetable Preview
            item {
                SoftSectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SoftBlueTint)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = BrandBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = tr(language, "Today's Timetable", "आज का टाइमटेबल"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = LocalizedStrings.dayFull(todayIdx, language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenTimetable)
                                    .padding(horizontal = 8.dp)
                                    .testTag("home_open_timetable_button")
                            ) {
                                Text(
                                    text = tr(language, "Manage", "प्रबंधन"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandBlue
                                )
                            }
                        }

                        if (todaysSlots.isEmpty()) {
                            Text(
                                text = tr(
                                    language,
                                    "No study sessions scheduled for today. Tap Manage to plan your routine.",
                                    "आज के लिए कोई अध्ययन सत्र नहीं है। अपनी दिनचर्या बनाने के लिए प्रबंधन पर टैप करें।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            todaysSlots.forEach { slot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { onToggleSlotDone(slot) }) {
                                        Icon(
                                            imageVector = if (slot.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Toggle session completed",
                                            tint = if (slot.completed) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${slot.subject} • ${slot.startTime} – ${slot.endTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun TrackDashboardCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    done: Int,
    total: Int,
    tag: String,
    onClick: () -> Unit
) {
    val fraction = if (total > 0) done.toFloat() / total.toFloat() else 0f
    SoftSectionCard(
        onClick = onClick,
        modifier = Modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        color = iconTint,
                        trackColor = iconBg,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = "$done/$total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    accentBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SoftSectionCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
