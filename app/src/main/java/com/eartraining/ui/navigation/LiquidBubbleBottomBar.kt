package com.eartraining.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme

@Immutable
data class LiquidNavItem(
    val tab: AppTab,
    val label: String,
    val glyph: String,
)

/**
 * Liquid bubble-notch bottom navigation bar (inspired by fluid cutout references).
 * Audio-safe: never interrupts AudioEngine playback on tab switch.
 */
@Composable
fun LiquidBubbleBottomBar(
    items: List<LiquidNavItem>,
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
) {
    val colors = EarTheme.colors
    val selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)

    // Calm non-bouncing center for the concave notch; bouncy spring for the floating bubble orb
    val notchFraction by animateFloatAsState(
        targetValue = (selectedIndex + 0.5f) / items.size.coerceAtLeast(1),
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.88f, stiffness = 420f),
        label = "notchCenter"
    )
    val bubbleFraction by animateFloatAsState(
        targetValue = (selectedIndex + 0.5f) / items.size.coerceAtLeast(1),
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "bubbleCenter"
    )

    val barPath = remember { Path() }
    val rimPath = remember { Path() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = EarTheme.spacing.md, vertical = EarTheme.spacing.xs)
            .height(84.dp)
            .testTag("bottom_bar")
    ) {
        val barHeight = 64.dp
        val orbSize = 46.dp
        val bubbleX = (maxWidth * bubbleFraction) - (orbSize / 2)

        // Concave liquid-notch pill bar
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight)
        ) {
            val w = size.width
            val h = size.height
            val corner = 24.dp.toPx()
            val notchCenter = w * notchFraction
            val notchHalfWidth = 38.dp.toPx()
            val notchDepth = 24.dp.toPx()

            barPath.reset()
            barPath.apply {
                moveTo(corner, 0f)
                val leftNotchStart = (notchCenter - notchHalfWidth).coerceAtLeast(corner)
                val rightNotchEnd = (notchCenter + notchHalfWidth).coerceAtMost(w - corner)

                lineTo(leftNotchStart, 0f)
                // Smooth cubic bezier dip into the liquid notch
                cubicTo(
                    leftNotchStart + notchHalfWidth * 0.42f, 0f,
                    notchCenter - notchHalfWidth * 0.45f, notchDepth,
                    notchCenter, notchDepth
                )
                cubicTo(
                    notchCenter + notchHalfWidth * 0.45f, notchDepth,
                    rightNotchEnd - notchHalfWidth * 0.42f, 0f,
                    rightNotchEnd, 0f
                )
                lineTo(w - corner, 0f)
                // Right rounded end
                cubicTo(w, 0f, w, h, w - corner, h)
                lineTo(corner, h)
                // Left rounded end
                cubicTo(0f, h, 0f, 0f, corner, 0f)
                close()
            }

            drawPath(path = barPath, color = colors.surface1)

            // Subtle luminous accent rim along the top curve
            rimPath.reset()
            rimPath.apply {
                val leftNotchStart = (notchCenter - notchHalfWidth).coerceAtLeast(corner)
                val rightNotchEnd = (notchCenter + notchHalfWidth).coerceAtMost(w - corner)
                moveTo(corner, 0f)
                lineTo(leftNotchStart, 0f)
                cubicTo(
                    leftNotchStart + notchHalfWidth * 0.42f, 0f,
                    notchCenter - notchHalfWidth * 0.45f, notchDepth,
                    notchCenter, notchDepth
                )
                cubicTo(
                    notchCenter + notchHalfWidth * 0.45f, notchDepth,
                    rightNotchEnd - notchHalfWidth * 0.42f, 0f,
                    rightNotchEnd, 0f
                )
                lineTo(w - corner, 0f)
            }
            drawPath(
                path = rimPath,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, colors.accentTeal.copy(alpha = 0.65f), Color.Transparent)
                ),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Floating luminous bubble orb sitting in the notch
        Box(
            modifier = Modifier
                .offset(x = bubbleX, y = 0.dp)
                .size(orbSize)
                .clip(CircleShape)
                .testTag("tab_capsule"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.accentTeal, colors.accentBlue)
                    )
                )
            }
            Text(
                text = items[selectedIndex].glyph,
                style = EarTheme.typography.titleMedium,
                color = colors.onAccentTeal
            )
        }

        // Interactive tab targets
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(barHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = item.tab == selectedTab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Color.Transparent else colors.textSecondary,
                    animationSpec = tween(140),
                    label = "tabGlyphColor"
                )
                val labelYOffset by animateDpAsState(
                    targetValue = if (isSelected) 12.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
                    label = "tabLabelY"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .testTag("tab_${item.tab.name}")
                        .semantics { contentDescription = item.label }
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onTabSelected(item.tab) },
                    contentAlignment = Alignment.Center
                ) {
                    if (!isSelected) {
                        Text(
                            text = item.glyph,
                            style = EarTheme.typography.titleMedium,
                            color = textColor,
                            modifier = Modifier.graphicsLayer { translationY = labelYOffset.toPx() }
                        )
                    } else {
                        Text(
                            text = item.label,
                            style = EarTheme.typography.monoBadge.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.2.sp,
                            ),
                            color = colors.accentTeal,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
