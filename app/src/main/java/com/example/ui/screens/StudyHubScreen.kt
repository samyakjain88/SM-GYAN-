package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.EditNote
import android.content.Intent
import com.example.core.PersonalizationEngine
import com.example.data.ExamReadinessSummary
import com.example.data.WeakTopicStat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PdfExporter
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.EducationalCatalog
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.QuizFilter
import com.example.data.StudyStream
import com.example.ui.components.Class10SyllabusSection
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyHubScreen(
    selectedTrack: MainTrack,
    selectedGovtCategory: GovtExamCategory,
    selectedBoard: BoardType,
    language: AppLanguage,
    chapterProgress: List<ChapterProgress>,
    offlineChapterIds: Set<String>,
    onSelectTrack: (MainTrack) -> Unit,
    onSelectGovtCategory: (GovtExamCategory) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenChapter: (ChapterNote) -> Unit,
    onToggleChapterComplete: (ChapterNote, ChapterProgress?) -> Unit,
    onToggleBookmark: (ChapterNote, ChapterProgress?) -> Unit,
    onToggleOffline: (String) -> Unit,
    onOpenPapers: () -> Unit,
    onStartTrackQuiz: (QuizFilter) -> Unit,
    initialSubjectFilter: String? = null,
    onClearSubjectFilter: () -> Unit = {},
    weakTopics: Map<String, WeakTopicStat> = emptyMap(),
    initialRoadmapView: Boolean = false,
    onHomeworkAssist: (String) -> Unit = {},
    examReadinessProvider: (GovtExamCategory) -> ExamReadinessSummary? = { null },
    modifier: Modifier = Modifier
) {
    var selectedClass by remember { mutableIntStateOf(10) }
    var selectedStream by remember { mutableStateOf(StudyStream.GENERAL) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var onlyOffline by remember { mutableStateOf(false) }
    var showRoadmap by remember(initialRoadmapView) { mutableStateOf(initialRoadmapView) }

    val progressMap = remember(chapterProgress) { chapterProgress.associateBy { it.chapterId } }
    val roadmapSteps = remember(selectedTrack, selectedClass, selectedBoard, chapterProgress, weakTopics, initialSubjectFilter) {
        PersonalizationEngine.buildSmartLearningPath(
            allChapters = ExtendedCatalog.allChaptersCombined,
            progressList = chapterProgress,
            weakTopics = weakTopics,
            selectedClass = selectedClass,
            selectedBoard = selectedBoard,
            track = selectedTrack,
            subjectFilter = initialSubjectFilter
        )
    }

    val filteredChapters = remember(
        selectedTrack, selectedClass, selectedGovtCategory, selectedStream, onlyBookmarked, onlyOffline, chapterProgress, offlineChapterIds, initialSubjectFilter
    ) {
        ExtendedCatalog.allChaptersCombined.filter { ch ->
            val trackMatch = when (selectedTrack) {
                MainTrack.SCHOOL -> ch.track == MainTrack.SCHOOL && ch.classLevel == selectedClass &&
                    (selectedClass <= 10 || selectedStream == StudyStream.GENERAL || ch.stream == StudyStream.GENERAL || ch.stream == selectedStream)
                MainTrack.MP_BOARD -> ch.track == MainTrack.MP_BOARD || (ch.track == MainTrack.SCHOOL && ch.classLevel == selectedClass)
                MainTrack.GOVT -> ch.track == MainTrack.GOVT && ch.govtCategory == selectedGovtCategory
            }
            val subjMatch = initialSubjectFilter.isNullOrBlank() ||
                ch.subject.en.contains(initialSubjectFilter, ignoreCase = true) ||
                (initialSubjectFilter == "Mathematics" && ch.subject.en.contains("Math", ignoreCase = true))
            val bmMatch = !onlyBookmarked || progressMap[ch.id]?.bookmarked == true
            val offMatch = !onlyOffline || ch.id in offlineChapterIds
            trackMatch && subjMatch && bmMatch && offMatch
        }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tr(language, "Learn Hub", "अध्ययन केंद्र"), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "${LocalizedStrings.boardLabel(selectedBoard, language)} • ${tr(language, "Sample & Revision Notes", "सैंपल व रिवीज़न नोट्स")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            if (!initialSubjectFilter.isNullOrBlank()) {
                item {
                    FilterChip(
                        selected = true,
                        onClick = onClearSubjectFilter,
                        label = { Text("$initialSubjectFilter ×") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            // Track Tabs
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MainTrack.entries.forEach { track ->
                        FilterChip(
                            selected = selectedTrack == track,
                            onClick = { onSelectTrack(track) },
                            label = { Text(LocalizedStrings.trackLabel(track, language)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("learn_track_${track.id}")
                        )
                    }
                }
            }

            // Track-specific filters
            if (selectedTrack == MainTrack.SCHOOL || selectedTrack == MainTrack.MP_BOARD) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        OutlinedButton(
                            onClick = { onHomeworkAssist(initialSubjectFilter ?: "Mathematics") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("study_hub_homework_btn")
                        ) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp), tint = BrandPurple)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                tr(
                                    language,
                                    "Class $selectedClass Homework Assistant (Step-by-Step)",
                                    "कक्षा $selectedClass होमवर्क सहायक (स्टेप-बाय-स्टेप)"
                                )
                            )
                        }
                        if (selectedClass >= 11 && selectedTrack == MainTrack.SCHOOL) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(StudyStream.GENERAL, StudyStream.PCM, StudyStream.PCB, StudyStream.COMMERCE, StudyStream.ARTS).forEach { st ->
                                    FilterChip(
                                        selected = selectedStream == st,
                                        onClick = { selectedStream = st },
                                        label = { Text(LocalizedStrings.streamLabel(st, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    val overview = ExtendedCatalog.allGovtOverviewsCombined.firstOrNull { it.category == selectedGovtCategory }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GovtExamCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedGovtCategory == cat,
                                    onClick = { onSelectGovtCategory(cat) },
                                    label = { Text(LocalizedStrings.govtExamLabel(cat, language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        if (overview != null) {
                            val readiness = examReadinessProvider(selectedGovtCategory)
                            val negMark = selectedGovtCategory.negativeMarkPerWrong
                            val negText = if (negMark > 0.0) {
                                tr(language, "Negative Marking: −$negMark", "नेगेटिव मार्किंग: −$negMark")
                            } else {
                                tr(language, "No Negative Marking", "कोई नेगेटिव मार्किंग नहीं")
                            }
                            SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(overview.title.get(language), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    ContentBadgePill(negText, isSample = negMark > 0.0)
                                }
                                Text(overview.stages.get(language), style = MaterialTheme.typography.bodySmall, color = BrandPurple)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(overview.eligibilityNote.get(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (readiness != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            tr(language, "Exam Readiness", "परीक्षा तैयारी"),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            "${readiness.readinessPercent}% (${readiness.completedChapters}/${readiness.totalChapters} ch • ${readiness.quizAttemptsCount} tests)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrandBlue
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { readiness.readinessPercent / 100f },
                                        color = if (readiness.readinessPercent >= 65) EmeraldSuccess else BrandBlue,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth().height(7.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                overview.syllabusTopics.forEach { topic ->
                                    Text("• ${topic.get(language)}", style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            val qf = runCatching { QuizFilter.valueOf(selectedGovtCategory.id) }.getOrDefault(QuizFilter.MIXED)
                                            onStartTrackQuiz(qf)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr(language, "Timed Mock Test", "मॉक टेस्ट"))
                                    }
                                    OutlinedButton(onClick = onOpenPapers, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr(language, "Sample Papers", "सैंपल पेपर"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick utility filters (Smart Path / Bookmarks / Offline)
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = showRoadmap,
                        onClick = { showRoadmap = !showRoadmap },
                        label = { Text(tr(language, "Smart Learning Path", "स्मार्ट लर्निंग पाथ")) },
                        leadingIcon = { Icon(Icons.Rounded.AltRoute, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("study_hub_roadmap_toggle")
                    )
                    FilterChip(
                        selected = onlyBookmarked,
                        onClick = { onlyBookmarked = !onlyBookmarked },
                        label = { Text(tr(language, "Bookmarked", "बुकमार्क")) },
                        leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = onlyOffline,
                        onClick = { onlyOffline = !onlyOffline },
                        label = { Text(tr(language, "Offline Saved", "ऑफ़लाइन")) },
                        leadingIcon = { Icon(Icons.Rounded.DownloadDone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            if (showRoadmap && !onlyBookmarked && !onlyOffline) {
                item {
                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                        Text(
                            text = tr(language, "Soft-Guided Roadmap (All chapters open)", "क्रमबद्ध रोडमैप (सभी अध्याय खुले हैं)"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = tr(
                                language,
                                "Study in the suggested sequence or jump to any topic anytime. Weak subjects from quizzes are flagged automatically.",
                                "सुझाए गए क्रम में पढ़ें या कभी भी किसी अध्याय पर जाएँ। क्विज़ के कमज़ोर विषय स्वतः चिह्नित होते हैं।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(roadmapSteps, key = { "roadmap_${it.chapter.id}" }) { step ->
                    val ch = step.chapter
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (step.isRecommendedNext) BrandBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (step.isRecommendedNext) 1.5.dp else 1.dp,
                            color = if (step.isRecommendedNext) BrandBlue else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(ch) }
                            .testTag("roadmap_step_${step.stepNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    step.completed -> EmeraldSuccess.copy(alpha = 0.16f)
                                    step.isRecommendedNext -> BrandBlue
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (step.completed) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                    } else {
                                        Text(
                                            text = "${step.stepNumber}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (step.isRecommendedNext) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = ch.subject.get(language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BrandPurple
                                    )
                                    if (step.isRecommendedNext) {
                                        ContentBadgePill(tr(language, "Recommended Next", "अगला अनुशंसित"), isSample = false)
                                    }
                                    if (step.isWeakSubject) {
                                        ContentBadgePill(
                                            tr(language, "Focus ${step.weakAccuracyPercent ?: 0}%", "फ़ोकस ${step.weakAccuracyPercent ?: 0}%"),
                                            isSample = true
                                        )
                                    }
                                }
                                Text(
                                    text = ch.title.get(language),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${ch.estimatedMinutes} min • ${ch.formulas.size} ${tr(language, "formulas", "सूत्र")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Class 10 Interactive Syllabus Tracker
            if ((selectedTrack == MainTrack.SCHOOL || selectedTrack == MainTrack.MP_BOARD) && selectedClass == 10 && !onlyBookmarked && !onlyOffline) {
                item {
                    Class10SyllabusSection(
                        language = language,
                        chapterProgress = chapterProgress,
                        onToggleChapterComplete = onToggleChapterComplete,
                        onOpenChapter = onOpenChapter,
                        onPracticeQuiz = { onStartTrackQuiz(QuizFilter.MP_BOARD) }
                    )
                }
            }

            // MP Board Blueprint Snapshot
            if (selectedTrack == MainTrack.MP_BOARD) {
                item {
                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(language, "MP Board Special & Sample Blueprint", "एमपी बोर्ड विशेष व सैंपल ब्लूप्रिंट"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            ContentBadgePill(tr(language, "Sample", "सैंपल"), isSample = true)
                        }
                        Text(
                            tr(
                                language,
                                "Never rely on unverified exam dates. Model papers below are practice samples.",
                                "असत्यापित परीक्षा तिथियों पर निर्भर न रहें। नीचे दिए गए मॉडल पेपर केवल अभ्यास हेतु सैंपल हैं।"
                            ),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(onClick = onOpenPapers, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(language, "Open Model & Sample Papers", "मॉडल व सैंपल पेपर खोलें"))
                        }
                    }
                }
                items(EducationalCatalog.mpBoardBlueprints.filter { it.classLevel == selectedClass }.take(4), key = { it.id }) { bp ->
                    SoftSectionCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${bp.subject.get(language)} • ${bp.unitName.get(language)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                            Text("${bp.marks} M", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                        }
                        Text(bp.questionBreakdown.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Chapter Notes List
            if (filteredChapters.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Description,
                        title = tr(language, "No chapters match this filter", "इस फ़िल्टर में कोई अध्याय नहीं"),
                        subtitle = tr(language, "Try clearing filters or switching class/stream.", "फ़िल्टर हटाएँ या कक्षा/संकाय बदलें।")
                    )
                }
            } else {
                items(filteredChapters, key = { it.id }) { chapter ->
                    val prog = progressMap[chapter.id]
                    val isDone = prog?.completed == true
                    val isBm = prog?.bookmarked == true
                    val isOff = chapter.id in offlineChapterIds

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(chapter) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ContentBadgePill(chapter.subject.get(language))
                                    if (chapter.isSampleContent) ContentBadgePill(tr(language, "Sample", "सैंपल"), isSample = true)
                                }
                                Row {
                                    IconButton(onClick = { onToggleOffline(chapter.id) }) {
                                        Icon(
                                            imageVector = if (isOff) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                            contentDescription = "Save offline",
                                            tint = if (isOff) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleBookmark(chapter, prog) }) {
                                        Icon(
                                            imageVector = if (isBm) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (isBm) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Ch ${chapter.chapterNumber}: ${chapter.title.get(language)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = chapter.summary.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) EmeraldSuccess else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(if (isDone) tr(language, "Completed", "पूर्ण") else tr(language, "Tap to read", "पढ़ने हेतु टैप करें"), style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${chapter.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterNoteDetailScreen(
    chapter: ChapterNote,
    progress: ChapterProgress?,
    isOfflineSaved: Boolean,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onToggleCompleted: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleOffline: () -> Unit,
    onReportIssue: (String) -> Unit,
    onAskAi: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showReportDialog by remember { mutableStateOf(false) }

    val fullText = remember(chapter, language) {
        buildString {
            appendLine(chapter.summary.get(language))
            appendLine("\nKEY POINTS:")
            chapter.keyPoints.forEach { appendLine("• ${it.get(language)}") }
            if (chapter.formulas.isNotEmpty()) {
                appendLine("\nFORMULAS / RULES:")
                chapter.formulas.forEach { appendLine("• ${it.get(language)}") }
            }
            appendLine("\nEXAM TIP:\n${chapter.examTip.get(language)}")
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleOffline) {
                        Icon(
                            imageVector = if (isOfflineSaved) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = "Offline save",
                            tint = if (isOfflineSaved) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (progress?.bookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (progress?.bookmarked == true) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        val shareMsg = "SM GYAN Study Note\n${chapter.subject.get(language)} — Ch ${chapter.chapterNumber}: ${chapter.title.get(language)}\n\n$fullText"
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, tr(language, "Share Study Note", "स्टडी नोट शेयर करें")))
                    }, modifier = Modifier.testTag("chapter_share_note_btn")) {
                        Icon(Icons.Rounded.Share, contentDescription = tr(language, "Share note", "नोट शेयर करें"), tint = BrandPurple)
                    }
                    IconButton(onClick = {
                        PdfExporter.exportAndShareNotePdf(
                            context = context,
                            title = chapter.title.get(language),
                            subtitle = "${chapter.subject.get(language)} • Ch ${chapter.chapterNumber}",
                            bodyText = fullText
                        )
                    }) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF", tint = BrandBlue)
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContentBadgePill(chapter.subject.get(language))
                    if (chapter.isSampleContent) ContentBadgePill(tr(language, "Sample Content", "सैंपल सामग्री"), isSample = true)
                }
                Text(
                    text = "Ch ${chapter.chapterNumber}: ${chapter.title.get(language)}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                SoftSectionCard {
                    Text(tr(language, "Summary", "सारांश"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(chapter.summary.get(language), style = MaterialTheme.typography.bodyMedium)
                }
                SoftSectionCard {
                    Text(tr(language, "Key Revision Points", "मुख्य रिवीज़न बिंदु"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    chapter.keyPoints.forEach { kp ->
                        Text("• ${kp.get(language)}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
                if (chapter.formulas.isNotEmpty()) {
                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Functions, contentDescription = null, tint = BrandPurple)
                            Text(tr(language, "Formulas & Rules", "सूत्र एवं नियम"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        chapter.formulas.forEach { f ->
                            Text("• ${f.get(language)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
                SoftSectionCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = BrandBlue)
                        Text(tr(language, "Exam Tip", "परीक्षा टिप"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(chapter.examTip.get(language), style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = onToggleCompleted,
                    colors = ButtonDefaults.buttonColors(containerColor = if (progress?.completed == true) EmeraldSuccess else BrandBlue, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (progress?.completed == true) tr(language, "Completed ✓", "पूर्ण ✓") else tr(language, "Mark Chapter Complete (+25 XP)", "अध्याय पूर्ण चिह्नित करें (+25 XP)"))
                }
                OutlinedButton(
                    onClick = { onAskAi("Explain '${chapter.title.en}' (${chapter.subject.en}) step by step with 2 exam examples.") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandPurple)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(language, "Ask AI Teacher About This Chapter", "AI गुरु से यह अध्याय समझें"))
                }
                TextButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(language, "Report Incorrect Info", "त्रुटि की रिपोर्ट करें"))
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showReportDialog) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(tr(language, "Report Note Issue", "नोट त्रुटि रिपोर्ट")) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(tr(language, "What needs correction?", "क्या सुधारना चाहिए?")) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onReportIssue(reason.ifBlank { "Needs review" })
                    showReportDialog = false
                }) { Text(tr(language, "Submit", "भेजें")) }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text(tr(language, "Cancel", "रद्द करें")) }
            }
        )
    }
}
