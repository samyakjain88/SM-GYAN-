package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.Class10SyllabusData
import com.example.data.ExtendedCatalog
import com.example.data.LocalizedStrings.tr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.SoftBlueTint

@Composable
fun Class10SyllabusSection(
    language: AppLanguage,
    chapterProgress: List<ChapterProgress>,
    onToggleChapterComplete: (ChapterNote, ChapterProgress?) -> Unit,
    onOpenChapter: (ChapterNote) -> Unit,
    onPracticeQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressMap = remember(chapterProgress) { chapterProgress.associateBy { it.chapterId } }
    val chapterMap = remember { ExtendedCatalog.allChaptersCombined.associateBy { it.id } }

    val total = Class10SyllabusData.allChapterIds.size.coerceAtLeast(1)
    val done = Class10SyllabusData.allChapterIds.count { progressMap[it]?.completed == true }
    val pct = ((done * 100f) / total).toInt()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SoftSectionCard(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.testTag("class10_syllabus_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(language, "Class 10 Syllabus Tracker", "कक्षा 10 सिलेबस ट्रैकर"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = tr(
                            language,
                            "$done / $total chapters done ($pct%) • Sample Blueprint",
                            "$done / $total अध्याय पूर्ण ($pct%) • सैंपल ब्लूप्रिंट"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = PurpleSoft
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = BrandPurple,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { done.toFloat() / total.toFloat() },
                color = BrandBlue,
                trackColor = SoftBlueTint,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onPracticeQuiz,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("syllabus_practice_quiz_btn")
                ) {
                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr(language, "Practice Board Quiz", "बोर्ड क्विज़ अभ्यास"))
                }
            }
        }

        Class10SyllabusData.subjects.forEach { subj ->
            var expanded by remember(subj.key) { mutableStateOf(subj.key == "Mathematics") }
            val subjDone = subj.chapters.count { progressMap[it.chapterId]?.completed == true }
            val subjTotal = subj.chapters.size.coerceAtLeast(1)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${subj.name.get(language)} • ${subj.totalMarks} ${tr(language, "Marks (Theory)", "अंक (सिद्धांत)")}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$subjDone/$subjTotal • ${subj.examPattern.get(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 12.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            subj.chapters.forEach { item ->
                                val chapter = chapterMap[item.chapterId]
                                val prog = progressMap[item.chapterId]
                                val isDone = prog?.completed == true

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = chapter != null) {
                                            if (chapter != null) onOpenChapter(chapter)
                                        }
                                        .padding(end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isDone,
                                        onCheckedChange = {
                                            if (chapter != null) onToggleChapterComplete(chapter, prog)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = EmeraldSuccess
                                        ),
                                        modifier = Modifier.testTag("syllabus_chk_${item.chapterId}")
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Ch ${item.number}: ${item.title.get(language)}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${item.unit.get(language)} • ${item.weightageLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (chapter != null) {
                                        Icon(
                                            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                                            contentDescription = tr(language, "Open Notes", "नोट्स खोलें"),
                                            tint = if (isDone) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(18.dp)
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
