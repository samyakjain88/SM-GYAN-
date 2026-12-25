package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.EducationalCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.QuizFilter
import com.example.ui.components.BrandAsyncImage
import com.example.ui.components.InfoChipPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SectionHeadingRow
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint

@Composable
fun StudyHubScreen(
    selectedTrack: MainTrack,
    selectedGovtCategory: GovtExamCategory,
    language: AppLanguage,
    chapterProgress: List<ChapterProgress>,
    onSelectTrack: (MainTrack) -> Unit,
    onSelectGovtCategory: (GovtExamCategory) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenChapter: (ChapterNote) -> Unit,
    onToggleBookmark: (ChapterNote, ChapterProgress?) -> Unit,
    onOpenPapers: () -> Unit,
    onStartTrackQuiz: (QuizFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSchoolClass by remember { mutableIntStateOf(0) } // 0 = All classes
    var selectedClass10Subject by remember { mutableStateOf("ALL") }
    var selectedMpClass by remember { mutableIntStateOf(10) }
    val progressMap = remember(chapterProgress) { chapterProgress.associateBy { it.chapterId } }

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
                            text = tr(language, "Study & Exams", "अध्ययन एवं परीक्षाएँ"),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = LocalizedStrings.trackSubtitle(selectedTrack, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            // Segmented Main Track Tabs
            item {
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
                        MainTrack.entries.forEach { track ->
                            val active = track == selectedTrack
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) BrandBlue else Color.Transparent)
                                    .clickable { onSelectTrack(track) }
                                    .padding(horizontal = 6.dp)
                                    .testTag("study_tab_${track.id.lowercase()}")
                            ) {
                                Text(
                                    text = LocalizedStrings.trackLabel(track, language),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            when (selectedTrack) {
                MainTrack.SCHOOL -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0, 9, 10, 11, 12).forEach { cls ->
                                val label = if (cls == 0) {
                                    tr(language, "All Classes", "सभी कक्षाएँ")
                                } else {
                                    tr(language, "Class $cls", "कक्षा $cls")
                                }
                                FilterChip(
                                    selected = selectedSchoolClass == cls,
                                    onClick = {
                                        selectedSchoolClass = cls
                                        if (cls != 10) selectedClass10Subject = "ALL"
                                    },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandBlue,
                                        selectedLabelColor = PureWhite
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("school_class_chip_$cls")
                                )
                            }
                        }
                    }

                    if (selectedSchoolClass == 10) {
                        item {
                            val class10Subjects = listOf(
                                "ALL" to tr(language, "All Subjects", "सभी विषय"),
                                "Mathematics" to tr(language, "Mathematics", "गणित"),
                                "Science" to tr(language, "Science", "विज्ञान"),
                                "Social Science" to tr(language, "Social Science", "सा. विज्ञान"),
                                "Hindi" to tr(language, "Hindi", "हिंदी"),
                                "English" to tr(language, "English", "अंग्रेज़ी"),
                                "Sanskrit" to tr(language, "Sanskrit", "संस्कृत")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                class10Subjects.forEach { (key, label) ->
                                    FilterChip(
                                        selected = selectedClass10Subject == key,
                                        onClick = { selectedClass10Subject = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepNavy,
                                            selectedLabelColor = PureWhite
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("c10_subject_chip_${key.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                        }
                    }

                    val chapters = EducationalCatalog.chapters.filter {
                        it.track == MainTrack.SCHOOL &&
                            (selectedSchoolClass == 0 || it.classLevel == selectedSchoolClass) &&
                            (selectedSchoolClass != 10 || selectedClass10Subject == "ALL" || it.subject.en == selectedClass10Subject)
                    }
                    items(chapters, key = { it.id }) { chapter ->
                        ChapterListCard(
                            chapter = chapter,
                            progress = progressMap[chapter.id],
                            language = language,
                            onClick = { onOpenChapter(chapter) },
                            onToggleBookmark = { onToggleBookmark(chapter, progressMap[chapter.id]) }
                        )
                    }
                }

                MainTrack.MP_BOARD -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(10, 12).forEach { cls ->
                                val active = selectedMpClass == cls
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) BrandBlue else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (active) BrandBlue else MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedMpClass = cls }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = tr(language, "Class $cls Board", "कक्षा $cls बोर्ड"),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) PureWhite else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenPapers,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Description, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "PYQ Papers", "पुराने पेपर"))
                            }
                            OutlinedButton(
                                onClick = { onStartTrackQuiz(QuizFilter.MP_BOARD) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Quiz, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "Board Quiz", "बोर्ड क्विज़"))
                            }
                        }
                    }

                    item {
                        SectionHeadingRow(
                            title = tr(language, "Unit Blueprint Highlights", "इकाई ब्लूप्रिंट मुख्य बिंदु")
                        )
                    }

                    val blueprints = EducationalCatalog.mpBoardBlueprints.filter { it.classLevel == selectedMpClass }
                    items(blueprints, key = { it.id }) { item ->
                        SoftSectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SoftBlueTint,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${item.marks}M",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrandBlue
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.unitName.get(language),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${item.subject.get(language)} • ${item.questionBreakdown.get(language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionHeadingRow(
                            title = tr(language, "Revision Notes", "रिवीजन नोट्स")
                        )
                    }

                    val mpChapters = EducationalCatalog.chapters.filter {
                        it.track == MainTrack.MP_BOARD || it.classLevel == selectedMpClass
                    }
                    items(mpChapters, key = { "mp_${it.id}" }) { chapter ->
                        ChapterListCard(
                            chapter = chapter,
                            progress = progressMap[chapter.id],
                            language = language,
                            onClick = { onOpenChapter(chapter) },
                            onToggleBookmark = { onToggleBookmark(chapter, progressMap[chapter.id]) }
                        )
                    }
                }

                MainTrack.GOVT -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = DeepNavy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                BrandAsyncImage(
                                    resId = R.drawable.img_govt_exams,
                                    contentDescription = "Government Exam preparation banner",
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(DeepNavy.copy(alpha = 0.9f), BrandBlueDark.copy(alpha = 0.45f), Color.Transparent)
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = tr(language, "Govt Exam Hub", "सरकारी परीक्षा केंद्र"),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tr(language, "SSC • Railway • Police • Patwari • Banking", "एसएससी • रेलवे • पुलिस • पटवारी • बैंकिंग"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxWidth(0.75f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GovtExamCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = selectedGovtCategory == category,
                                    onClick = { onSelectGovtCategory(category) },
                                    label = { Text(LocalizedStrings.govtExamLabel(category, language)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandBlue,
                                        selectedLabelColor = PureWhite
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    val overview = EducationalCatalog.govtExamOverviews.firstOrNull { it.category == selectedGovtCategory }
                    if (overview != null) {
                        item {
                            SoftSectionCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = overview.title.get(language),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = overview.stages.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandBlue
                                    )
                                    overview.syllabusTopics.forEach { topic ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldSuccess,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = topic.get(language),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val quizFilter = QuizFilter.entries.firstOrNull {
                                                    it.id == selectedGovtCategory.id
                                                } ?: QuizFilter.MIXED
                                                onStartTrackQuiz(quizFilter)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text(tr(language, "Practice Quiz", "क्विज़ अभ्यास"))
                                        }
                                        OutlinedButton(
                                            onClick = onOpenPapers,
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text(tr(language, "PYQ Papers", "पुराने पेपर"))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val govtNotes = EducationalCatalog.chapters.filter {
                        it.track == MainTrack.GOVT && it.govtCategory == selectedGovtCategory
                    }
                    items(govtNotes, key = { it.id }) { chapter ->
                        ChapterListCard(
                            chapter = chapter,
                            progress = progressMap[chapter.id],
                            language = language,
                            onClick = { onOpenChapter(chapter) },
                            onToggleBookmark = { onToggleBookmark(chapter, progressMap[chapter.id]) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterListCard(
    chapter: ChapterNote,
    progress: ChapterProgress?,
    language: AppLanguage,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val completed = progress?.completed == true
    val bookmarked = progress?.bookmarked == true

    SoftSectionCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (completed) EmeraldContainer else SoftBlueTint)
            ) {
                if (completed) {
                    Icon(Icons.Rounded.CheckCircle, "Completed", tint = EmeraldSuccess)
                } else {
                    Text(
                        text = if (chapter.classLevel != null) "${chapter.classLevel}" else "${chapter.chapterNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandBlue
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoChipPill(
                        text = chapter.subject.get(language),
                        containerColor = IceBlueContainer,
                        contentColor = BrandBlueDark
                    )
                }
                Text(
                    text = chapter.title.get(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tr(language, "${chapter.estimatedMinutes} min read", "${chapter.estimatedMinutes} मिनट पढ़ें"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark note",
                    tint = if (bookmarked) AmberStreak else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ChapterNoteDetailScreen(
    chapter: ChapterNote,
    progress: ChapterProgress?,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onToggleCompleted: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAskAi: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val completed = progress?.completed == true
    val bookmarked = progress?.bookmarked == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Row
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = chapter.subject.get(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark chapter",
                        tint = if (bookmarked) AmberStreak else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChipPill(text = LocalizedStrings.trackLabel(chapter.track, language))
                if (chapter.classLevel != null) {
                    InfoChipPill(
                        text = tr(language, "Class ${chapter.classLevel}", "कक्षा ${chapter.classLevel}"),
                        containerColor = IceBlueContainer,
                        contentColor = DeepNavy
                    )
                }
                if (completed) {
                    InfoChipPill(
                        text = tr(language, "Completed", "पूर्ण"),
                        containerColor = EmeraldContainer,
                        contentColor = EmeraldSuccess
                    )
                }
            }

            Text(
                text = chapter.title.get(language),
                style = MaterialTheme.typography.headlineMedium
            )

            SoftSectionCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(language, "Chapter Summary", "अध्याय सारांश"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandBlue
                    )
                    Text(
                        text = chapter.summary.get(language),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            SoftSectionCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Key Takeaways", "मुख्य बिंदु"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrandBlue
                    )
                    chapter.keyPoints.forEach { point ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = point.get(language),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (chapter.formulas.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DeepNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Functions, null, tint = Color(0xFF64B5F6))
                            Text(
                                text = tr(language, "Key Formulas & Rules", "प्रमुख सूत्र एवं नियम"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                        chapter.formulas.forEach { formula ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formula.get(language),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AmberContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = AmberStreak)
                    Column {
                        Text(
                            text = tr(language, "Exam Tip", "परीक्षा टिप"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = chapter.examTip.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("chapter_mark_complete_button")
                ) {
                    Icon(
                        imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (completed) {
                            tr(language, "Completed", "पूर्ण हुआ")
                        } else {
                            tr(language, "Mark Complete", "पूर्ण चिह्नित करें")
                        }
                    )
                }
                OutlinedButton(
                    onClick = {
                        val prompt = tr(
                            language,
                            "Explain '${chapter.title.en}' (${chapter.subject.en}) with one easy example and 2 important exam questions.",
                            "'${chapter.title.hi}' (${chapter.subject.hi}) को एक सरल उदाहरण और 2 महत्वपूर्ण परीक्षा प्रश्नों के साथ समझाएँ।"
                        )
                        onAskAi(prompt)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(language, "Ask AI", "AI से पूछें"))
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
