package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple

/**
 * Adds a tactile subtle press-scale animation (micro-interaction) while preserving ripple.
 */
fun Modifier.bouncyPressScale(interactionSource: MutableInteractionSource, pressedScale: Float = 0.96f): Modifier =
    composed {
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) pressedScale else 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
            label = "bouncy_scale"
        )
        this.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }

/**
 * Signature SM GYAN deep navy → electric blue → royal purple gradient brush.
 */
fun smGyanBrandGradient(): Brush = Brush.linearGradient(
    colors = listOf(DeepNavy, ElectricBlue, RoyalPurple)
)

/**
 * Animated circular progress ring built with native Compose Canvas.
 */
@Composable
fun CircularMasteryRing(
    progress: Float,
    label: String,
    valueText: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    accentColor: Color = ElectricBlue,
    secondaryColor: Color = RoyalPurple,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val animatedProgress by animateFloatAsState(
        targetValue = if (started) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            Canvas(modifier = Modifier.size(size)) {
                val strokePx = strokeWidth.toPx()
                val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0.005f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor, secondaryColor, accentColor)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Polished shimmer skeleton placeholder block for AI / loading states.
 */
@Composable
fun ShimmerSkeletonCard(
    modifier: Modifier = Modifier,
    lines: Int = 3
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 120f)
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(brush)
            )
            repeat(lines) { idx ->
                val frac = when (idx) {
                    lines - 1 -> 0.65f
                    0 -> 0.96f
                    else -> 0.85f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(11.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(brush)
                )
            }
        }
    }
}

/**
 * Elevated circular avatar badge for SM GYAN AI Teacher.
 */
@Composable
fun AiTeacherAvatar(
    resId: Int,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = ElectricBlue,
        border = BorderStroke(1.5.dp, RoyalPurple.copy(alpha = 0.50f)),
        shadowElevation = 4.dp,
        modifier = modifier.size(size)
    ) {
        BrandAsyncImage(
            resId = resId,
            contentDescription = "SM GYAN AI Teacher avatar",
            modifier = Modifier.size(size)
        )
    }
}

/**
 * Clean circular student initial avatar badge.
 */
@Composable
fun StudentInitialAvatar(
    name: String,
    size: Dp = 40.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.uppercase() ?: "S"
    val baseMod = modifier
        .size(size)
        .clip(CircleShape)
        .background(
            Brush.linearGradient(listOf(ElectricBlue, RoyalPurple))
        )
    val finalMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod

    Box(contentAlignment = Alignment.Center, modifier = finalMod) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = PureWhite
        )
    }
}

/**
 * Soft elevated card container with consistent rounded corners and subtle border.
 */
@Composable
fun ElevatedBrandCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.80f),
    elevation: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(cornerRadius)
    val mod = modifier
        .fillMaxWidth()
        .shadow(elevation = elevation, shape = shape, ambientColor = DeepNavy.copy(alpha = 0.08f), spotColor = ElectricBlue.copy(alpha = 0.12f))
        .let { if (onClick != null) it.bouncyPressScale(interaction).clip(shape).clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick) else it }

    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = mod
    ) {
        content()
    }
}

/**
 * Minimal AI sparkle badge label for feature highlights.
 */
@Composable
fun GlowingAiPill(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = PureWhite.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PureWhite
            )
        }
    }
}

/**
 * Animated 7-day bar chart built with Canvas for My Progress.
 */
@Composable
fun AnimatedWeeklyActivityChart(
    labels: List<String>,
    percentages: List<Int>,
    modifier: Modifier = Modifier,
    height: Dp = 152.dp
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(percentages) { started = true }
    val sweep by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "bar_sweep"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val accent = MaterialTheme.colorScheme.tertiary

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            val count = percentages.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.50f).coerceAtLeast(12f)
            val corner = CornerRadius(14f, 14f)
            percentages.forEachIndexed { idx, pct ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = corner
                )
                val ratio = ((pct / 100f).coerceIn(0f, 1f)) * sweep
                if (ratio > 0.01f) {
                    val h = (size.height * ratio).coerceAtLeast(10f)
                    val topY = size.height - h
                    val barBrush = Brush.verticalGradient(
                        colors = if (pct >= 70) listOf(accent, primary) else listOf(secondary, primary),
                        startY = topY,
                        endY = size.height
                    )
                    drawRoundRect(
                        brush = barBrush,
                        topLeft = Offset(x, topY),
                        size = Size(barW, h),
                        cornerRadius = corner
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            labels.forEachIndexed { idx, lbl ->
                val pct = percentages.getOrNull(idx) ?: 0
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (pct > 0) "$pct%" else "–",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (pct > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
