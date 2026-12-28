package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PdfExporter
import com.example.data.AiNoteType
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ExtendedCatalog
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.LocalizedStrings.tr
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormattedAiText
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess

enum class LibraryFilter {
    SAVED_AI, NOTES, BOOKMARKS, FORMULAS, TESTS, OFFLINE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearningLibraryScreen(
    snapshot: LocalWorkspaceSnapshot,
    language: AppLanguage,
    isOnline: Boolean,
    busyFlashcardsNoteId: String?,
    onOpenChapter: (ChapterNote) -> Unit,
    onDeleteSavedAiAnswer: (String) -> Unit,
    onDeleteSavedNote: (String) -> Unit,
    onDeleteSolvedDoubt: (String) -> Unit,
    onGenerateFlashcardsFromNote: (String) -> Unit,
    onRemoveOfflineChapter: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialFilter: LibraryFilter = LibraryFilter.SAVED_AI
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var search by remember { mutableStateOf("") }

    val allChapters = remember { ExtendedCatalog.allChaptersCombined }
    val bookmarkedChapters = remember(snapshot.chapterProgress, allChapters) {
        val ids = snapshot.chapterProgress.filter { it.bookmarked }.map { it.chapterId }.toSet()
        allChapters.filter { it.id in ids }
    }
    val offlineChapters = remember(snapshot.offlineChapterIds, allChapters) {
        allChapters.filter { it.id in snapshot.offlineChapterIds }
    }
    val formulaChapters = remember(allChapters) {
        allChapters.filter { it.formulas.isNotEmpty() }
    }
    val formulaNotes = remember(snapshot.savedAiNotes) {
        snapshot.savedAiNotes.filter { it.noteType == AiNoteType.FORMULA_SHEET }
    }

    val q = search.trim()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            tr(language, "My Learning Library", "मेरी लर्निंग लाइब्रेरी"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            tr(language, "Everything you saved, organized in one hub", "आपकी सभी सहेजी अध्ययन सामग्री एक जगह"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlobalSearchBar(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = tr(language, "Search saved notes, formulas, tests…", "सहेजे नोट्स, सूत्र, टेस्ट खोजें…")
                    )
                }

                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            LibraryFilter.SAVED_AI to tr(language, "Saved AI (${snapshot.savedAiAnswers.size + snapshot.solvedDoubts.size})", "AI उत्तर (${snapshot.savedAiAnswers.size + snapshot.solvedDoubts.size})"),
                            LibraryFilter.NOTES to tr(language, "Notes (${snapshot.savedAiNotes.size})", "नोट्स (${snapshot.savedAiNotes.size})"),
                            LibraryFilter.BOOKMARKS to tr(language, "Bookmarks (${bookmarkedChapters.size})", "बुकमार्क (${bookmarkedChapters.size})"),
                            LibraryFilter.FORMULAS to tr(language, "Formulas (${formulaChapters.size + formulaNotes.size})", "सूत्र (${formulaChapters.size + formulaNotes.size})"),
                            LibraryFilter.TESTS to tr(language, "Tests (${snapshot.quizAttempts.size})", "टेस्ट (${snapshot.quizAttempts.size})"),
                            LibraryFilter.OFFLINE to tr(language, "Offline (${offlineChapters.size})", "ऑफ़लाइन (${offlineChapters.size})")
                        )
                        tabs.forEach { (tab, label) ->
                            FilterChip(
                                selected = activeFilter == tab,
                                onClick = { activeFilter = tab },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("library_tab_${tab.name}")
                            )
                        }
                    }
                }

                when (activeFilter) {
                    LibraryFilter.SAVED_AI -> {
                        val savedAnswers = snapshot.savedAiAnswers.filter {
                            q.isBlank() || it.title.contains(q, true) || it.content.contains(q, true)
                        }
                        val doubts = snapshot.solvedDoubts.filter {
                            q.isBlank() || it.questionText.contains(q, true) || it.solutionText.contains(q, true)
                        }
                        if (savedAnswers.isEmpty() && doubts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = tr(language, "No saved AI answers yet", "अभी कोई सहेजा AI उत्तर नहीं"),
                                    subtitle = tr(language, "Tap the bookmark icon on any AI Teacher answer to keep it here.", "किसी भी AI उत्तर पर बुकमार्क दबाएँ ताकि वह यहाँ सहेजा जाए।")
                                )
                            }
                        } else {
                            items(savedAnswers, key = { "ans_${it.id}" }) { ans ->
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ans.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(ans.contextTag, style = MaterialTheme.typography.labelSmall, color = BrandPurple)
                                        }
                                        IconButton(onClick = { onDeleteSavedAiAnswer(ans.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete saved answer", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    FormattedAiText(text = ans.content, baseColor = MaterialTheme.colorScheme.onSurface, accentColor = BrandPurple)
                                }
                            }
                            items(doubts, key = { "dbt_${it.id}" }) { dbt ->
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(dbt.questionText, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text("${dbt.source} • ${dbt.track}", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                                        }
                                        IconButton(onClick = { onDeleteSolvedDoubt(dbt.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete solved doubt", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    FormattedAiText(text = dbt.solutionText, baseColor = MaterialTheme.colorScheme.onSurface, accentColor = BrandBlue)
                                }
                            }
                        }
                    }

                    LibraryFilter.NOTES -> {
                        val notes = snapshot.savedAiNotes.filter {
                            q.isBlank() || it.title.contains(q, true) || it.subject.contains(q, true) || it.content.contains(q, true)
                        }
                        if (notes.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.NoteAlt,
                                    title = tr(language, "No personal notes saved yet", "अभी कोई व्यक्तिगत नोट नहीं"),
                                    subtitle = tr(language, "Generate notes inside AI Teacher → Notes to collect them here.", "नोट्स सहेजने हेतु AI गुरु → नोट्स का उपयोग करें।")
                                )
                            }
                        } else {
                            items(notes, key = { "note_${it.id}" }) { note ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                                Text("${note.subject} • ${note.classOrExam}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            ContentBadgePill("${note.flashcards.size} cards", isAi = note.flashcards.isNotEmpty())
                                        }
                                        if (note.flashcards.isNotEmpty()) {
                                            note.flashcards.forEachIndexed { idx, card ->
                                                var flipped by remember(note.id, idx) { mutableStateOf(false) }
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { flipped = !flipped }
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Text(
                                                            if (flipped) tr(language, "Answer", "उत्तर") else tr(language, "Flashcard ${idx + 1} (tap)", "कार्ड ${idx + 1} (टैप करें)"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = BrandPurple
                                                        )
                                                        Text(if (flipped) card.back else card.front, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                            }
                                        } else {
                                            FormattedAiText(text = note.content, baseColor = MaterialTheme.colorScheme.onSurface, accentColor = BrandPurple)
                                        }
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (note.flashcards.isEmpty()) {
                                                val busy = busyFlashcardsNoteId == note.id
                                                OutlinedButton(
                                                    onClick = { onGenerateFlashcardsFromNote(note.id) },
                                                    enabled = isOnline && busyFlashcardsNoteId == null,
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    if (busy) {
                                                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                                    } else {
                                                        Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(tr(language, "Make Flashcards", "फ़्लैशकार्ड बनाएँ"))
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    PdfExporter.exportAndShareNotePdf(context, note.title, "${note.subject} • ${note.classOrExam}", note.content)
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("PDF")
                                            }
                                            IconButton(onClick = { onDeleteSavedNote(note.id) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LibraryFilter.BOOKMARKS -> {
                        val list = bookmarkedChapters.filter {
                            q.isBlank() || it.title.get(language).contains(q, true) || it.subject.get(language).contains(q, true)
                        }
                        if (list.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Bookmark,
                                    title = tr(language, "No bookmarked chapters yet", "अभी कोई बुकमार्क अध्याय नहीं"),
                                    subtitle = tr(language, "Bookmark chapters inside Subjects to revisit them fast before exams.", "तेज़ रिवीज़न के लिए विषयों में अध्याय बुकमार्क करें।")
                                )
                            }
                        } else {
                            items(list, key = { "bm_${it.id}" }) { ch ->
                                SoftSectionCard(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.clickable { onOpenChapter(ch) }
                                ) {
                                    Text(ch.subject.get(language), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                                    Text(ch.title.get(language), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(ch.summary.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    LibraryFilter.FORMULAS -> {
                        val chs = formulaChapters.filter {
                            q.isBlank() || it.title.get(language).contains(q, true) || it.subject.get(language).contains(q, true)
                        }
                        val fNotes = formulaNotes.filter {
                            q.isBlank() || it.title.contains(q, true) || it.content.contains(q, true)
                        }
                        if (chs.isEmpty() && fNotes.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Functions,
                                    title = tr(language, "No formula sheets match", "कोई सूत्र शीट नहीं मिली"),
                                    subtitle = tr(language, "Clear your search or generate a Formula Sheet in AI Teacher.", "खोज साफ़ करें या AI गुरु में सूत्र शीट बनाएँ।")
                                )
                            }
                        } else {
                            items(fNotes, key = { "fn_${it.id}" }) { note ->
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.height(4.dp))
                                    FormattedAiText(text = note.content, baseColor = MaterialTheme.colorScheme.onSurface, accentColor = BrandBlue)
                                }
                            }
                            items(chs, key = { "fc_${it.id}" }) { ch ->
                                SoftSectionCard(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.clickable { onOpenChapter(ch) }
                                ) {
                                    Text("${ch.subject.get(language)} • ${ch.title.get(language)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.height(6.dp))
                                    ch.formulas.forEach { f ->
                                        Text("• ${f.get(language)}", style = MaterialTheme.typography.bodySmall, color = BrandBlue)
                                    }
                                }
                            }
                        }
                    }

                    LibraryFilter.TESTS -> {
                        val attempts = snapshot.quizAttempts.reversed().filter {
                            q.isBlank() || it.track.contains(q, true) || it.dateKey.contains(q, true)
                        }
                        if (attempts.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Quiz,
                                    title = tr(language, "No previous tests yet", "अभी कोई पिछला टेस्ट नहीं"),
                                    subtitle = tr(language, "Complete a quiz or Daily 5-Q Challenge to view your real score history.", "असली स्कोर इतिहास देखने के लिए क्विज़ या दैनिक चैलेंज पूरा करें।")
                                )
                            }
                        } else {
                            items(attempts, key = { "qa_${it.id}_${it.dateKey}_${it.score}" }) { a ->
                                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(a.track, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(a.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${a.score}/${a.totalQuestions}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                                            Text(
                                                "${a.accuracyPercent}%",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (a.accuracyPercent >= 70) EmeraldSuccess else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LibraryFilter.OFFLINE -> {
                        val list = offlineChapters.filter {
                            q.isBlank() || it.title.get(language).contains(q, true) || it.subject.get(language).contains(q, true)
                        }
                        if (list.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.DownloadDone,
                                    title = tr(language, "No downloaded materials yet", "अभी कोई डाउनलोड सामग्री नहीं"),
                                    subtitle = tr(language, "Save chapters for offline reading inside any chapter note screen.", "किसी भी अध्याय नोट के अंदर ऑफ़लाइन सहेजें दबाएँ।")
                                )
                            }
                        } else {
                            items(list, key = { "off_${it.id}" }) { ch ->
                                SoftSectionCard(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.clickable { onOpenChapter(ch) }
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ch.subject.get(language), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldSuccess)
                                            Text(ch.title.get(language), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                        IconButton(onClick = { onRemoveOfflineChapter(ch.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove offline download", tint = MaterialTheme.colorScheme.error)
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
