package com.eartraining.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme

@Immutable
data class ToggleTabItem<T>(
    val key: T,
    val label: String,
    @param:DrawableRes val iconRes: Int,
)

/**
 * Floating Smoked-Glass Capsule Dock (v3).
 *
 * Keeps the exact signature and testTags (bottom_bar, tab_indicator, tab_<key>)
 * of the existing ToggleBottomBar while adding:
 * - Spring-sliding active pill with crisp rim border
 * - Icon lift & spring scale bounce
 * - Crisp concise tab label + animated active dot indicator
 */
@Composable
fun <T> ToggleBottomBar(
    items: List<ToggleTabItem<T>>,
    selected: T,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
) {
    if (items.isEmpty()) return

    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val selectedIndex = items.indexOfFirst { it.key == selected }.coerceAtLeast(0)

    val outerRadius = 26.dp
    val inset = 6.dp
    val innerRadius = outerRadius - inset // 20.dp nested corner math
    val trackShape = RoundedCornerShape(outerRadius)
    val thumbShape = RoundedCornerShape(innerRadius)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .height(68.dp)
            .testTag("bottom_bar"),
    ) {
        val segmentWidth = (maxWidth - inset * 2) / items.size.toFloat()

        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.toFloat(),
            animationSpec = if (reducedMotion) {
                snap()
            } else {
                spring(dampingRatio = 0.78f, stiffness = 420f)
            },
            label = "dockThumbOffset",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 14.dp,
                    shape = trackShape,
                    ambientColor = colors.bgCanvasBottom,
                    spotColor = colors.bgCanvasBottom,
                )
                .clip(trackShape)
                .background(colors.dockBg)
                .drawWithContent {
                    drawContent()
                    val strokePx = 1.5.dp.toPx()
                    val half = strokePx / 2f
                    val radiusPx = outerRadius.toPx() - half
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.dockBorder,
                                colors.dockBorder.copy(alpha = 0.4f),
                            ),
                        ),
                        topLeft = Offset(half, half),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx),
                    )
                }
                .padding(inset),
        ) {
            // Sliding raised active pill
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .background(colors.dockPill)
                    .drawWithContent {
                        drawContent()
                        val strokePx = 1.5.dp.toPx()
                        val half = strokePx / 2f
                        val radiusPx = innerRadius.toPx() - half
                        drawRoundRect(
                            color = colors.dockPillEdge,
                            topLeft = Offset(half, half),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = strokePx),
                        )
                    }
                    .testTag("tab_indicator"),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
            ) {
                items.forEach { item ->
                    val isSelected = item.key == selected
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) colors.accentBlue else colors.textMuted,
                        animationSpec = tween(if (reducedMotion) 0 else 160),
                        label = "dockTint",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.10f else 0.96f,
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                        },
                        label = "dockIconScale",
                    )
                    val iconLiftY by animateDpAsState(
                        targetValue = if (isSelected) (-2).dp else 0.dp,
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                        },
                        label = "dockIconLift",
                    )
                    val dotScale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring(dampingRatio = 0.65f, stiffness = 460f)
                        },
                        label = "dockDotScale",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("tab_${item.key}")
                            .semantics { contentDescription = item.label }
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelected(item.key) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier
                                .size(20.dp)
                                .offset(y = iconLiftY)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 11.sp),
                            color = tint,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                    alpha = dotScale
                                }
                                .clip(CircleShape)
                                .background(colors.accentBlue),
                        )
                    }
                }
            }
        }
    }
}
