package com.eartraining.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

private fun Color.darken(factor: Float = 0.74f): Color =
    copy(red = red * factor, green = green * factor, blue = blue * factor, alpha = alpha)

@Composable
fun ChunkyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = EarTheme.colors.accentBlue,
    contentColor: Color = EarTheme.colors.onAccentBlue,
    lipColor: Color = containerColor.darken(),
    height: Dp = 56.dp,
    enabled: Boolean = true,
    leading: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val faceOffset by animateDpAsState(
        targetValue = if (pressed && enabled) 2.dp else 0.dp,
        label = "chunkyFace",
    )
    val shape = EarTheme.shapes.cardMedium
    val lip = 3.dp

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = lip)
                .clip(shape)
                .background(if (enabled) lipColor else EarTheme.colors.surface2),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height - lip)
                .offset(y = faceOffset)
                .shadow(
                    elevation = 6.dp,
                    shape = shape,
                    ambientColor = EarTheme.colors.bgCanvasBottom,
                    spotColor = EarTheme.colors.bgCanvasBottom,
                )
                .clip(shape)
                .background(if (enabled) containerColor else EarTheme.colors.surface2)
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                            endY = size.height * 0.55f,
                        )
                    )
                }
                .padding(horizontal = EarTheme.spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Text(leading, style = EarTheme.typography.labelLarge, color = contentColor)
                Text("  ", style = EarTheme.typography.labelLarge, color = contentColor)
            }
            Text(
                text = label,
                style = EarTheme.typography.labelLarge,
                color = if (enabled) contentColor else EarTheme.colors.textMuted,
            )
        }
    }
}
