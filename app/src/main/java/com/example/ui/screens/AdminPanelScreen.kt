package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AdminConfig
import com.example.data.AdminAnnouncement
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.ContentProvenance
import com.example.data.CustomAdminLesson
import com.example.data.CustomTestSeries
import com.example.data.ExtendedCatalog
import com.example.data.ImportantQuestionItem
import com.example.data.ImportantQuestionType
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.QuestionReport
import com.example.data.UserFeedbackItem
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    signedInEmail: String?,
    language: AppLanguage,
    announcements: List<AdminAnnouncement>,
    customLessons: List<CustomAdminLesson>,
    customQuestions: List<ImportantQuestionItem>,
    customTestSeries: List<CustomTestSeries>,
    reports: List<QuestionReport>,
    aiUsageToday: Int,
    dailyAiLimit: Int,
    completedChaptersCount: Int,
    quizAttemptsCount: Int,
    onUpdateDailyAiLimit: (Int) -> Unit,
    onAddOrUpdateQuestion: (
        existingId: String?,
        board: BoardType,
        classLevel: Int,
        subject: String,
        chapter: String,
        type: ImportantQuestionType,
        questionText: String,
        answerText: String,
        explanationText: String,
        marks: Int,
        provenance: ContentProvenance,
        sourceLabel: String,
        sourceYear: Int?,
        mcqOptions: List<String>,
        correctIndex: Int
    ) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onAddOrUpdateTestSeries: (
        existingId: String?,
        title: String,
        category: String,
        classLevel: Int,
        durationMinutes: Int,
        questionIds: List<String>,
        sourceAttribution: String
    ) -> Unit,
    onDeleteTestSeries: (String) -> Unit,
    onAddAnnouncement: (title: String, body: String, audience: String, isPremium: Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onAddLesson: (title: String, subject: String, track: String, classLevel: Int, summary: String, isPremium: Boolean) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onToggleReportResolved: (String) -> Unit,
    feedbackItems: List<UserFeedbackItem> = emptyList(),
    onToggleFeedbackResolved: (String) -> Unit = {},
    onDeleteFeedback: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isAuthorized = AdminConfig.isAdminEmail(signedInEmail)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = tr(language, "Admin Panel", "एडमिन पैनल"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = tr(language, "Allowlist-Gated Management (Local Unlimited Drafts)", "अनुमति-सूची नियंत्रित प्रबंधन (असीमित लोकल ड्राफ्ट)"),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandPurple
                    )
                }
            }

            if (!isAuthorized) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Lock,
                        title = tr(language, "Access Restricted", "पहुंच प्रतिबंधित"),
                        subtitle = tr(
                            language,
                            "Admin Panel is restricted to authorized administrators only. Sign in with an allowlisted admin Google account.",
                            "एडमिन पैनल केवल अधिकृत प्रशासकों के लिए उपलब्ध है। कृपया अधिकृत Google खाते से साइन इन करें।"
                        )
                    )
                }
                return@Column
            }

            var tabIdx by remember { mutableIntStateOf(0) }
            ScrollableTabRow(selectedTabIndex = tabIdx, edgePadding = 8.dp) {
                Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text(tr(language, "Stats & AI Quota", "आँकड़े व AI सीमा")) })
                Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text(tr(language, "Questions", "प्रश्न बैंक")) })
                Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text(tr(language, "Test Series", "टेस्ट सीरीज़")) })
                Tab(selected = tabIdx == 3, onClick = { tabIdx = 3 }, text = { Text(tr(language, "Lessons", "पाठ")) })
                Tab(selected = tabIdx == 4, onClick = { tabIdx = 4 }, text = { Text(tr(language, "Notices", "सूचनाएँ")) })
                Tab(selected = tabIdx == 5, onClick = { tabIdx = 5 }, text = { Text(tr(language, "Reports", "रिपोर्ट")) })
                Tab(selected = tabIdx == 6, onClick = { tabIdx = 6 }, text = { Text(tr(language, "Feedback", "फ़ीडबैक")) })
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ContentBadgePill(
                        tr(
                            language,
                            "Local Drafts • Original/Licensed content stays separate from AI Practice",
                            "लोकल ड्राफ्ट • मूल/लाइसेंस सामग्री AI अभ्यास से अलग टैग रहती है"
                        ),
                        isSample = true
                    )
                }

                when (tabIdx) {
                    // Tab 0: Stats & Configurable Daily AI Limit
                    0 -> {
                        item {
                            var sliderLimit by remember(dailyAiLimit) { mutableFloatStateOf(dailyAiLimit.toFloat()) }
                            SoftSectionCard {
                                Text(
                                    text = tr(language, "Daily AI Usage Limit", "दैनिक AI उपयोग सीमा"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "AI requests are never claimed unlimited. Adjust the daily cap within your Firebase AI Logic quota and budget.",
                                        "AI अनुरोधों को कभी असीमित नहीं बताया जाता। अपने Firebase कोटा और बजट के अनुसार दैनिक सीमा तय करें।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${sliderLimit.toInt()} ${tr(language, "requests / day", "अनुरोध / दिन")} (Used today: $aiUsageToday)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandBlue
                                )
                                Slider(
                                    value = sliderLimit,
                                    onValueChange = { sliderLimit = it },
                                    valueRange = 5f..200f
                                )
                                Button(
                                    onClick = { onUpdateDailyAiLimit(sliderLimit.toInt()) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_save_ai_limit_btn")
                                ) {
                                    Text(tr(language, "Save Daily AI Limit", "AI सीमा सहेजें"))
                                }
                            }
                        }
                        item {
                            val originalCount = customQuestions.count { it.provenance != ContentProvenance.AI_PRACTICE }
                            val aiCount = customQuestions.count { it.provenance == ContentProvenance.AI_PRACTICE }
                            SoftSectionCard {
                                Text(
                                    text = tr(language, "Usage Snapshot (This Device)", "बेसिक उपयोग सारांश"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                AdminStatRow(tr(language, "Bundled Chapters", "उपलब्ध अध्याय"), "${ExtendedCatalog.allChaptersCombined.size}")
                                AdminStatRow(tr(language, "Original/Licensed Qs (Local)", "मूल/लाइसेंस प्रश्न"), "$originalCount")
                                AdminStatRow(tr(language, "AI Practice Qs (Separate)", "AI अभ्यास प्रश्न (अलग)"), "$aiCount")
                                AdminStatRow(tr(language, "Custom Test Series", "कस्टम टेस्ट सीरीज़"), "${customTestSeries.size}")
                                AdminStatRow(tr(language, "Custom Draft Lessons", "कस्टम पाठ ड्राफ्ट"), "${customLessons.size}")
                                AdminStatRow(tr(language, "AI Requests Today", "आज के AI प्रश्न"), "$aiUsageToday / $dailyAiLimit")
                                AdminStatRow(tr(language, "Chapters Completed", "पूर्ण अध्याय"), "$completedChaptersCount")
                                AdminStatRow(tr(language, "Quiz Attempts", "क्विज़ प्रयास"), "$quizAttemptsCount")
                                AdminStatRow(tr(language, "Open Reports", "खुली रिपोर्ट्स"), "${reports.count { it.status == "OPEN" }}")
                            }
                        }
                    }

                    // Tab 1: Original / Licensed & Verified PYQ Question CRUD
                    1 -> {
                        item {
                            var editingId by remember { mutableStateOf<String?>(null) }
                            var qBoard by remember { mutableStateOf(BoardType.MP_BOARD) }
                            var qClass by remember { mutableIntStateOf(10) }
                            var qType by remember { mutableStateOf(ImportantQuestionType.SHORT_ANSWER) }
                            var qProv by remember { mutableStateOf(ContentProvenance.ORIGINAL_LICENSED) }
                            var qSubject by remember { mutableStateOf("Mathematics") }
                            var qChapter by remember { mutableStateOf("") }
                            var qPrompt by remember { mutableStateOf("") }
                            var qAnswer by remember { mutableStateOf("") }
                            var qExp by remember { mutableStateOf("") }
                            var qMarks by remember { mutableStateOf("2") }
                            var qSource by remember { mutableStateOf("") }
                            var qYear by remember { mutableStateOf("") }
                            var optA by remember { mutableStateOf("") }
                            var optB by remember { mutableStateOf("") }
                            var optC by remember { mutableStateOf("") }
                            var optD by remember { mutableStateOf("") }
                            var correctIdx by remember { mutableIntStateOf(0) }

                            val originalList = customQuestions.filter { it.provenance != ContentProvenance.AI_PRACTICE }
                            val aiList = customQuestions.filter { it.provenance == ContentProvenance.AI_PRACTICE }

                            SoftSectionCard {
                                Text(
                                    text = if (editingId == null) tr(language, "Add Original / Licensed Question", "नया मूल / लाइसेंस प्रश्न जोड़ें")
                                    else tr(language, "Edit Question", "प्रश्न संपादित करें"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BoardType.entries.forEach { b ->
                                        FilterChip(selected = qBoard == b, onClick = { qBoard = b }, label = { Text(LocalizedStrings.boardLabel(b, language)) }, modifier = Modifier.heightIn(min = 48.dp))
                                    }
                                    (6..12).forEach { c ->
                                        FilterChip(selected = qClass == c, onClick = { qClass = c }, label = { Text("$c") }, modifier = Modifier.heightIn(min = 48.dp))
                                    }
                                }
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ImportantQuestionType.entries.forEach { t ->
                                        FilterChip(selected = qType == t, onClick = { qType = t }, label = { Text(questionTypeLabel(t, language)) }, modifier = Modifier.heightIn(min = 48.dp))
                                    }
                                }
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(ContentProvenance.ORIGINAL_LICENSED, ContentProvenance.VERIFIED_PYQ).forEach { p ->
                                        FilterChip(
                                            selected = qProv == p,
                                            onClick = { qProv = p },
                                            label = { Text(if (p == ContentProvenance.VERIFIED_PYQ) "Verified PYQ" else "Original / Licensed") },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = qSubject, onValueChange = { qSubject = it }, label = { Text(tr(language, "Subject", "विषय")) }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = qChapter, onValueChange = { qChapter = it }, label = { Text(tr(language, "Chapter", "अध्याय")) }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text(tr(language, "Question", "प्रश्न")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = qAnswer, onValueChange = { qAnswer = it }, label = { Text(tr(language, "Answer", "उत्तर")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = qExp, onValueChange = { qExp = it }, label = { Text(tr(language, "Explanation / Tip", "व्याख्या / टिप")) }, modifier = Modifier.fillMaxWidth())
                                if (qType == ImportantQuestionType.MCQ) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("A") }, singleLine = true, modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("B") }, singleLine = true, modifier = Modifier.weight(1f))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("C") }, singleLine = true, modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("D") }, singleLine = true, modifier = Modifier.weight(1f))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                                            FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $lbl") }, modifier = Modifier.heightIn(min = 48.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = qMarks, onValueChange = { qMarks = it }, label = { Text(tr(language, "Marks", "अंक")) }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = qYear, onValueChange = { qYear = it }, label = { Text(tr(language, "PYQ Year (optional)", "PYQ वर्ष")) }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = qSource, onValueChange = { qSource = it }, label = { Text(tr(language, "Source / License Attribution", "स्रोत / लाइसेंस नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (qPrompt.isNotBlank() && qAnswer.isNotBlank()) {
                                                onAddOrUpdateQuestion(
                                                    editingId,
                                                    qBoard,
                                                    qClass,
                                                    qSubject,
                                                    qChapter,
                                                    qType,
                                                    qPrompt,
                                                    qAnswer,
                                                    qExp,
                                                    qMarks.toIntOrNull() ?: 2,
                                                    qProv,
                                                    qSource,
                                                    qYear.toIntOrNull(),
                                                    if (qType == ImportantQuestionType.MCQ) listOf(optA, optB, optC, optD) else emptyList(),
                                                    correctIdx
                                                )
                                                editingId = null
                                                qPrompt = ""
                                                qAnswer = ""
                                                qExp = ""
                                                qSource = ""
                                                qYear = ""
                                                optA = ""; optB = ""; optC = ""; optD = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_save_question_btn")
                                    ) {
                                        Text(if (editingId == null) tr(language, "Save Question", "प्रश्न सहेजें") else tr(language, "Update Question", "अपडेट करें"))
                                    }
                                    if (editingId != null) {
                                        OutlinedButton(onClick = { editingId = null; qPrompt = ""; qAnswer = ""; qExp = "" }, modifier = Modifier.heightIn(min = 48.dp)) {
                                            Text(tr(language, "Cancel", "रद्द"))
                                        }
                                    }
                                }
                            }

                            if (originalList.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(tr(language, "Original / Licensed / Verified (${originalList.size})", "मूल / लाइसेंस / सत्यापित (${originalList.size})"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    originalList.forEach { q ->
                                        AdminQuestionCard(
                                            q = q,
                                            language = language,
                                            onEdit = {
                                                editingId = q.id
                                                qBoard = q.board
                                                qClass = q.classLevel
                                                qType = q.type
                                                qProv = q.provenance
                                                qSubject = q.subject.en
                                                qChapter = q.chapter.en
                                                qPrompt = q.question.en
                                                qAnswer = q.answer.en
                                                qExp = q.explanation.en
                                                qMarks = q.marks.toString()
                                                qSource = q.sourceLabel
                                                qYear = q.sourceYear?.toString().orEmpty()
                                                optA = q.options.getOrNull(0)?.en.orEmpty()
                                                optB = q.options.getOrNull(1)?.en.orEmpty()
                                                optC = q.options.getOrNull(2)?.en.orEmpty()
                                                optD = q.options.getOrNull(3)?.en.orEmpty()
                                                correctIdx = q.correctIndex
                                            },
                                            onDelete = { onDeleteQuestion(q.id) }
                                        )
                                    }
                                }
                            }
                            if (aiList.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(tr(language, "AI Practice Questions — Kept Separate (${aiList.size})", "AI अभ्यास प्रश्न — अलग (${aiList.size})"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    aiList.forEach { q ->
                                        AdminQuestionCard(
                                            q = q,
                                            language = language,
                                            onEdit = {
                                                editingId = q.id
                                                qBoard = q.board
                                                qClass = q.classLevel
                                                qType = q.type
                                                qProv = ContentProvenance.ORIGINAL_LICENSED
                                                qSubject = q.subject.en
                                                qChapter = q.chapter.en
                                                qPrompt = q.question.en
                                                qAnswer = q.answer.en
                                                qExp = q.explanation.en
                                                qMarks = q.marks.toString()
                                                qSource = q.sourceLabel
                                                qYear = q.sourceYear?.toString().orEmpty()
                                            },
                                            onDelete = { onDeleteQuestion(q.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab 2: Custom Test Series Manager
                    2 -> {
                        item {
                            var sTitle by remember { mutableStateOf("") }
                            var sCategory by remember { mutableStateOf("MP_BOARD") }
                            var sClass by remember { mutableStateOf("10") }
                            var sDuration by remember { mutableStateOf("15") }
                            var sSource by remember { mutableStateOf("") }
                            val eligibleMcqs = customQuestions.filter { it.type == ImportantQuestionType.MCQ && it.provenance != ContentProvenance.AI_PRACTICE }

                            SoftSectionCard {
                                Text(tr(language, "Create Original / Licensed Test Series", "मूल / लाइसेंस टेस्ट सीरीज़ बनाएँ"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = sTitle, onValueChange = { sTitle = it }, label = { Text(tr(language, "Series Title", "सीरीज़ का नाम")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = sCategory, onValueChange = { sCategory = it }, label = { Text(tr(language, "Category", "श्रेणी")) }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = sDuration, onValueChange = { sDuration = it }, label = { Text(tr(language, "Minutes", "मिनट")) }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = sSource, onValueChange = { sSource = it }, label = { Text(tr(language, "Source / License Note", "स्रोत / लाइसेंस")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tr(
                                        language,
                                        "Links ${eligibleMcqs.size} Original/Licensed MCQ(s) from your Question Bank tab.",
                                        "आपके प्रश्न बैंक से ${eligibleMcqs.size} मूल/लाइसेंस MCQ जोड़ता है।"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (sTitle.isNotBlank()) {
                                            onAddOrUpdateTestSeries(
                                                null,
                                                sTitle,
                                                sCategory,
                                                sClass.toIntOrNull() ?: 10,
                                                sDuration.toIntOrNull() ?: 15,
                                                eligibleMcqs.map { it.id },
                                                sSource
                                            )
                                            sTitle = ""
                                            sSource = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_save_series_btn")
                                ) {
                                    Text(tr(language, "Save Test Series", "टेस्ट सीरीज़ सहेजें"))
                                }
                            }
                        }
                        items(customTestSeries, key = { it.id }) { ts ->
                            SoftSectionCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ts.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${ts.category} • ${ts.durationMinutes} min • ${ts.questionIds.size} Qs • ${ts.sourceAttribution}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteTestSeries(ts.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete series", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }

                    // Tab 3: Lessons (preserved)
                    3 -> {
                        item {
                            var title by remember { mutableStateOf("") }
                            var subject by remember { mutableStateOf("Science") }
                            var summary by remember { mutableStateOf("") }
                            var isPrem by remember { mutableStateOf(false) }

                            SoftSectionCard {
                                Text(tr(language, "Add Lesson Draft", "नया पाठ ड्राफ्ट जोड़ें"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr(language, "Lesson Title", "पाठ शीर्षक")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text(tr(language, "Subject", "विषय")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text(tr(language, "Short Summary / Notes", "संक्षिप्त नोट्स")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isPrem, onCheckedChange = { isPrem = it })
                                    Text(tr(language, "Mark as Premium Flag (Preview Only)", "प्रीमियम फ़्लैग (केवल प्रीव्यू)"))
                                }
                                Button(
                                    onClick = {
                                        if (title.isNotBlank()) {
                                            onAddLesson(title, subject, "SCHOOL", 10, summary, isPrem)
                                            title = ""
                                            summary = ""
                                            isPrem = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text(tr(language, "Save Draft Lesson", "ड्राफ्ट सहेजें")) }
                            }
                        }

                        items(customLessons, key = { it.id }) { lesson ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lesson.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${lesson.subject} • Class ${lesson.classLevel} • Original Draft", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (lesson.summary.isNotBlank()) Text(lesson.summary, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { onDeleteLesson(lesson.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete lesson", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }

                    // Tab 4: Notices (preserved)
                    4 -> {
                        item {
                            var aTitle by remember { mutableStateOf("") }
                            var aBody by remember { mutableStateOf("") }
                            SoftSectionCard {
                                Text(tr(language, "Publish Local Announcement", "स्थानीय सूचना प्रकाशित करें"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = aTitle, onValueChange = { aTitle = it }, label = { Text(tr(language, "Headline", "शीर्षक")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = aBody, onValueChange = { aBody = it }, label = { Text(tr(language, "Message", "संदेश")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (aTitle.isNotBlank() && aBody.isNotBlank()) {
                                            onAddAnnouncement(aTitle, aBody, "ALL", false)
                                            aTitle = ""
                                            aBody = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text(tr(language, "Publish to Dashboard", "डैशबोर्ड पर दिखाएँ")) }
                            }
                        }
                        items(announcements, key = { it.id }) { ann ->
                            SoftSectionCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(ann.body, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete notice", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }

                    // Tab 5: Reports (preserved)
                    5 -> {
                        if (reports.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AdminPanelSettings,
                                    title = tr(language, "No reported issues", "कोई रिपोर्ट प्राप्त नहीं"),
                                    subtitle = tr(language, "Reports submitted from chapters or quizzes appear here.", "छात्रों द्वारा भेजी गई रिपोर्ट यहाँ दिखेंगी।")
                                )
                            }
                        } else {
                            items(reports, key = { it.id }) { rep ->
                                SoftSectionCard {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rep.itemTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(rep.reason, style = MaterialTheme.typography.bodySmall)
                                        }
                                        TextButton(onClick = { onToggleReportResolved(rep.id) }) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = if (rep.status == "RESOLVED") EmeraldSuccess else MaterialTheme.colorScheme.outline)
                                            Spacer(modifier = Modifier.padding(2.dp))
                                            Text(rep.status)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 6: Feedback & AI Error Queue
                    6 -> {
                        if (feedbackItems.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AdminPanelSettings,
                                    title = tr(language, "No feedback yet", "अभी कोई फ़ीडबैक नहीं"),
                                    subtitle = tr(language, "User feedback and flagged AI answers appear here.", "छात्रों का फ़ीडबैक व रिपोर्ट किए गए AI उत्तर यहाँ दिखेंगे।")
                                )
                            }
                        } else {
                            items(feedbackItems, key = { it.id }) { fb ->
                                SoftSectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            ContentBadgePill(fb.category, isAi = fb.category == "AI_ERROR")
                                            Text(fb.message, style = MaterialTheme.typography.bodyMedium)
                                            if (fb.relatedContext.isNotBlank()) {
                                                Text(
                                                    fb.relatedContext,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row {
                                            TextButton(onClick = { onToggleFeedbackResolved(fb.id) }) {
                                                Text(fb.status)
                                            }
                                            IconButton(onClick = { onDeleteFeedback(fb.id) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete feedback", tint = CoralError)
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
    }
}

@Composable
private fun AdminQuestionCard(
    q: ImportantQuestionItem,
    language: AppLanguage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    SoftSectionCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProvenanceBadge(q.provenance, q.sourceYear, language)
                    ContentBadgePill(questionTypeLabel(q.type, language))
                }
                Text(q.question.get(language), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(q.sourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit question", tint = BrandBlue)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete question", tint = CoralError)
                }
            }
        }
    }
}

@Composable
private fun AdminStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
    }
}
