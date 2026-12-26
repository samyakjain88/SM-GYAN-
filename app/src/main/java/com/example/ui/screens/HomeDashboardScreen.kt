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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.AdminAnnouncement
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.StudentPreferences
import com.example.data.TimetableSlot
import com.example.ui.components.BrandAsyncImage
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.SoftSectionCard
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.XpBadgeChip
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint

@Composable
fun HomeDashboardScreen(
    prefs: StudentPreferences,
    chapterProgress: List<ChapterProgress>,
    timetableSlots: List<TimetableSlot>,
    announcements: List<AdminAnnouncement>,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenTrack: (MainTrack) -> Unit,
    onOpenGovtCategory: (GovtExamCategory) -> Unit,
    onOpenChapter: (ChapterNote) -> Unit,
    onOpenAiTab: (AiStudioTab) -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenPapers: () -> Unit,
    onOpenTimetable: () -> Unit,
    onToggleSlotDone: (TimetableSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = prefs.language
    var searchQuery by remember { mutableStateOf("") }

    val totalChapters = ExtendedCatalog.allChaptersCombined.size.coerceAtLeast(1)
    val completedChapters = chapterProgress.count { it.completed }
    val searchResults = remember(searchQuery, lang) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else ExtendedCatalog.allChaptersCombined.filter { ch ->
            ch.title.en.lowercase().contains(q) ||
                ch.title.hi.lowercase().contains(q) ||
                ch.subject.en.lowercase().contains(q) ||
                ch.subject.hi.lowercase().contains(q) ||
                ch.summary.en.lowercase().contains(q)
        }.take(6)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Brand Bar + Theme + Language
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), modifier = Modifier.size(40.dp)) {
                            BrandAsyncImage(R.drawable.img_sm_gyan_logo, "SM GYAN logo", Modifier.fillMaxSize())
                        }
                        Column {
                            Text(
                                text = "SM GYAN",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(lang, "Learn Smart. Achieve More.", "स्मार्ट सीखें। अधिक हासिल करें।"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThemeToggleIconButton(darkMode = prefs.darkMode, onToggle = onToggleDarkMode)
                        LanguageTogglePill(language = lang, onToggle = onToggleLanguage)
                    }
                }
            }

            // Global Search Bar
            item {
                GlobalSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = tr(lang, "Search chapters, subjects, notes, exams…", "अध्याय, विषय, नोट्स या परीक्षा खोजें…")
                )
            }

            // Live Search Results
            if (searchQuery.isNotBlank()) {
                item {
                    SoftSectionCard {
                        if (searchResults.isEmpty()) {
                            Text(
                                text = tr(lang, "No matching chapters found. Try asking AI Teacher!", "कोई मेल खाता अध्याय नहीं मिला। AI गुरु से पूछें!"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            searchResults.forEach { ch ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { onOpenChapter(ch) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ch.title.get(lang), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                        Text(
                                            "${ch.subject.get(lang)} • ${ch.classLevel?.let { "Class $it" } ?: ch.govtCategory?.name.orEmpty()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Hero Blue-Purple Greeting + Progress Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(BrandBlueDark, BrandBlue, BrandPurple)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(lang, "Namaste, ${prefs.displayName}", "नमस्ते, ${prefs.displayName}"),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Class ${prefs.selectedClass} • ${LocalizedStrings.boardLabel(prefs.selectedBoard, lang)} • ${LocalizedStrings.govtExamLabel(prefs.targetGovtExam, lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.88f)
                                )
                            }
                            Surface(shape = RoundedCornerShape(999.dp), color = PureWhite.copy(alpha = 0.2f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${prefs.streakCount}d", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            XpBadgeChip(xpPoints = prefs.xpPoints)
                            Text(
                                text = tr(lang, "$completedChapters / $totalChapters chapters", "$completedChapters / $totalChapters अध्याय"),
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { completedChapters.toFloat() / totalChapters.toFloat() },
                            color = PureWhite,
                            trackColor = PureWhite.copy(alpha = 0.25f),
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }

            // Latest Announcement Banner
            announcements.firstOrNull()?.let { ann ->
                item {
                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = BrandPurple)
                            Column {
                                Text(ann.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                Text(ann.body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Unified 3 Study Sections
            item {
                SectionHeadingRow(title = tr(lang, "Three Study Sections", "तीन प्रमुख अध्ययन सेक्शन"))
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TrackBannerCard(
                        icon = Icons.Rounded.School,
                        title = LocalizedStrings.trackLabel(MainTrack.SCHOOL, lang),
                        subtitle = LocalizedStrings.trackSubtitle(MainTrack.SCHOOL, lang),
                        tint = BrandBlue,
                        onClick = { onOpenTrack(MainTrack.SCHOOL) },
                        testTag = "home_track_school"
                    )
                    TrackBannerCard(
                        icon = Icons.Rounded.MenuBook,
                        title = LocalizedStrings.trackLabel(MainTrack.MP_BOARD, lang),
                        subtitle = LocalizedStrings.trackSubtitle(MainTrack.MP_BOARD, lang),
                        tint = BrandPurple,
                        onClick = { onOpenTrack(MainTrack.MP_BOARD) },
                        testTag = "home_track_mpboard"
                    )
                    TrackBannerCard(
                        icon = Icons.Rounded.AccountBalance,
                        title = LocalizedStrings.trackLabel(MainTrack.GOVT, lang),
                        subtitle = LocalizedStrings.trackSubtitle(MainTrack.GOVT, lang),
                        tint = IndigoAccent,
                        onClick = { onOpenTrack(MainTrack.GOVT) },
                        testTag = "home_track_govt"
                    )
                }
            }

            // AI Study Tools Shortcuts
            item {
                SectionHeadingRow(title = tr(lang, "AI & Exam Tools", "AI व परीक्षा टूल्स"))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(Icons.Rounded.AutoAwesome, tr(lang, "AI Teacher", "AI गुरु"), BrandPurple) { onOpenAiTab(AiStudioTab.CHAT) }
                    QuickToolTile(Icons.Rounded.CameraAlt, tr(lang, "Photo Solver", "फ़ोटो हल"), BrandBlue) { onOpenAiTab(AiStudioTab.PHOTO) }
                    QuickToolTile(Icons.Rounded.NoteAlt, tr(lang, "Notes Maker", "नोट्स मेकर"), IndigoAccent) { onOpenAiTab(AiStudioTab.NOTES) }
                    QuickToolTile(Icons.Rounded.Quiz, tr(lang, "Mock Tests", "मॉक टेस्ट"), EmeraldSuccess, onOpenQuiz)
                    QuickToolTile(Icons.Rounded.Description, tr(lang, "Papers", "मॉडल पेपर"), AmberStreak, onOpenPapers)
                    QuickToolTile(Icons.Rounded.CalendarMonth, tr(lang, "Planner", "प्लानर"), BrandBlueDark, onOpenTimetable)
                }
            }

            // Quick Govt Exam Categories
            item {
                SectionHeadingRow(title = tr(lang, "Government Exams", "सरकारी परीक्षाएँ"))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GovtExamCategory.entries.forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onOpenGovtCategory(cat) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(LocalizedStrings.govtExamLabel(cat, lang), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }
                }
            }

            // Today's Planner Slots
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(lang, "Today's Study Goals", "आज के अध्ययन लक्ष्य"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = tr(lang, "Manage →", "प्रबंधन →"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenTimetable).padding(8.dp)
                    )
                }
                if (timetableSlots.isEmpty()) {
                    SoftSectionCard {
                        Text(
                            tr(lang, "No study tasks scheduled yet. Tap Manage to build your smart timetable!", "अभी कोई कार्य तय नहीं है। टाइमटेबल बनाने हेतु 'प्रबंधन' दबाएँ।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        timetableSlots.take(3).forEach { slot ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    IconButton(onClick = { onToggleSlotDone(slot) }) {
                                        Icon(
                                            imageVector = if (slot.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Toggle task",
                                            tint = if (slot.completed) EmeraldSuccess else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(slot.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                        Text("${slot.subject} • ${slot.startTime}–${slot.endTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    ContentBadgePill(slot.track)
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
private fun TrackBannerCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = tint.copy(alpha = 0.14f), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = tint)
        }
    }
}

@Composable
private fun QuickToolTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(104.dp)
            .heightIn(min = 84.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = tint.copy(alpha = 0.14f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
