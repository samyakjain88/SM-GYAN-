package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings.tri

data class WhiteboardStep(
    val number: Int,
    val title: String,
    val body: String
)

object WhiteboardParser {
    private val STEP_HEADER_REGEX = Regex("^(?:\\*\\*)?(?:Step|चरण|Stage)\\s*(\\d+)[:.\\-–)]*\\s*(.*?)(?:\\*\\*)?$", RegexOption.IGNORE_CASE)
    private val NUMBERED_REGEX = Regex("^(\\d+)[.)]\\s+(.*)$")

    fun parseSteps(raw: String): List<WhiteboardStep> {
        val lines = raw.replace("\r\n", "\n").lines()
        val steps = mutableListOf<WhiteboardStep>()
        var currentNum = 0
        var currentTitle = ""
        val currentBody = StringBuilder()

        fun flush() {
            if (currentNum > 0) {
                steps += WhiteboardStep(
                    number = currentNum,
                    title = currentTitle.replace("**", "").trim().ifBlank { "Step $currentNum" },
                    body = currentBody.toString().trim()
                )
            }
            currentBody.clear()
        }

        for (rawLine in lines) {
            val line = rawLine.trim()
            val stepMatch = STEP_HEADER_REGEX.find(line)
            val numMatch = if (stepMatch == null) NUMBERED_REGEX.find(line) else null

            when {
                stepMatch != null -> {
                    flush()
                    currentNum = stepMatch.groupValues[1].toIntOrNull() ?: (steps.size + 1)
                    currentTitle = stepMatch.groupValues[2].trim()
                }
                numMatch != null && (numMatch.groupValues[1].toIntOrNull() ?: 0) == steps.size + if (currentNum > 0) 2 else 1 -> {
                    flush()
                    currentNum = numMatch.groupValues[1].toIntOrNull() ?: (steps.size + 1)
                    currentTitle = numMatch.groupValues[2].take(64)
                    if (numMatch.groupValues[2].length > 64) {
                        currentBody.appendLine(numMatch.groupValues[2])
                    }
                }
                currentNum > 0 -> currentBody.appendLine(rawLine)
            }
        }
        flush()
        return steps
    }
}

@Composable
fun WhiteboardStepCard(
    rawText: String,
    language: AppLanguage,
    onCheckUnderstanding: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val steps = remember(rawText) { WhiteboardParser.parseSteps(rawText) }
    if (steps.isEmpty()) {
        FormattedAiText(text = rawText, modifier = modifier)
        return
    }

    var visibleCount by remember(rawText) { mutableIntStateOf(1.coerceAtMost(steps.size)) }
    val allShown = visibleCount >= steps.size

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("whiteboard_step_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CoPresent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tri(language, "Interactive Whiteboard", "इंटरैक्टिव व्हाइटबोर्ड", "Interactive Whiteboard"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$visibleCount / ${steps.size} " + tri(language, "steps revealed", "चरण दिखे", "steps dikhe"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (allShown) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            steps.forEachIndexed { idx, step ->
                AnimatedVisibility(visible = idx < visibleCount) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (idx == visibleCount - 1) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "${step.number}",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (step.body.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                FormattedAiText(text = step.body)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!allShown) {
                    Button(
                        onClick = { visibleCount = (visibleCount + 1).coerceAtMost(steps.size) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("whiteboard_next_step_btn")
                    ) {
                        Text(tri(language, "Next Step", "अगला चरण", "Next Step"))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = { visibleCount = steps.size },
                        modifier = Modifier.testTag("whiteboard_show_all_btn")
                    ) {
                        Text(tri(language, "Show All", "सभी देखें", "Sab Dikhao"))
                    }
                } else if (onCheckUnderstanding != null) {
                    OutlinedButton(
                        onClick = onCheckUnderstanding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whiteboard_check_understanding_btn")
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tri(language, "Check My Understanding", "मेरी समझ जाँचें", "Meri Samajh Check Karo"))
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            tri(language, "All steps revealed!", "सभी चरण पूरे हुए!", "Sabhi steps complete!"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
