package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PdfExporter
import com.example.data.AiNoteType
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MindMapData
import com.example.data.SavedAiNote
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.FormattedAiText
import com.example.ui.components.MindMapViewer
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiNotesMakerPanel(
    language: AppLanguage,
    isOnline: Boolean,
    notesState: AiTaskState,
    savedNotes: List<SavedAiNote>,
    mindMapState: AiTaskState = AiTaskState.Idle,
    latestMindMap: MindMapData? = null,
    savedMindMaps: List<MindMapData> = emptyList(),
    busyFlashcardsNoteId: String? = null,
    onGenerateNote: (subject: String, topic: String, type: AiNoteType) -> Unit,
    onRetryNote: () -> Unit,
    onGenerateMindMap: (subject: String, topic: String) -> Unit = { _, _ -> },
    onSelectMindMap: (MindMapData) -> Unit = {},
    onDeleteMindMap: (String) -> Unit = {},
    onUpdateNote: (String, String, String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onGenerateFlashcardsFromNote: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var subject by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AiNoteType.SHORT_NOTES) }
    var editingNote by remember { mutableStateOf<SavedAiNote?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
            Text(
                text = tr(language, "AI Notes & Flashcard Maker", "AI नोट्स एवं फ़्लैशकार्ड मेकर"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = tr(
                    language,
                    "Generate structured notes, important Q&A, formula sheets, or flashcards saved offline with PDF export.",
                    "अध्ययन नोट्स, महत्वपूर्ण प्रश्नोत्तर, सूत्र शीट या फ़्लैशकार्ड बनाएँ और PDF में निर्यात करें।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text(tr(language, "Subject (e.g. Science, Math)", "विषय (जैसे विज्ञान, गणित)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ai_note_subject_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text(tr(language, "Chapter / Topic", "अध्याय / विषय-वस्तु")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ai_note_topic_input")
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiNoteType.entries.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = t },
                        label = { Text(LocalizedStrings.aiNoteTypeLabel(t, language)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (notesState is AiTaskState.Error) {
                ErrorStateBanner(
                    message = notesState.message,
                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                    onRetry = onRetryNote
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            val activeLoading = if (selectedType == AiNoteType.MIND_MAP) {
                mindMapState is AiTaskState.Loading
            } else {
                notesState is AiTaskState.Loading
            }
            if (selectedType == AiNoteType.MIND_MAP && mindMapState is AiTaskState.Error) {
                ErrorStateBanner(
                    message = mindMapState.message,
                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                    onRetry = { onGenerateMindMap(subject, topic) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    if (selectedType == AiNoteType.MIND_MAP) {
                        onGenerateMindMap(subject, topic)
                    } else {
                        onGenerateNote(subject, topic, selectedType)
                    }
                },
                enabled = isOnline && topic.isNotBlank() && !activeLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("generate_ai_note_btn")
            ) {
                if (activeLoading) {
                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(language, "Generating…", "बनाया जा रहा है…"))
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (selectedType == AiNoteType.MIND_MAP) {
                            tr(language, "Generate Visual Mind Map", "विज़ुअल माइंड मैप बनाएँ")
                        } else {
                            tr(language, "Generate with Gemini AI", "Gemini AI से बनाएँ")
                        }
                    )
                }
            }
        }

        if (savedMindMaps.isNotEmpty()) {
            val activeMap = latestMindMap ?: savedMindMaps.first()
            Text(
                text = tr(language, "Saved Visual Mind Maps (${savedMindMaps.size})", "सहेजे गए माइंड मैप (${savedMindMaps.size})"),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                savedMindMaps.forEach { map ->
                    FilterChip(
                        selected = map.id == activeMap.id,
                        onClick = { onSelectMindMap(map) },
                        label = { Text(map.centralTopic.take(20)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            MindMapViewer(
                mindMap = activeMap,
                language = language,
                onDelete = { onDeleteMindMap(activeMap.id) }
            )
        }

        if (savedNotes.isNotEmpty()) {
            Text(
                text = tr(language, "Saved Offline Notes (${savedNotes.size})", "सहेजे गए ऑफ़लाइन नोट्स (${savedNotes.size})"),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            savedNotes.forEach { note ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${note.subject} • ${note.classOrExam}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (note.isAiGenerated) {
                                ContentBadgePill(tr(language, "AI", "AI"), isAi = true)
                            }
                        }

                        if (note.flashcards.isNotEmpty()) {
                            note.flashcards.forEachIndexed { idx, card ->
                                var flipped by remember(note.id, idx) { mutableStateOf(false) }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { flipped = !flipped }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (flipped) tr(language, "Answer (tap to flip)", "उत्तर (बदलने हेतु टैप करें)")
                                            else tr(language, "Card ${idx + 1} (tap to reveal)", "कार्ड ${idx + 1} (उत्तर देखें)"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandPurple
                                        )
                                        Text(
                                            text = if (flipped) card.back else card.front,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        } else {
                            FormattedAiText(
                                text = note.content,
                                baseColor = MaterialTheme.colorScheme.onSurface,
                                accentColor = BrandPurple
                            )
                        }

                        if (note.flashcards.isEmpty()) {
                            val isBusy = busyFlashcardsNoteId == note.id
                            OutlinedButton(
                                onClick = { onGenerateFlashcardsFromNote(note.id) },
                                enabled = isOnline && busyFlashcardsNoteId == null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("make_flashcards_btn_${note.id}")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(tr(language, "Creating Flashcards…", "फ़्लैशकार्ड बन रहे हैं…"))
                                } else {
                                    Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr(language, "Generate Flashcards from Note", "इस नोट से फ़्लैशकार्ड बनाएँ"))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row {
                                IconButton(onClick = { onToggleBookmark(note.id) }) {
                                    Icon(
                                        imageVector = if (note.bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark note",
                                        tint = if (note.bookmarked) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingNote = note }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit note")
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString("${note.title}\n\n${note.content}"))
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy note")
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    PdfExporter.sharePlainText(context, note.title, note.content)
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share note")
                                }
                                IconButton(onClick = {
                                    PdfExporter.exportAndShareNotePdf(
                                        context = context,
                                        title = note.title,
                                        subtitle = "${note.subject} • ${note.classOrExam}",
                                        bodyText = note.content
                                    )
                                }) {
                                    Icon(
                                        Icons.Rounded.PictureAsPdf,
                                        contentDescription = "Export PDF",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete note",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingNote?.let { target ->
        var editTitle by remember(target.id) { mutableStateOf(target.title) }
        var editBody by remember(target.id) { mutableStateOf(target.content) }
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text(tr(language, "Edit Saved Note", "सहेजा नोट संपादित करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(tr(language, "Title", "शीर्षक")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editBody,
                        onValueChange = { editBody = it },
                        label = { Text(tr(language, "Content", "सामग्री")) },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNote(target.id, editTitle, editBody)
                    editingNote = null
                }) {
                    Text(tr(language, "Save", "सहेजें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) {
                    Text(tr(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }
}
