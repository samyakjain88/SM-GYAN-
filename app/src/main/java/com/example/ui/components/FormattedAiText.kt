package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple

internal sealed interface FormattedBlock {
    data class Heading(val level: Int, val text: String) : FormattedBlock
    data class Bullet(val marker: String, val text: String) : FormattedBlock
    data class Equation(val text: String) : FormattedBlock
    data class Code(val text: String) : FormattedBlock
    data class Paragraph(val text: String) : FormattedBlock
}

internal object MathMarkdownParser {
    private val LATEX_REPLACEMENTS = listOf(
        Regex("\\\\frac\\{([^{}]+)\\}\\{([^{}]+)\\}") to "($1)/($2)",
        Regex("\\\\sqrt\\{([^{}]+)\\}") to "√($1)",
        Regex("\\\\times") to "×",
        Regex("\\\\cdot") to "·",
        Regex("\\\\div") to "÷",
        Regex("\\\\pm") to "±",
        Regex("\\\\le(q)?\\b") to "≤",
        Regex("\\\\ge(q)?\\b") to "≥",
        Regex("\\\\neq\\b|\\\\ne\\b") to "≠",
        Regex("\\\\approx\\b") to "≈",
        Regex("\\\\pi\\b") to "π",
        Regex("\\\\theta\\b") to "θ",
        Regex("\\\\alpha\\b") to "α",
        Regex("\\\\beta\\b") to "β",
        Regex("\\\\gamma\\b") to "γ",
        Regex("\\\\Delta\\b") to "Δ",
        Regex("\\\\rightarrow\\b|\\\\to\\b") to "→",
        Regex("\\\\Rightarrow\\b") to "⇒",
        Regex("\\\\degree\\b|\\^\\\\circ") to "°",
        Regex("\\\\infty\\b") to "∞",
        Regex("\\\\sum\\b") to "∑",
        Regex("\\^2\\b") to "²",
        Regex("\\^3\\b") to "³",
        Regex("\\^n\\b") to "ⁿ"
    )

    fun normalizeMath(input: String): String {
        var out = input
        // Handle nested simple fractions once more after first pass
        repeat(2) {
            for ((regex, replacement) in LATEX_REPLACEMENTS) {
                out = out.replace(regex, replacement)
            }
        }
        return out
            .replace("$$", "")
            .replace(Regex("(?<!\\\\)\\$"), "")
            .replace("\\(", "")
            .replace("\\)", "")
            .replace("\\[", "")
            .replace("\\]", "")
            .replace("\\text{", "")
            .replace("}", "")
            .replace("{", "")
    }

    fun parseBlocks(raw: String): List<FormattedBlock> {
        val blocks = mutableListOf<FormattedBlock>()
        val lines = raw.replace("\r\n", "\n").split("\n")
        var inCode = false
        val codeBuf = StringBuilder()

        val numberedRegex = Regex("^(\\d+[.)])\\s+(.*)$")
        val bulletRegex = Regex("^[-*•]\\s+(.*)$")
        val headingRegex = Regex("^(#{1,3})\\s+(.*)$")

        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("```")) {
                if (inCode) {
                    val codeText = codeBuf.toString().trimEnd()
                    if (codeText.isNotEmpty()) blocks.add(FormattedBlock.Code(codeText))
                    codeBuf.clear()
                    inCode = false
                } else {
                    inCode = true
                }
                continue
            }
            if (inCode) {
                codeBuf.appendLine(rawLine)
                continue
            }
            if (trimmed.isEmpty()) continue

            val headingMatch = headingRegex.find(trimmed)
            if (headingMatch != null) {
                blocks.add(
                    FormattedBlock.Heading(
                        level = headingMatch.groupValues[1].length,
                        text = normalizeMath(headingMatch.groupValues[2].trim())
                    )
                )
                continue
            }

            val numMatch = numberedRegex.find(trimmed)
            if (numMatch != null) {
                blocks.add(
                    FormattedBlock.Bullet(
                        marker = numMatch.groupValues[1],
                        text = normalizeMath(numMatch.groupValues[2].trim())
                    )
                )
                continue
            }

            val bulletMatch = bulletRegex.find(trimmed)
            if (bulletMatch != null) {
                blocks.add(
                    FormattedBlock.Bullet(
                        marker = "•",
                        text = normalizeMath(bulletMatch.groupValues[1].trim())
                    )
                )
                continue
            }

            val cleanLine = normalizeMath(trimmed)
            val looksLikeEquation = (trimmed.startsWith("$$") && trimmed.endsWith("$$")) ||
                (cleanLine.length in 5..96 &&
                    cleanLine.contains("=") &&
                    cleanLine.count { it in "+-×÷²³√πθ≤≥≠≈/" } >= 1 &&
                    !cleanLine.contains(":") &&
                    cleanLine.split(" ").size <= 14)

            if (looksLikeEquation) {
                blocks.add(FormattedBlock.Equation(cleanLine))
            } else {
                blocks.add(FormattedBlock.Paragraph(cleanLine))
            }
        }
        if (inCode && codeBuf.isNotEmpty()) {
            blocks.add(FormattedBlock.Code(codeBuf.toString().trimEnd()))
        }
        return blocks
    }
}

@Composable
fun FormattedAiText(
    text: String,
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = BrandPurple
) {
    val blocks = remember(text) { MathMarkdownParser.parseBlocks(text) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is FormattedBlock.Heading -> {
                    Text(
                        text = buildInlineAnnotated(block.text, accentColor, baseColor),
                        style = when (block.level) {
                            1 -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            2 -> MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            else -> MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        },
                        color = if (block.level <= 2) BrandBlue else baseColor
                    )
                }

                is FormattedBlock.Bullet -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = block.marker,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = accentColor
                        )
                        Text(
                            text = buildInlineAnnotated(block.text, accentColor, baseColor),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = baseColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is FormattedBlock.Equation -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = block.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                is FormattedBlock.Code -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = block.text,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 20.sp
                            ),
                            color = baseColor,
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                is FormattedBlock.Paragraph -> {
                    Text(
                        text = buildInlineAnnotated(block.text, accentColor, baseColor),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = baseColor
                    )
                }
            }
        }
    }
}

private fun buildInlineAnnotated(
    input: String,
    accentColor: Color,
    baseColor: Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            }
            input[i] == '`' -> {
                val end = input.indexOf('`', i + 1)
                if (end > i + 1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            color = accentColor
                        )
                    ) {
                        append(input.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append('`')
                    i++
                }
            }
            input[i] == '*' -> {
                val end = input.indexOf('*', i + 1)
                if (end > i + 1 && input[i + 1] != ' ') {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(input.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append('*')
                    i++
                }
            }
            else -> {
                append(input[i])
                i++
            }
        }
    }
}
