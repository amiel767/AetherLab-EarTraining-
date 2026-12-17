package com.eartraining.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

private val SnappyPressEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

private fun Color.darkenForLip(factor: Float = 0.72f): Color =
    copy(red = red * factor, green = green * factor, blue = blue * factor, alpha = alpha)

/**
 * Tactile 3D button matching the v3 Studio Arcade preview:
 * - Solid 4.dp bottom lip (no muddy blurred shadow on dark slate)
 * - Snappy 80ms press translation directly into the lip slot
 * - Subtle top sheen gradient
 * - Respects EarTheme.reducedMotion
 */
@Composable
fun ChunkyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = EarTheme.colors.accentBlue,
    contentColor: Color = EarTheme.colors.onAccentBlue,
    lipColor: Color = containerColor.darkenForLip(),
    height: Dp = 56.dp,
    enabled: Boolean = true,
    leading: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = EarTheme.colors
    val reducedMotion = EarTheme.reducedMotion
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lip = 4.dp

    val faceOffset by animateDpAsState(
        targetValue = if (pressed && enabled) lip else 0.dp,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 80, easing = SnappyPressEasing),
        label = "chunkyFaceOffset",
    )

    val shape = EarTheme.shapes.cardMedium
    val resolvedFace = if (enabled) containerColor else colors.surface2
    val resolvedLip = if (enabled) lipColor else colors.hairline
    val resolvedContent = if (enabled) contentColor else colors.textMuted

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = EarTheme.spacing.minTouchTarget)
            .height(height)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // Solid 3D bottom lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = lip)
                .clip(shape)
                .background(resolvedLip),
        )
        // Tactile face
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height - lip)
                .offset(y = faceOffset)
                .clip(shape)
                .background(resolvedFace)
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF4F7FC).copy(alpha = if (enabled) 0.12f else 0.03f),
                                Color(0xFFF4F7FC).copy(alpha = 0f),
                            ),
                            endY = size.height * 0.55f,
                        )
                    )
                }
                .padding(horizontal = EarTheme.spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            } else if (leading != null) {
                Text(leading, style = EarTheme.typography.labelLarge, color = resolvedContent)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = EarTheme.typography.labelLarge,
                color = resolvedContent,
            )
        }
    }
}
