package com.eartraining.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

enum class SurfaceLevel { Base, Elevated, Interactive }

/**
 * Depth-over-borders container enforcing consistent tonal steps and 4dp/8dp padding.
 */
@Composable
fun EarSurface(
    modifier: Modifier = Modifier,
    level: SurfaceLevel = SurfaceLevel.Base,
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = EarTheme.spacing.md,
    backgroundColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = EarTheme.colors
    val resolvedBg = backgroundColor ?: when (level) {
        SurfaceLevel.Base -> colors.surface1
        SurfaceLevel.Elevated -> colors.surface2
        SurfaceLevel.Interactive -> colors.surface3
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(resolvedBg)
            .padding(contentPadding),
        content = content
    )
}
