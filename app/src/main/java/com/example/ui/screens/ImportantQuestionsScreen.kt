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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.ContentProvenance
import com.example.data.ImportantQuestionItem
import com.example.data.ImportantQuestionType
import com.example.data.ImportantQuestionsCatalog
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.SavedRevisionQuestion
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.FormattedAiText
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportantQuestionsScreen(
    language: AppLanguage,
    isOnline: Boolean,
    initialBoard: BoardType,
    initialClass: Int,
    customQuestions: List<ImportantQuestionItem>,
    savedRevisionQuestions: List<SavedRevisionQuestion>,
    aiState: AiTaskState,
    aiUsageToday: Int,
    aiDailyLimit: Int,
    onToggleLanguage: () -> Unit,
    onGenerateAiQuestions: (board: BoardType, classLevel: Int, subject: String, chapter: String) -> Unit,
    onToggleSaveQuestion: (sourceId: String, subject: String, prompt: String, answer: String, provenance: ContentProvenance) -> Unit,
    onDeleteSavedQuestion: (String) -> Unit,
    onOpenPapers: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Bank, 1 = Saved
    var boardFilter by remember { mutableStateOf<BoardType?>(null) } // null = All
    var classFilter by remember { mutableStateOf<Int?>(initialClass) } // null = All
    var typeFilter by remember { mutableStateOf<ImportantQuestionType?>(null) }
    var subjectQuery by remember { mutableStateOf("") }

    var aiBoard by remember { mutableStateOf(initialBoard) }
    var aiClass by remember { mutableIntStateOf(initialClass.coerceIn(9, 12)) }
    var aiSubject by remember { mutableStateOf("Science") }
    var aiChapter by remember { mutableStateOf("") }

    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    val mcqChoiceMap = remember { mutableStateMapOf<String, Int>() }
    val savedSourceIds = remember(savedRevisionQuestions) { savedRevisionQuestions.map { it.sourceId }.toSet() }

    val allItems = remember(customQuestions) {
        customQuestions + ImportantQuestionsCatalog.bundledItems
    }

    val filtered = remember(allItems, boardFilter, classFilter, typeFilter, subjectQuery) {
        val q = subjectQuery.trim().lowercase()
        allItems.filter { item ->
            val okBoard = boardFilter == null || item.board == boardFilter
            val okClass = classFilter == null || item.classLevel == classFilter
            val okType = typeFilter == null || item.type == typeFilter
            val okSubj = q.isEmpty() ||
                item.subject.en.lowercase().contains(q) ||
                item.subject.hi.lowercase().contains(q) ||
                item.chapter.en.lowercase().contains(q) ||
                item.chapter.hi.lowercase().contains(q) ||
                item.question.en.lowercase().contains(q) ||
                item.question.hi.lowercase().contains(q)
            okBoard && okClass && okType && okSubj
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 780.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("imp_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = tr(language, "Important Questions", "महत्वपूर्ण प्रश्न"),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = tr(language, "Practice Bank • Clear Source Labels", "अभ्यास बैंक • स्पष्ट स्रोत टैग"),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandPurple
                        )
                    }
                }
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(tr(language, "Questions (${filtered.size})", "प्रश्न (${filtered.size})")) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(tr(language, "Saved (${savedRevisionQuestions.size})", "सहेजे गए (${savedRevisionQuestions.size})")) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Honest labeling notice + Exam papers shortcut
                    item {
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = tr(
                                            language,
                                            "AI questions are practice only (not guaranteed in exams). Verify dates/papers on official board portals.",
                                            "AI प्रश्न केवल अभ्यास हेतु हैं (परीक्षा में आने की गारंटी नहीं)। आधिकारिक पेपर व तिथियाँ बोर्ड पोर्टल पर जाँचें।"
                                        ),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                IconButton(onClick = onOpenPapers, modifier = Modifier.testTag("imp_open_papers_btn")) {
                                    Icon(Icons.Rounded.Description, contentDescription = "Model Papers", tint = BrandBlue)
                                }
                            }
                        }
                    }

                    // Filters
                    item {
                        SoftSectionCard {
                            Text(tr(language, "Filter by Board, Class & Type", "बोर्ड, कक्षा व प्रकार चुनें"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = boardFilter == null,
                                    onClick = { boardFilter = null },
                                    label = { Text(tr(language, "All Boards", "सभी बोर्ड")) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                BoardType.entries.forEach { b ->
                                    FilterChip(
                                        selected = boardFilter == b,
                                        onClick = { boardFilter = b },
                                        label = { Text(LocalizedStrings.boardLabel(b, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = classFilter == null,
                                    onClick = { classFilter = null },
                                    label = { Text(tr(language, "All Classes", "सभी कक्षाएँ")) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                (1..12).forEach { c ->
                                    FilterChip(
                                        selected = classFilter == c,
                                        onClick = { classFilter = c },
                                        label = { Text(tr(language, "Class $c", "कक्षा $c")) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = typeFilter == null,
                                    onClick = { typeFilter = null },
                                    label = { Text(tr(language, "All Types", "सभी प्रकार")) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                ImportantQuestionType.entries.forEach { t ->
                                    FilterChip(
                                        selected = typeFilter == t,
                                        onClick = { typeFilter = t },
                                        label = { Text(questionTypeLabel(t, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = subjectQuery,
                                onValueChange = { subjectQuery = it },
                                label = { Text(tr(language, "Search subject, chapter or keyword", "विषय, अध्याय या प्रश्न खोजें")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // AI Important Question Generator
                    item {
                        SoftSectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, "AI Practice Question Generator", "AI अभ्यास प्रश्न जनरेटर"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                ContentBadgePill("$aiUsageToday ${tr(language, "today", "आज")}", isAi = true)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BoardType.entries.forEach { b ->
                                    FilterChip(
                                        selected = aiBoard == b,
                                        onClick = { aiBoard = b },
                                        label = { Text(LocalizedStrings.boardLabel(b, language)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                (1..12).forEach { c ->
                                    FilterChip(
                                        selected = aiClass == c,
                                        onClick = { aiClass = c },
                                        label = { Text("$c") },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = aiSubject,
                                    onValueChange = { aiSubject = it },
                                    label = { Text(tr(language, "Subject", "विषय")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = aiChapter,
                                    onValueChange = { aiChapter = it },
                                    label = { Text(tr(language, "Chapter", "अध्याय")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onGenerateAiQuestions(aiBoard, aiClass, aiSubject, aiChapter.ifBlank { "Key Concepts" })
                                },
                                enabled = isOnline && aiState !is AiTaskState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generate_imp_questions_btn")
                            ) {
                                if (aiState is AiTaskState.Loading) {
                                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tr(language, "Generating…", "बनाया जा रहा है…"))
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr(language, "Generate 5 Practice Questions", "5 अभ्यास प्रश्न बनाएँ"))
                                }
                            }
                            when (aiState) {
                                is AiTaskState.Success -> {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(aiState.text, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                }
                                is AiTaskState.Error -> {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ErrorStateBanner(
                                        message = aiState.message,
                                        retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                                        onRetry = {
                                            onGenerateAiQuestions(aiBoard, aiClass, aiSubject, aiChapter.ifBlank { "Key Concepts" })
                                        }
                                    )
                                }
                                else -> Unit
                            }
                        }
                    }

                    // Question Cards
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.MenuBook,
                                title = tr(language, "No matching questions", "कोई मेल खाता प्रश्न नहीं मिला"),
                                subtitle = tr(language, "Clear a filter above or generate AI practice questions for this chapter.", "ऊपर फ़िल्टर बदलें या इस अध्याय के लिए AI अभ्यास प्रश्न बनाएँ।")
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            val isSaved = item.id in savedSourceIds
                            val isExpanded = expandedMap[item.id] ?: false
                            val pickedOption = mcqChoiceMap[item.id]

                            SoftSectionCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlowRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ContentBadgePill(questionTypeLabel(item.type, language))
                                        ProvenanceBadge(item.provenance, item.sourceYear, language)
                                        ContentBadgePill("${item.marks}M")
                                    }
                                    IconButton(
                                        onClick = {
                                            val ans = buildString {
                                                append(item.answer.get(language))
                                                val exp = item.explanation.get(language)
                                                if (exp.isNotBlank()) append("\n\n").append(exp)
                                            }
                                            onToggleSaveQuestion(
                                                item.id,
                                                item.subject.get(language),
                                                item.question.get(language),
                                                ans,
                                                item.provenance
                                            )
                                        },
                                        modifier = Modifier.testTag("save_imp_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = tr(language, "Save for revision", "रिवीज़न हेतु सहेजें"),
                                            tint = if (isSaved) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = "${LocalizedStrings.boardLabel(item.board, language)} • ${if (item.classLevel > 0) "Class ${item.classLevel}" else "Govt"} • ${item.subject.get(language)} • ${item.chapter.get(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.question.get(language),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )

                                // Interactive MCQ choices
                                if (item.type == ImportantQuestionType.MCQ && item.options.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    item.options.forEachIndexed { idx, opt ->
                                        val isPicked = pickedOption == idx
                                        val isCorrect = idx == item.correctIndex
                                        val answered = pickedOption != null
                                        val bg = when {
                                            answered && isCorrect -> EmeraldContainer
                                            answered && isPicked && !isCorrect -> CoralContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (answered && isCorrect) EmeraldSuccess else MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .heightIn(min = 48.dp)
                                                .clickable { mcqChoiceMap[item.id] = idx }
                                        ) {
                                            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                                Text(opt.get(language), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { expandedMap[item.id] = !isExpanded },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isExpanded) tr(language, "Hide Answer & Explanation", "उत्तर व व्याख्या छिपाएँ")
                                        else tr(language, "Show Answer & Explanation", "उत्तर व व्याख्या देखें"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = BrandBlue
                                    )
                                    Icon(
                                        if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = BrandBlue
                                    )
                                }

                                if (isExpanded || (item.type == ImportantQuestionType.MCQ && pickedOption != null)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FormattedAiText(text = item.answer.get(language))
                                            val exp = item.explanation.get(language)
                                            if (exp.isNotBlank()) {
                                                Text(
                                                    text = "${tr(language, "Tip / Explanation:", "व्याख्या / टिप:")} $exp",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = item.sourceLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandPurple
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Saved Revision Questions (Works completely offline, unlimited)
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (savedRevisionQuestions.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.BookmarkBorder,
                                title = tr(language, "No saved revision questions yet", "अभी कोई रिवीज़न प्रश्न सहेजा नहीं गया"),
                                subtitle = tr(language, "Tap the bookmark icon on any quiz or important question to revise it offline anytime.", "किसी भी क्विज़ या महत्वपूर्ण प्रश्न पर बुकमार्क दबाएँ ताकि वह ऑफ़लाइन रिवीज़न में उपलब्ध रहे।")
                            )
                        }
                    } else {
                        items(savedRevisionQuestions, key = { it.id }) { rq ->
                            SoftSectionCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ContentBadgePill(rq.subject)
                                        ProvenanceBadge(rq.provenance, null, language)
                                    }
                                    IconButton(onClick = { onDeleteSavedQuestion(rq.id) }) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = "Remove bookmark", tint = CoralError)
                                    }
                                }
                                Text(rq.prompt, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(6.dp))
                                FormattedAiText(text = rq.answerOrExplanation)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProvenanceBadge(
    provenance: ContentProvenance,
    year: Int?,
    language: AppLanguage
) {
    when (provenance) {
        ContentProvenance.VERIFIED_PYQ -> ContentBadgePill(
            label = if (year != null) tr(language, "Verified PYQ ($year)", "सत्यापित PYQ ($year)") else tr(language, "Verified PYQ", "सत्यापित PYQ"),
            isSample = false
        )
        ContentProvenance.ORIGINAL_LICENSED -> ContentBadgePill(
            label = tr(language, "Original / Licensed", "मूल / लाइसेंस प्राप्त"),
            isSample = false
        )
        ContentProvenance.AI_PRACTICE -> ContentBadgePill(
            label = tr(language, "AI Practice", "AI अभ्यास"),
            isAi = true
        )
        ContentProvenance.SAMPLE_PRACTICE -> ContentBadgePill(
            label = tr(language, "Sample Practice", "सैंपल अभ्यास"),
            isSample = true
        )
    }
}

fun questionTypeLabel(type: ImportantQuestionType, lang: AppLanguage): String = when (type) {
    ImportantQuestionType.SHORT_ANSWER -> tr(lang, "Short Answer", "लघु उत्तर")
    ImportantQuestionType.LONG_ANSWER -> tr(lang, "Long Answer", "दीर्घ उत्तर")
    ImportantQuestionType.MCQ -> tr(lang, "MCQ", "वस्तुनिष्ठ (MCQ)")
    ImportantQuestionType.REVISION -> tr(lang, "Revision", "रिवीज़न")
    ImportantQuestionType.FORMULA_DEFINITION -> tr(lang, "Formulas & Defs", "सूत्र व परिभाषा")
    ImportantQuestionType.COMMON_MISTAKE -> tr(lang, "Common Mistakes", "सामान्य गलतियाँ")
}
