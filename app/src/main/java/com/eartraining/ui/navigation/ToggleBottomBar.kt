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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
 * Smoked Glass Lens segmented bottom bar for AetherLab.
 *
 * Geometry & craft:
 * - Track: 64.dp height, 24.dp outer radius, 5.dp inset -> 19.dp inner thumb radius
 * - Smoked glass surface: translucent bgCanvasBottom + inner specular rim (drawn inside bounds
 *   after clip to avoid half-stroke clipping)
 * - Raised lens thumb: tonal surface3 -> surface2 vertical gradient with top specular highlight
 * - Motion: M3E spring (dampingRatio = 0.78f, stiffness = 420f), respecting reducedMotion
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
    val selectedIndex = items.indexOfFirst { it.key == selected }.coerceAtLeast(0)

    val outerRadius = 24.dp
    val inset = 5.dp
    val innerRadius = outerRadius - inset // 19.dp nested corner math
    val trackShape = RoundedCornerShape(outerRadius)
    val thumbShape = RoundedCornerShape(innerRadius)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(64.dp)
            .testTag("bottom_bar"),
    ) {
        val segmentWidth = (maxWidth - inset * 2) / items.size.toFloat()

        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.toFloat(),
            animationSpec = if (reducedMotion) {
                snap()
            } else {
                spring(
                    dampingRatio = 0.78f,
                    stiffness = 420f,
                )
            },
            label = "smokedGlassThumbOffset",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 16.dp,
                    shape = trackShape,
                    ambientColor = colors.bgCanvasBottom,
                    spotColor = colors.bgCanvasBottom,
                )
                .clip(trackShape)
                .background(colors.bgCanvasBottom.copy(alpha = 0.80f))
                .drawWithContent {
                    drawContent()
                    // Draw 1.dp inner specular rim (top brighter -> bottom subtle) inside clipped bounds
                    val strokePx = 1.dp.toPx()
                    val halfStroke = strokePx / 2f
                    val radiusPx = outerRadius.toPx() - halfStroke
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.textPrimary.copy(alpha = 0.14f),
                                colors.textPrimary.copy(alpha = 0.04f),
                            ),
                        ),
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx),
                    )
                }
                .padding(inset),
        ) {
            // Raised Smoked Lens Thumb
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = 6.dp,
                        shape = thumbShape,
                        ambientColor = colors.bgCanvasBottom,
                        spotColor = colors.bgCanvasBottom,
                    )
                    .clip(thumbShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.surface3.copy(alpha = 0.94f),
                                colors.surface2.copy(alpha = 0.88f),
                            ),
                        ),
                    )
                    .drawWithContent {
                        drawContent()
                        // Top-edge specular sheen fading to same color alpha 0 (never Color.Transparent)
                        val strokePx = 1.dp.toPx()
                        val halfStroke = strokePx / 2f
                        val radiusPx = innerRadius.toPx() - halfStroke
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    colors.textPrimary.copy(alpha = 0.18f),
                                    colors.textPrimary.copy(alpha = 0f),
                                ),
                            ),
                            topLeft = Offset(halfStroke, halfStroke),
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

                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) colors.accentBlue else colors.textSecondary,
                        animationSpec = tween(if (reducedMotion) 0 else 140),
                        label = "smokedGlassIconTint",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                        animationSpec = tween(if (reducedMotion) 0 else 140),
                        label = "smokedGlassLabelColor",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 0.94f,
                        animationSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow,
                            )
                        },
                        label = "smokedGlassIconScale",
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
                            tint = iconTint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.label,
                            style = EarTheme.typography.monoBadge.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 0.1.sp,
                                fontWeight = if (isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                            ),
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}