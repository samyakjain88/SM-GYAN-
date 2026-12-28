package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple

data class FloatingDockItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val isCenterHighlight: Boolean = false
)

/**
 * Fixed full-width docked bottom navigation bar with an elevated central AI Teacher button.
 */
@Composable
fun DockedBottomNavBar(
    items: List<FloatingDockItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Full-width docked surface flush to bottom & side edges
        Surface(
            color = barColor,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    ambientColor = DeepNavy.copy(alpha = 0.10f),
                    spotColor = RoyalPurple.copy(alpha = 0.12f)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = borderColor.copy(alpha = 0.85f)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    items.forEach { item ->
                        val selected = item.id == selectedId
                        if (item.isCenterHighlight) {
                            Spacer(modifier = Modifier.weight(1.18f))
                        } else {
                            val interaction = remember { MutableInteractionSource() }
                            val tint by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                label = "dock_tint"
                            )
                            val pillWidth by animateDpAsState(
                                targetValue = if (selected) 48.dp else 0.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "dock_pill"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .bouncyPressScale(interaction, pressedScale = 0.92f)
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = androidx.compose.material3.ripple(bounded = true),
                                        onClick = { onSelect(item.id) }
                                    )
                                    .testTag(item.testTag)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    if (pillWidth > 2.dp) {
                                        Box(
                                            modifier = Modifier
                                                .width(pillWidth)
                                                .height(30.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f))
                                        )
                                    }
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Elevated center AI Teacher glowing button rising above the docked bar
        items.firstOrNull { it.isCenterHighlight }?.let { center ->
            val selected = center.id == selectedId
            val interaction = remember { MutableInteractionSource() }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 8.dp)
                    .offset(y = (-12).dp)
                    .bouncyPressScale(interaction, pressedScale = 0.92f)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onSelect(center.id) }
                    )
                    .testTag(center.testTag)
            ) {
                Surface(
                    shape = CircleShape,
                    color = barColor,
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 2.dp,
                        brush = Brush.linearGradient(listOf(RoyalPurple, ElectricBlue))
                    ),
                    shadowElevation = if (selected) 14.dp else 10.dp,
                    modifier = Modifier
                        .size(62.dp)
                        .shadow(
                            elevation = if (selected) 16.dp else 10.dp,
                            shape = CircleShape,
                            ambientColor = RoyalPurple.copy(alpha = 0.45f),
                            spotColor = ElectricBlue.copy(alpha = 0.50f)
                        )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (selected) {
                                        listOf(ElectricBlue, RoyalPurple)
                                    } else {
                                        listOf(RoyalPurple, ElectricBlue)
                                    }
                                )
                            )
                    ) {
                        Icon(
                            imageVector = if (selected) center.selectedIcon else center.unselectedIcon,
                            contentDescription = center.label,
                            tint = PureWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = center.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FloatingBottomDock(
    items: List<FloatingDockItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) = DockedBottomNavBar(
    items = items,
    selectedId = selectedId,
    onSelect = onSelect,
    modifier = modifier
)
