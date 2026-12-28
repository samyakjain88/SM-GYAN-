package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminAnnouncement
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.DailyDigest
import com.example.data.DailyStudyMission
import com.example.data.ExamGoal
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.LocalizedStrings.tri
import com.example.data.MainTrack
import com.example.data.SavedAiNote
import com.example.data.StudentPreferences
import com.example.data.TimetableSlot
import com.example.data.WeakTopicStat
import com.example.data.WeeklyProgressReport
import com.example.viewmodel.AiTaskState
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LibraryBooks
import com.example.ui.components.AiTeacherAvatar
import com.example.ui.components.BrandAsyncImage
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.DailyDigestCard
import com.example.ui.components.ElevatedBrandCard
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.StudentInitialAvatar
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.bouncyPressScale
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseSubject
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyBlueAccent
import com.example.ui.theme.TealAccent

private data class StudyToolTileSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

private data class SubjectLibrarySpec(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val imageRes: Int,
    val accent: Color,
    val totalChapters: Int,
    val completedChapters: Int
)

private data class AiQuickChipSpec(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    prefs: StudentPreferences,
    chapterProgress: List<ChapterProgress>,
    timetableSlots: List<TimetableSlot>,
    announcements: List<AdminAnnouncement>,
    dailyChallengeCompleted: Boolean,
    weeklyReport: WeeklyProgressReport,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenTrack: (MainTrack) -> Unit,
    onOpenGovtCategory: (GovtExamCategory) -> Unit,
    onOpenChapter: (ChapterNote) -> Unit,
    onOpenImportantQuestions: () -> Unit,
    onOpenAiTab: (AiStudioTab) -> Unit,
    onStartDailyChallenge: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenPapers: () -> Unit,
    onOpenTimetable: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleSlotDone: (TimetableSlot) -> Unit,
    examCountdownLabel: String? = null,
    onOpenProgress: () -> Unit = onOpenProfile,
    onOpenOfficialInfo: () -> Unit = {},
    savedAiNotes: List<SavedAiNote> = emptyList(),
    examGoals: List<ExamGoal> = emptyList(),
    onOpenSubject: (String) -> Unit = { onOpenTrack(MainTrack.SCHOOL) },
    onOpenPdfLearning: () -> Unit = onOpenPapers,
    onOpenRevisionTools: () -> Unit = onOpenImportantQuestions,
    adaptiveTips: List<String> = emptyList(),
    weakTopics: Map<String, WeakTopicStat> = emptyMap(),
    incorrectCount: Int = 0,
    lastChatTitle: String? = null,
    hasPreviousChat: Boolean = false,
    onContinueLastChat: () -> Unit = { onOpenAiTab(AiStudioTab.CHAT) },
    onOpenAiStepByStep: () -> Unit = { onOpenAiTab(AiStudioTab.CHAT) },
    onOpenFormulas: () -> Unit = onOpenImportantQuestions,
    onOpenFlashcards: () -> Unit = { onOpenAiTab(AiStudioTab.NOTES) },
    onPracticeWeakTopics: () -> Unit = onOpenQuiz,
    dailyMission: DailyStudyMission? = null,
    recommendedNextChapter: ChapterNote? = null,
    libraryItemCount: Int = 0,
    onOpenLearningLibrary: () -> Unit = {},
    onOpenSmartPath: () -> Unit = { onOpenTrack(MainTrack.SCHOOL) },
    isOnline: Boolean = true,
    dailyDigest: DailyDigest? = null,
    dailyDigestState: AiTaskState = AiTaskState.Idle,
    onGenerateDailyDigest: (Boolean) -> Unit = {},
    onHomeworkAssist: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = prefs.language
    var searchQuery by remember { mutableStateOf("") }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val allChapters = remember { ExtendedCatalog.allChaptersCombined }
    val completedIds = remember(chapterProgress) {
        chapterProgress.filter { it.completed }.map { it.chapterId }.toSet()
    }
    val completedChapters = completedIds.size
    val overallProgressPct = ((completedChapters * 100f) / allChapters.size.coerceAtLeast(1)).toInt().coerceIn(0, 100)

    // Real Continue Learning chapter from persisted lastStudiedChapterId (fallback to next incomplete)
    val continueChapter = remember(prefs.lastStudiedChapterId, completedIds, allChapters) {
        allChapters.firstOrNull { it.id == prefs.lastStudiedChapterId }
            ?: allChapters.firstOrNull { it.id !in completedIds }
            ?: allChapters.firstOrNull()
    }
    val continueSubjectStats = remember(continueChapter, allChapters, completedIds) {
        val subjKey = continueChapter?.subject?.en.orEmpty()
        val matched = if (subjKey.isBlank()) emptyList() else allChapters.filter { it.subject.en.equals(subjKey, ignoreCase = true) }
        val done = matched.count { it.id in completedIds }
        val pct = if (matched.isNotEmpty()) ((done * 100f) / matched.size).toInt().coerceIn(0, 100) else overallProgressPct
        Triple(done, matched.size, pct)
    }

    val dailySlotsDone = timetableSlots.count { it.completed }
    val dailyGoalLabel = if (timetableSlots.isNotEmpty()) {
        "$dailySlotsDone/${timetableSlots.size}"
    } else if (dailyChallengeCompleted) {
        "1/1"
    } else {
        "0/1"
    }
    val dailyGoalRatio = if (timetableSlots.isNotEmpty()) {
        dailySlotsDone.toFloat() / timetableSlots.size.coerceAtLeast(1)
    } else if (dailyChallengeCompleted) {
        1f
    } else {
        0f
    }

    val weakestTopic = remember(weakTopics) {
        weakTopics.values
            .filter { it.totalAttempted >= 1 }
            .minByOrNull { it.accuracyPercent }
    }

    // 6 Core Subject Library Cards with real chapter counts & mastery
    val subjectCards = remember(allChapters, completedIds) {
        val defs = listOf(
            Triple("Mathematics", "गणित", Pair(R.drawable.img_subj_math_1798345395534, ElectricBlue)),
            Triple("Science", "विज्ञान", Pair(R.drawable.img_subj_science_1798345414088, SkyBlueAccent)),
            Triple("English", "अंग्रेज़ी", Pair(R.drawable.img_subj_english_1798345416397, RoyalPurple)),
            Triple("Hindi", "हिंदी", Pair(R.drawable.img_subj_hindi_1798345436467, AmberStreak)),
            Triple("Social Science", "सा. विज्ञान", Pair(R.drawable.img_subj_social_1798345437192, TealAccent)),
            Triple("Sanskrit", "संस्कृत", Pair(R.drawable.img_subj_sanskrit_1798345448559, RoseSubject))
        )
        defs.map { (en, hi, art) ->
            val matched = allChapters.filter {
                it.subject.en.contains(en, ignoreCase = true) ||
                    (en == "Mathematics" && it.subject.en.contains("Math", ignoreCase = true))
            }
            val done = matched.count { it.id in completedIds }
            SubjectLibrarySpec(
                key = en,
                labelEn = en,
                labelHi = hi,
                imageRes = art.first,
                accent = art.second,
                totalChapters = matched.size,
                completedChapters = done
            )
        }
    }

    // 8 Premium Study Tools (all mapped to live screens)
    val studyTools = remember(lang) {
        listOf(
            StudyToolTileSpec(
                id = "ai_notes",
                title = tri(lang, "AI Notes Generator", "AI नोट्स मेकर", "AI Notes"),
                subtitle = tri(lang, "Short & detailed notes", "संक्षिप्त व विस्तृत नोट्स", "Smart notes"),
                icon = Icons.Rounded.NoteAlt,
                accent = ElectricBlue,
                testTag = "home_tool_ai_notes",
                onClick = { onOpenAiTab(AiStudioTab.NOTES) }
            ),
            StudyToolTileSpec(
                id = "photo_doubt",
                title = tri(lang, "Photo Doubt Solver", "फ़ोटो डाउट सॉल्वर", "Photo Solver"),
                subtitle = tri(lang, "Scan & solve steps", "फ़ोटो से तुरंत हल", "Camera & gallery"),
                icon = Icons.Rounded.CameraAlt,
                accent = RoyalPurple,
                testTag = "home_tool_photo_doubt",
                onClick = { onOpenAiTab(AiStudioTab.PHOTO) }
            ),
            StudyToolTileSpec(
                id = "mock_tests",
                title = tri(lang, "Mock Tests", "मॉक टेस्ट", "Mock Tests"),
                subtitle = tri(lang, "Timed exam practice", "टाइमर सहित परीक्षा अभ्यास", "Exam mode"),
                icon = Icons.Rounded.Quiz,
                accent = EmeraldSuccess,
                testTag = "home_tool_mock_tests",
                onClick = onOpenQuiz
            ),
            StudyToolTileSpec(
                id = "pdf_learning",
                title = tri(lang, "PDF Learning", "PDF सामग्री", "PDF Learning"),
                subtitle = tri(lang, "Papers & downloads", "पेपर व PDF एक्सपोर्ट", "Model papers"),
                icon = Icons.Rounded.PictureAsPdf,
                accent = RoseSubject,
                testTag = "home_tool_pdf_learning",
                onClick = onOpenPdfLearning
            ),
            StudyToolTileSpec(
                id = "study_planner",
                title = tri(lang, "Study Planner", "स्टडी प्लानर", "Study Planner"),
                subtitle = tri(lang, "Timetable & targets", "दैनिक टाइमटेबल व लक्ष्य", "Daily schedule"),
                icon = Icons.Rounded.CalendarMonth,
                accent = TealAccent,
                testTag = "home_tool_study_planner",
                onClick = onOpenTimetable
            ),
            StudyToolTileSpec(
                id = "formula_sheets",
                title = tri(lang, "Formula Sheets", "सूत्र शीट", "Formulas"),
                subtitle = tri(lang, "Quick key formulas", "त्वरित महत्वपूर्ण सूत्र", "Revision formulas"),
                icon = Icons.Rounded.Functions,
                accent = Color(0xFF0284C7),
                testTag = "home_tool_formulas",
                onClick = onOpenFormulas
            ),
            StudyToolTileSpec(
                id = "flashcards",
                title = tri(lang, "Flashcards", "फ़्लैशकार्ड", "Flashcards"),
                subtitle = tri(lang, "Fast recall cards", "तेज़ दोहराव कार्ड", "Active recall"),
                icon = Icons.Rounded.Style,
                accent = AmberStreak,
                testTag = "home_tool_flashcards",
                onClick = onOpenFlashcards
            ),
            StudyToolTileSpec(
                id = "important_qs",
                title = tri(lang, "Important Questions", "महत्वपूर्ण प्रश्न", "Important Qs"),
                subtitle = tri(lang, "Board & chapter sets", "अध्याय-वार प्रश्न बैंक", "Exam Q bank"),
                icon = Icons.Rounded.Description,
                accent = Color(0xFF7C3AED),
                testTag = "home_tool_important_qs",
                onClick = onOpenImportantQuestions
            )
        )
    }

    // Smart Search Categorized Results
    val searchChapters = remember(searchQuery, allChapters) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else allChapters.filter { ch ->
            ch.title.en.lowercase().contains(q) ||
                ch.title.hi.lowercase().contains(q) ||
                ch.subject.en.lowercase().contains(q) ||
                ch.subject.hi.lowercase().contains(q) ||
                ch.summary.en.lowercase().contains(q)
        }.take(5)
    }
    val searchNotes = remember(searchQuery, savedAiNotes) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else savedAiNotes.filter { note ->
            note.title.lowercase().contains(q) ||
                note.subject.lowercase().contains(q) ||
                note.classOrExam.lowercase().contains(q)
        }.take(3)
    }
    val searchGovtExams = remember(searchQuery, lang) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else GovtExamCategory.entries.filter { cat ->
            cat.name.lowercase().contains(q) ||
                LocalizedStrings.govtExamLabel(cat, lang).lowercase().contains(q)
        }
    }

    val notificationCount = announcements.size + examGoals.size

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(lang, "Updates & Alerts", "सूचनाएँ एवं अलर्ट"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (announcements.isEmpty() && examGoals.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                tr(lang, "All caught up! Add an exam date in Study Planner for countdown reminders.", "सभी अपडेट पढ़ लिए गए। परीक्षा लक्ष्य जोड़ने के लिए स्टडी प्लानर खोलें।"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    announcements.forEach { ann ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    examGoals.forEach { goal ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(goal.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        "${goal.targetDateIso} • ${goal.dailyTargetMinutes} min/day",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 114.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. HEADER — SM GYAN logo & branding, notification, dark mode toggle, student avatar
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
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(42.dp)
                        ) {
                            BrandAsyncImage(
                                R.drawable.img_sm_gyan_logo,
                                contentDescription = "SM GYAN logo",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = "SM GYAN",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                            Text(
                                text = "Class ${prefs.selectedClass} • ${LocalizedStrings.boardLabel(prefs.selectedBoard, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            IconButton(
                                onClick = { showNotificationsSheet = true },
                                modifier = Modifier.testTag("home_notifications_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = tr(lang, "Notifications", "सूचनाएँ"),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 10.dp, end = 10.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(RoseSubject)
                                )
                            }
                        }
                        ThemeToggleIconButton(darkMode = prefs.darkMode, onToggle = onToggleDarkMode)
                        Spacer(Modifier.width(4.dp))
                        StudentInitialAvatar(
                            name = prefs.displayName,
                            size = 38.dp,
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .padding(4.dp)
                                .testTag("home_profile_avatar")
                        )
                    }
                }
            }

            // 2. COMPACT PREMIUM LEARNING BANNER + PROMINENT "ASK AI TEACHER" CTA
            item {
                val firstName = prefs.displayName.trim().substringBefore(" ").ifBlank { "Student" }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(18.dp),
                            ambientColor = DeepNavy.copy(alpha = 0.25f),
                            spotColor = RoyalPurple.copy(alpha = 0.28f)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DeepNavy, ElectricBlue, RoyalPurple)
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = tr(lang, "Hi $firstName, ready to learn?", "नमस्ते $firstName, पढ़ाई शुरू करें?"),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PureWhite
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "Class ${prefs.selectedClass} • $overallProgressPct% syllabus done",
                                        "कक्षा ${prefs.selectedClass} • $overallProgressPct% पाठ्यक्रम पूर्ण"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite.copy(alpha = 0.88f)
                                )
                            }
                            LanguageTogglePill(
                                language = lang,
                                onToggle = onToggleLanguage,
                                onDarkBackground = true
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onOpenAiTab(AiStudioTab.CHAT) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PureWhite,
                                    contentColor = DeepNavy
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_hero_ask_ai")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RoyalPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr(lang, "Ask AI Teacher", "AI गुरु से पूछें"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            BannerStatPill(
                                icon = Icons.Rounded.EditNote,
                                text = tr(lang, "Homework Help", "होमवर्क मदद"),
                                tint = Color(0xFFC4B5FD),
                                onClick = { onHomeworkAssist("Mathematics") }
                            )
                            BannerStatPill(
                                icon = Icons.Rounded.LocalFireDepartment,
                                text = "${prefs.streakCount}d ${tr(lang, "streak", "स्ट्रीक")}",
                                tint = Color(0xFFFCD34D),
                                onClick = onOpenProgress
                            )
                            if (examCountdownLabel != null) {
                                BannerStatPill(
                                    icon = Icons.Rounded.Event,
                                    text = examCountdownLabel,
                                    tint = Color(0xFF93C5FD),
                                    onClick = onOpenTimetable
                                )
                            }
                        }
                    }
                }
            }

            // 3. SMART SEARCH BAR + WRAPPED SUGGESTION CHIPS (ZERO horizontal scroll)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlobalSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = tr(
                            lang,
                            "Search chapters, subjects, notes and exams...",
                            "अध्याय, विषय, नोट्स और परीक्षा खोजें..."
                        )
                    )
                    if (searchQuery.isBlank()) {
                        val suggestions = listOf("Mathematics", "Science", "English", "Hindi", "SSC", "MPPSC")
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            suggestions.forEach { chip ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { searchQuery = chip }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = chip,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Organized Smart Search Results
            if (searchQuery.isNotBlank()) {
                item {
                    AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                        ElevatedBrandCard(cornerRadius = 18.dp) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (searchChapters.isEmpty() && searchNotes.isEmpty() && searchGovtExams.isEmpty()) {
                                    Text(
                                        text = tr(lang, "No matches yet. Ask AI Teacher about \"$searchQuery\"!", "कोई परिणाम नहीं मिला। \"$searchQuery\" के बारे में AI गुरु से पूछें!"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (searchChapters.isNotEmpty()) {
                                    Text(
                                        tr(lang, "Chapters", "अध्याय"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    searchChapters.forEach { ch ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenChapter(ch) }
                                                .padding(horizontal = 6.dp, vertical = 6.dp),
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
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                if (searchNotes.isNotEmpty()) {
                                    Text(
                                        tr(lang, "Saved AI Notes", "सहेजे गए नोट्स"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    searchNotes.forEach { note ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenAiTab(AiStudioTab.NOTES) }
                                                .padding(horizontal = 6.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(note.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                                if (searchGovtExams.isNotEmpty()) {
                                    Text(
                                        tr(lang, "Government Exams", "सरकारी परीक्षाएँ"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        searchGovtExams.forEach { cat ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable { onOpenGovtCategory(cat) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                                    Text(LocalizedStrings.govtExamLabel(cat, lang), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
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

            // 4. AI TEACHER AS THE MAIN FEATURE SHOWCASE CARD
            item {
                val quickActions = listOf(
                    AiQuickChipSpec(
                        label = tri(lang, "Ask Question", "प्रश्न पूछें", "Ask Q"),
                        icon = Icons.Rounded.AutoAwesome,
                        testTag = "ai_showcase_ask",
                        onClick = { onOpenAiTab(AiStudioTab.CHAT) }
                    ),
                    AiQuickChipSpec(
                        label = tri(lang, "Upload Photo", "फ़ोटो अपलोड", "Photo Doubt"),
                        icon = Icons.Rounded.CameraAlt,
                        testTag = "ai_showcase_photo",
                        onClick = { onOpenAiTab(AiStudioTab.PHOTO) }
                    ),
                    AiQuickChipSpec(
                        label = tri(lang, "Voice Question", "वॉइस प्रश्न", "Voice Q"),
                        icon = Icons.Rounded.Mic,
                        testTag = "ai_showcase_voice",
                        onClick = { onOpenAiTab(AiStudioTab.CHAT) }
                    ),
                    AiQuickChipSpec(
                        label = tri(lang, "Step-by-Step", "स्टेप-बाय-स्टेप", "Step Guide"),
                        icon = Icons.Rounded.Lightbulb,
                        testTag = "ai_showcase_steps",
                        onClick = onOpenAiStepByStep
                    ),
                    AiQuickChipSpec(
                        label = when (lang) {
                            AppLanguage.EN -> "Hindi & English"
                            AppLanguage.HI -> "हिंदी व इंग्लिश"
                            AppLanguage.HINGLISH -> "Hinglish Mode"
                        },
                        icon = Icons.Rounded.Translate,
                        testTag = "ai_showcase_lang",
                        onClick = onToggleLanguage
                    )
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DeepNavy,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_ai_showcase_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(DeepNavy, Color(0xFF1F2A5A), RoyalPurple)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AiTeacherAvatar(
                                    resId = R.drawable.img_ai_teacher_avatar_1798345392436,
                                    size = 64.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = tri(lang, "AI Teacher Studio", "AI गुरु स्टूडियो", "AI Teacher"),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PureWhite
                                        )
                                    )
                                    Text(
                                        text = tr(
                                            lang,
                                            "Ask by text, photo or voice. Get clear step-by-step explanations in Hindi, English & Hinglish.",
                                            "टेक्स्ट, फ़ोटो या आवाज़ से पूछें। हिंदी व अंग्रेज़ी में स्टेप-बाय-स्टेप समझें।"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.88f)
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                quickActions.forEach { action ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = PureWhite.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(onClick = action.onClick)
                                            .testTag(action.testTag)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(action.icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = action.label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = PureWhite
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasPreviousChat) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite.copy(alpha = 0.95f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onContinueLastChat)
                                        .testTag("ai_showcase_continue_chat")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr(lang, "Continue Previous Conversation", "पिछली बातचीत जारी रखें"),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = DeepNavy
                                            )
                                            if (!lastChatTitle.isNullOrBlank()) {
                                                Text(
                                                    text = lastChatTitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DeepNavy.copy(alpha = 0.70f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4b. TODAY'S STUDY MISSION (4 real daily tasks + completion tracker + streak)
            if (dailyMission != null) {
                item {
                    SectionHeadingRow(
                        title = tr(lang, "Today's Study Mission", "आज का स्टडी मिशन"),
                        actionLabel = "${dailyMission.completedCount}/${dailyMission.totalCount}",
                        onAction = onStartDailyChallenge
                    )
                    Spacer(Modifier.height(8.dp))
                    ElevatedBrandCard(
                        cornerRadius = 18.dp,
                        borderColor = RoyalPurple.copy(alpha = 0.25f),
                        modifier = Modifier.testTag("home_study_mission_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (dailyMission.completedCount == dailyMission.totalCount) {
                                        tr(lang, "All mission tasks complete today!", "आज के सभी मिशन पूर्ण!")
                                    } else {
                                        tr(lang, "Complete all 4 for steady exam growth", "नियमित तैयारी हेतु चारों कार्य पूरे करें")
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = AmberStreak.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(15.dp))
                                        Text(
                                            text = "${dailyMission.streakCount}d",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = AmberStreak
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (dailyMission.completedCount.toFloat() / dailyMission.totalCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                color = if (dailyMission.completedCount == dailyMission.totalCount) EmeraldSuccess else RoyalPurple,
                                trackColor = RoyalPurple.copy(alpha = 0.14f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                            )
                            dailyMission.tasks.forEach { task ->
                                val onTaskClick: () -> Unit = when (task.id) {
                                    "target" -> onOpenTimetable
                                    "quiz5" -> onStartDailyChallenge
                                    "chapter" -> {
                                        {
                                            val targetCh = dailyMission.recommendedChapter ?: continueChapter
                                            if (targetCh != null) onOpenChapter(targetCh) else onOpenTrack(MainTrack.SCHOOL)
                                        }
                                    }
                                    else -> onPracticeWeakTopics
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (task.completed) EmeraldSuccess.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onTaskClick)
                                        .testTag("mission_task_${task.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (task.completed) EmeraldSuccess else RoyalPurple,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = task.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. CONTINUE LEARNING (Real lastStudiedChapterId + subject completion % + Resume button)
            if (continueChapter != null) {
                item {
                    SectionHeadingRow(title = tr(lang, "Continue Learning", "पढ़ाई जारी रखें"))
                    Spacer(Modifier.height(8.dp))
                    ElevatedBrandCard(
                        cornerRadius = 18.dp,
                        borderColor = ElectricBlue.copy(alpha = 0.28f),
                        onClick = { onOpenChapter(continueChapter) },
                        modifier = Modifier.testTag("home_continue_learning_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ElectricBlue.copy(alpha = 0.12f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(24.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = continueChapter.subject.get(lang),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RoyalPurple
                                    )
                                    Text(
                                        text = continueChapter.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onOpenChapter(continueChapter) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_continue_resume_btn")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "Resume", "जारी रखें"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${continueSubjectStats.first}/${continueSubjectStats.second.coerceAtLeast(1)} ${tr(lang, "chapters completed", "अध्याय पूर्ण")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${continueSubjectStats.third}%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ElectricBlue
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (continueSubjectStats.third / 100f).coerceIn(0f, 1f) },
                                color = ElectricBlue,
                                trackColor = ElectricBlue.copy(alpha = 0.14f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            if (recommendedNextChapter != null && recommendedNextChapter.id != continueChapter.id) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalPurple.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenChapter(recommendedNextChapter) }
                                        .testTag("home_next_recommended_lesson")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.AltRoute, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tr(lang, "Next Recommended Lesson", "अगला अनुशंसित पाठ"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalPurple
                                            )
                                            Text(
                                                text = "${recommendedNextChapter.subject.get(lang)} • ${recommendedNextChapter.title.get(lang)}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    // Quick-access row: My Learning Library & Smart Learning Path
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ElevatedBrandCard(
                            cornerRadius = 16.dp,
                            onClick = onOpenLearningLibrary,
                            modifier = Modifier.weight(1f).testTag("home_open_learning_library")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).heightIn(min = 44.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ElectricBlue.copy(alpha = 0.14f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.LibraryBooks, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(lang, "My Library", "मेरी लाइब्रेरी"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$libraryItemCount ${tr(lang, "saved items", "सहेजे आइटम")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        ElevatedBrandCard(
                            cornerRadius = 16.dp,
                            onClick = onOpenSmartPath,
                            modifier = Modifier.weight(1f).testTag("home_open_smart_path")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).heightIn(min = 44.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalPurple.copy(alpha = 0.14f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.AltRoute, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(lang, "Learning Path", "लर्निंग पाथ"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tr(lang, "Guided order", "क्रमबद्ध रोडमैप"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. DAILY LEARNING SECTION (Daily quiz, Daily target, Important Qs, Revision tips, Weak topic practice)
            item {
                SectionHeadingRow(title = tr(lang, "Daily Learning", "दैनिक अभ्यास"))
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DailyActionCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            title = tr(lang, "Daily Quiz", "दैनिक क्विज़"),
                            subtitle = if (dailyChallengeCompleted) tr(lang, "Done today ✓", "आज पूर्ण ✓") else tr(lang, "Start 5-Q streak", "5-प्रश्न चैलेंज"),
                            accent = if (dailyChallengeCompleted) EmeraldSuccess else AmberStreak,
                            onClick = onStartDailyChallenge,
                            testTag = "home_daily_quiz",
                            modifier = Modifier.weight(1f)
                        )
                        DailyActionCard(
                            icon = Icons.Rounded.TrackChanges,
                            title = tr(lang, "Daily Target", "आज का लक्ष्य"),
                            subtitle = "$dailyGoalLabel ${tr(lang, "tasks done", "कार्य पूर्ण")}",
                            accent = ElectricBlue,
                            progress = dailyGoalRatio,
                            onClick = onOpenTimetable,
                            testTag = "home_daily_target",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DailyActionCard(
                            icon = Icons.Rounded.Description,
                            title = tr(lang, "Important Qs", "महत्वपूर्ण प्रश्न"),
                            subtitle = tr(lang, "High-yield board sets", "बोर्ड के मुख्य प्रश्न"),
                            accent = RoyalPurple,
                            onClick = onOpenImportantQuestions,
                            testTag = "home_daily_important_qs",
                            modifier = Modifier.weight(1f)
                        )
                        DailyActionCard(
                            icon = Icons.Rounded.WarningAmber,
                            title = tr(lang, "Weak Topics", "कमज़ोर विषय"),
                            subtitle = weakestTopic?.let { "${it.subject} (${it.accuracyPercent}%)" }
                                ?: if (incorrectCount > 0) "$incorrectCount ${tr(lang, "to retry", "पुनः हल करें")}"
                                else tr(lang, "Practice & sharpen", "अभ्यास शुरू करें"),
                            accent = RoseSubject,
                            onClick = onPracticeWeakTopics,
                            testTag = "home_daily_weak_topics",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Adaptive Revision Recommendation Card (real computed tips)
                    val topTip = adaptiveTips.firstOrNull()
                        ?: tr(lang, "Complete a chapter and take a 5-question quiz to unlock personalized revision tips.", "व्यक्तिगत रिवीज़न सुझाव पाने हेतु एक अध्याय पढ़ें और 5-प्रश्न क्विज़ दें।")
                    ElevatedBrandCard(
                        cornerRadius = 18.dp,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f),
                        borderColor = RoyalPurple.copy(alpha = 0.24f),
                        onClick = onOpenProgress,
                        modifier = Modifier.testTag("home_daily_revision_tip")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalPurple.copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(lang, "Revision Recommendation", "रिवीज़न सुझाव"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = topTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // 6b. REAL GEMINI DAILY DIGEST (Current Affairs, GK & Vocabulary)
            item {
                DailyDigestCard(
                    language = lang,
                    isOnline = isOnline,
                    digest = dailyDigest,
                    digestState = dailyDigestState,
                    onGenerate = onGenerateDailyDigest
                )
            }

            // 7. SUBJECT LIBRARY (6 subjects w/ custom illustration, distinct color, chapter count, real progress & Start Studying button)
            item {
                SectionHeadingRow(
                    title = tr(lang, "Subject Library", "विषय लाइब्रेरी"),
                    actionLabel = tr(lang, "All →", "सभी →"),
                    onAction = { onOpenTrack(MainTrack.SCHOOL) }
                )
                Spacer(Modifier.height(8.dp))
                val cols = if (isWide) 3 else 2
                val rows = remember(subjectCards, cols) { subjectCards.chunked(cols) }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { sub ->
                                SubjectLibraryCard(
                                    spec = sub,
                                    language = lang,
                                    onStartStudying = { onOpenSubject(sub.key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 8. PREMIUM STUDY TOOLS (8 cards)
            item {
                SectionHeadingRow(title = tr(lang, "Premium Study Tools", "प्रीमियम स्टडी टूल्स"))
                Spacer(Modifier.height(8.dp))
                val cols = if (isWide) 4 else 2
                val rows = remember(studyTools, cols) { studyTools.chunked(cols) }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { spec ->
                                StudyToolCard(
                                    spec = spec,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Latest Announcement Banner (if present)
            announcements.firstOrNull()?.let { ann ->
                item {
                    ElevatedBrandCard(
                        cornerRadius = 18.dp,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                        onClick = { showNotificationsSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // 9. BOARDS & GOVERNMENT EXAMS (Preserved — chips wrapped with FlowRow!)
            item {
                SectionHeadingRow(title = tr(lang, "Boards & Government Exams", "बोर्ड व सरकारी परीक्षाएँ"))
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TrackQuickCard(
                            icon = Icons.Rounded.School,
                            title = LocalizedStrings.trackLabel(MainTrack.SCHOOL, lang),
                            tint = ElectricBlue,
                            onClick = { onOpenTrack(MainTrack.SCHOOL) },
                            testTag = "home_track_school",
                            modifier = Modifier.weight(1f)
                        )
                        TrackQuickCard(
                            icon = Icons.Rounded.MenuBook,
                            title = LocalizedStrings.trackLabel(MainTrack.MP_BOARD, lang),
                            tint = RoyalPurple,
                            onClick = { onOpenTrack(MainTrack.MP_BOARD) },
                            testTag = "home_track_mpboard",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ElevatedBrandCard(
                        cornerRadius = 18.dp,
                        onClick = { onOpenTrack(MainTrack.GOVT) },
                        modifier = Modifier.testTag("home_track_govt")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyBlueAccent.copy(alpha = 0.14f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = SkyBlueAccent, modifier = Modifier.size(22.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(LocalizedStrings.trackLabel(MainTrack.GOVT, lang), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        tr(
                                            lang,
                                            "UPSC • MPPSC • SSC • Railway • Banking • Police • Army • Patwari • Group 2/4 • Teaching",
                                            "UPSC • MPPSC • SSC • रेलवे • बैंकिंग • पुलिस • आर्मी • पटवारी • ग्रुप 2/4 • टीचिंग"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = SkyBlueAccent, modifier = Modifier.size(18.dp))
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                GovtExamCategory.entries.forEach { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onOpenGovtCategory(cat) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                            Text(
                                                LocalizedStrings.govtExamLabel(cat, lang),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 10. TODAY'S STUDY GOALS
            item {
                SectionHeadingRow(
                    title = tr(lang, "Today's Study Goals", "आज के अध्ययन लक्ष्य"),
                    actionLabel = tr(lang, "Manage →", "प्रबंधन →"),
                    onAction = onOpenTimetable
                )
                Spacer(Modifier.height(6.dp))
                if (timetableSlots.isEmpty()) {
                    ElevatedBrandCard(cornerRadius = 18.dp, onClick = onOpenTimetable) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Text(
                                text = tr(
                                    lang,
                                    "No study tasks yet. Tap to build your daily timetable & exam countdown!",
                                    "अभी कोई कार्य तय नहीं है। दैनिक टाइमटेबल व लक्ष्य बनाने हेतु टैप करें!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        timetableSlots.take(3).forEach { slot ->
                            ElevatedBrandCard(cornerRadius = 18.dp, elevation = 1.dp) {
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
                                        Text(
                                            "${slot.subject} • ${slot.startTime}–${slot.endTime}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    ContentBadgePill(slot.track)
                                }
                            }
                        }
                    }
                }
            }

            // 11. WEEKLY PERFORMANCE REPORT + HELP & LEGAL
            item {
                ElevatedBrandCard(
                    cornerRadius = 18.dp,
                    onClick = onOpenProgress,
                    modifier = Modifier.testTag("home_weekly_report_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr(lang, "Weekly Performance Report", "साप्ताहिक प्रदर्शन रिपोर्ट"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                tr(
                                    lang,
                                    "${weeklyReport.activeDays}/7 active days • ${weeklyReport.totalQuestions} Qs • ${weeklyReport.overallAccuracyPercent}% accuracy",
                                    "${weeklyReport.activeDays}/7 सक्रिय दिन • ${weeklyReport.totalQuestions} प्रश्न • ${weeklyReport.overallAccuracyPercent}% सटीकता"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenOfficialInfo),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tr(lang, "Help, Support & Privacy Policy", "सहायता, समर्थन एवं गोपनीयता नीति"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerStatPill(
    icon: ImageVector,
    text: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.24f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PureWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    progress: Float? = null,
    modifier: Modifier = Modifier
) {
    ElevatedBrandCard(
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.22f),
        elevation = 2.dp,
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}

@Composable
private fun StudyToolCard(
    spec: StudyToolTileSpec,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.18f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .heightIn(min = 112.dp)
            .bouncyPressScale(interaction, pressedScale = 0.96f)
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                onClick = spec.onClick
            )
            .testTag(spec.testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(spec.accent.copy(alpha = 0.09f), Color.Transparent)
                    )
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = spec.accent.copy(alpha = 0.15f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = spec.icon,
                                contentDescription = null,
                                tint = spec.accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = spec.accent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SubjectLibraryCard(
    spec: SubjectLibrarySpec,
    language: AppLanguage,
    onStartStudying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ratio = if (spec.totalChapters > 0) {
        (spec.completedChapters.toFloat() / spec.totalChapters.toFloat()).coerceIn(0f, 1f)
    } else 0f

    ElevatedBrandCard(
        cornerRadius = 18.dp,
        borderColor = spec.accent.copy(alpha = 0.24f),
        elevation = 3.dp,
        onClick = onStartStudying,
        modifier = modifier.testTag("subject_card_${spec.key.lowercase().replace(" ", "_")}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.5f)
                    .background(spec.accent.copy(alpha = 0.14f))
            ) {
                BrandAsyncImage(
                    resId = spec.imageRes,
                    contentDescription = spec.labelEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = DeepNavy.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (spec.totalChapters > 0) "${spec.totalChapters} ch" else "AI Live",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.HI) spec.labelHi else spec.labelEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (spec.totalChapters > 0) {
                            "${spec.completedChapters}/${spec.totalChapters} done"
                        } else {
                            tr(language, "Live AI guides", "AI गाइड उपलब्ध")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(ratio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = spec.accent
                    )
                }
                LinearProgressIndicator(
                    progress = { ratio },
                    color = spec.accent,
                    trackColor = spec.accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = spec.accent.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onStartStudying)
                        .testTag("subject_start_${spec.key.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tr(language, "Start Studying", "पढ़ाई शुरू करें"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = spec.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = spec.accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackQuickCard(
    icon: ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    ElevatedBrandCard(
        cornerRadius = 18.dp,
        borderColor = tint.copy(alpha = 0.2f),
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
