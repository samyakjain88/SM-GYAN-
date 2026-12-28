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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.MainTrack
import com.example.data.TimetableSlot
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoChipPill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimetableScreen(
    language: AppLanguage,
    slots: List<TimetableSlot>,
    onToggleLanguage: () -> Unit,
    onAddSlot: (String, String, MainTrack, Int, String, String) -> Unit,
    onUpdateSlot: (TimetableSlot, String, String, MainTrack, Int, String, String) -> Unit,
    onToggleDone: (TimetableSlot) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onGenerateRevisionPlan: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    val initialDay = when (calDay) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }

    var selectedDay by remember { mutableIntStateOf(initialDay) }
    var showSheet by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimetableSlot?>(null) }

    val daySlots = remember(slots, selectedDay) {
        slots.filter { it.dayOfWeek.toInt() == selectedDay }
    }
    val completedCount = daySlots.count { it.completed }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSlot = null
                    showSheet = true
                },
                containerColor = BrandBlue,
                contentColor = PureWhite,
                modifier = Modifier.testTag("timetable_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add study session")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Study Timetable", "अध्ययन टाइमटेबल"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = tr(
                                language,
                                "$completedCount/${daySlots.size} done on ${LocalizedStrings.dayFull(selectedDay, language)}",
                                "${LocalizedStrings.dayFull(selectedDay, language)}: $completedCount/${daySlots.size} पूर्ण"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (0..6).forEach { day ->
                                val active = selectedDay == day
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) BrandBlue else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (active) BrandBlue else MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedDay = day }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = LocalizedStrings.dayShort(day, language),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) PureWhite else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SoftSectionCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = tr(language, "Pre-Exam Revision Schedule", "परीक्षा-पूर्व रिवीज़न समय-सारिणी"),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = tr(
                                            language,
                                            "Auto-fills focus blocks using your weak subjects and daily exam goal.",
                                            "आपके कमज़ोर विषयों और परीक्षा लक्ष्य के आधार पर रिवीज़न स्लॉट जोड़ता है।"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = onGenerateRevisionPlan,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = PureWhite),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("auto_revision_plan_btn")
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(tr(language, "Auto-Build", "बनाएँ"))
                                }
                            }
                        }
                    }

                    if (daySlots.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.CalendarMonth,
                                title = tr(language, "No Study Blocks Yet", "अभी कोई अध्ययन सत्र नहीं है"),
                                subtitle = tr(
                                    language,
                                    "Plan focused study hours for ${LocalizedStrings.dayFull(selectedDay, language)} and track completion.",
                                    "${LocalizedStrings.dayFull(selectedDay, language)} के लिए अपने अध्ययन घंटे निर्धारित करें।"
                                ),
                                actionLabel = tr(language, "Add Session", "सत्र जोड़ें"),
                                onAction = {
                                    editingSlot = null
                                    showSheet = true
                                }
                            )
                        }
                    } else {
                        items(daySlots, key = { it.id }) { slot ->
                            SoftSectionCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { onToggleDone(slot) }) {
                                        Icon(
                                            imageVector = if (slot.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Toggle completed",
                                            tint = if (slot.completed) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = if (slot.completed) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                        )
                                        Text(
                                            text = "${slot.subject} • ${slot.startTime} – ${slot.endTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        InfoChipPill(
                                            text = LocalizedStrings.trackLabel(MainTrack.fromRaw(slot.track), language),
                                            containerColor = if (slot.completed) EmeraldContainer else SoftBlueTint,
                                            contentColor = if (slot.completed) EmeraldSuccess else BrandBlue
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingSlot = slot
                                        showSheet = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit slot")
                                    }
                                    IconButton(onClick = { onDeleteSlot(slot.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete slot")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        val current = editingSlot
        var title by remember(current) { mutableStateOf(current?.title.orEmpty()) }
        var subject by remember(current) { mutableStateOf(current?.subject.orEmpty()) }
        var track by remember(current) { mutableStateOf(MainTrack.fromRaw(current?.track)) }
        var day by remember(current, selectedDay) { mutableIntStateOf(current?.dayOfWeek?.toInt() ?: selectedDay) }
        var startTime by remember(current) { mutableStateOf(current?.startTime ?: "06:30 AM") }
        var endTime by remember(current) { mutableStateOf(current?.endTime ?: "07:30 AM") }

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (current == null) {
                        tr(language, "Add Study Session", "अध्ययन सत्र जोड़ें")
                    } else {
                        tr(language, "Edit Study Session", "अध्ययन सत्र संपादित करें")
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text(tr(language, "Topic / Goal", "विषय / लक्ष्य")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it.take(60) },
                    label = { Text(tr(language, "Subject", "विषय नाम")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it.take(20) },
                        label = { Text(tr(language, "Start", "प्रारंभ")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it.take(20) },
                        label = { Text(tr(language, "End", "समाप्ति")) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MainTrack.entries.forEach { t ->
                        FilterChip(
                            selected = track == t,
                            onClick = { track = t },
                            label = { Text(LocalizedStrings.trackLabel(t, language)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0..6).forEach { d ->
                        FilterChip(
                            selected = day == d,
                            onClick = { day = d },
                            label = { Text(LocalizedStrings.dayShort(d, language)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        if (current == null) {
                            onAddSlot(title, subject, track, day, startTime, endTime)
                        } else {
                            onUpdateSlot(current, title, subject, track, day, startTime, endTime)
                        }
                        selectedDay = day
                        showSheet = false
                    },
                    enabled = title.isNotBlank() && subject.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(tr(language, "Save Session", "सत्र सहेजें"))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
