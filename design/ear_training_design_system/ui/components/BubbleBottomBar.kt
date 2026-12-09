package com.eartraining.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

@Immutable
data class EarNavDestination(
    val id: String,
    val label: String,
)

/**
 * Signature organic fluid/bubble bottom navigation (Section 40.2).
 * Audio-safe: never interrupts playback or blocks touch input.
 */
@Composable
fun BubbleBottomBar(
    destinations: List<EarNavDestination>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EarTheme.colors
    val motion = EarTheme.motion
    val reducedMotion = EarTheme.reducedMotion
    val selectedIndex = destinations.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EarTheme.spacing.md, vertical = EarTheme.spacing.xs)
            .clip(EarTheme.shapes.pill)
            .background(colors.surface1)
            .padding(EarTheme.spacing.xxs)
            .height(56.dp)
    ) {
        val tabWidth = maxWidth / destinations.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = if (reducedMotion) motion.snappySpec(0) else motion.dpBubbleSpring(),
            label = "bubbleOffset"
        )

        // Organic floating bubble pill
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(EarTheme.shapes.pill)
                .background(colors.surface3)
        )

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                val isSelected = dest.id == selectedId
                val labelScale by animateFloatAsState(
                    targetValue = if (isSelected && !reducedMotion) 1.05f else 1f,
                    animationSpec = motion.organicBubbleSpring(),
                    label = "tabScale"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) colors.accentBrass else colors.textSecondary,
                    animationSpec = motion.snappySpec(),
                    label = "tabColor"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(dest.id) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = dest.label,
                        style = EarTheme.typography.labelSmall,
                        color = labelColor,
                        modifier = Modifier.graphicsLayer {
                            scaleX = labelScale
                            scaleY = labelScale
                        }
                    )
                }
            }
        }
    }
}
