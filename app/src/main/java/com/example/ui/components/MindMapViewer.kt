package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PdfExporter
import com.example.data.AppLanguage
import com.example.data.MindMapData
import com.example.data.LocalizedStrings.tri
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MindMapViewer(
    mindMap: MindMapData,
    language: AppLanguage,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    val branchColors = listOf(primaryColor, secondaryColor, tertiaryColor, Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFF0D9488))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mind_map_viewer"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AccountTree, contentDescription = null, tint = primaryColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mindMap.centralTopic,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Class ${mindMap.classLevel} • ${mindMap.subject} • AI Practice Map",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_mind_map_btn")) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete mind map",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Visual Canvas radial diagram
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(16.dp),
                color = surfaceVariant.copy(alpha = 0.4f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val rx = size.width * 0.34f
                        val ry = size.height * 0.35f
                        val count = mindMap.branches.size.coerceAtLeast(1)

                        mindMap.branches.forEachIndexed { idx, _ ->
                            val angle = (2.0 * Math.PI * idx / count) - Math.PI / 2.0
                            val target = Offset(
                                center.x + (rx * cos(angle)).toFloat(),
                                center.y + (ry * sin(angle)).toFloat()
                            )
                            val col = branchColors[idx % branchColors.size]
                            val path = Path().apply {
                                moveTo(center.x, center.y)
                                quadraticTo(
                                    (center.x + target.x) / 2f,
                                    center.y,
                                    target.x,
                                    target.y
                                )
                            }
                            drawPath(path = path, color = col.copy(alpha = 0.65f), style = Stroke(width = 4f))
                            drawRoundRect(
                                color = col.copy(alpha = 0.16f),
                                topLeft = Offset(target.x - 46f, target.y - 18f),
                                size = Size(92f, 36f),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                            drawCircle(color = col, radius = 9f, center = target)
                        }
                        // Center hub
                        drawCircle(color = primaryColor, radius = 34f, center = center)
                        drawCircle(color = Color.White.copy(alpha = 0.2f), radius = 40f, center = center, style = Stroke(width = 3f))
                    }

                    // Overlay crisp central pill label
                    Surface(
                        modifier = Modifier.align(Alignment.Center),
                        shape = RoundedCornerShape(18.dp),
                        color = primaryColor
                    ) {
                        Text(
                            text = mindMap.centralTopic,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Detailed structured branch cards
            mindMap.branches.forEachIndexed { idx, branch ->
                val accent = branchColors[idx % branchColors.size]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${idx + 1}. ${branch.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        branch.points.forEach { pt ->
                            Text(
                                text = "• $pt",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurface
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val body = buildString {
                        appendLine("Central Topic: ${mindMap.centralTopic}")
                        appendLine()
                        mindMap.branches.forEachIndexed { idx, b ->
                            appendLine("${idx + 1}. ${b.title}")
                            b.points.forEach { pt -> appendLine("   - $pt") }
                            appendLine()
                        }
                    }
                    PdfExporter.exportAndShareNotePdf(
                        context = context,
                        title = "Mind Map - ${mindMap.centralTopic}",
                        subtitle = "Class ${mindMap.classLevel} • ${mindMap.subject} • AI Practice",
                        bodyText = body
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_mind_map_pdf_btn")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tri(language, "Export Mind Map PDF", "माइंड मैप PDF एक्सपोर्ट करें", "Mind Map PDF Export Karo"))
            }
        }
    }
}
