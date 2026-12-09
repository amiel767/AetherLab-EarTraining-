package com.eartraining.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

@Composable
fun WaveformStrip(
    peaks: FloatArray,
    modifier: Modifier = Modifier,
    color: Color = EarTheme.colors.accentBlue,
    dimColor: Color = EarTheme.colors.surface3,
) {
    Canvas(modifier) {
        if (peaks.isEmpty()) return@Canvas
        val slotWidth = size.width / peaks.size
        val gap = slotWidth * 0.22f
        val barWidth = (slotWidth - gap).coerceAtLeast(1f)
        val minHeight = 2.dp.toPx()
        peaks.forEachIndexed { index, peak ->
            val normalized = peak.coerceIn(0f, 1f)
            val barHeight = (normalized * size.height * 0.92f).coerceAtLeast(minHeight)
            val top = (size.height - barHeight) / 2f
            drawRoundRect(
                color = if (normalized > 0.04f) color.copy(alpha = 0.88f) else dimColor,
                topLeft = Offset(index * slotWidth + gap / 2f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth * 0.45f),
            )
        }
    }
}
