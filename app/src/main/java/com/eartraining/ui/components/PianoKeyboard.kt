package com.eartraining.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.domain.Pitch
import com.eartraining.ui.theme.EarTheme
import kotlin.math.floor

private val whiteOffsets = listOf(0, 2, 4, 5, 7, 9, 11)
private val blackOffsets = listOf(1, 3, 6, 8, 10)
private val blackAnchors = listOf(0, 1, 3, 4, 5)

@Composable
fun PianoKeyboard(
    startMidi: Int = 60,
    octaves: Int = 2,
    rootMidi: Int? = null,
    targetMidi: Int? = null,
    onKey: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    height: Dp = 124.dp,
    showLabels: Boolean = true,
) {
    val colors = EarTheme.colors
    val whiteCount = octaves * 7
    val whiteMidi = buildList {
        repeat(octaves) { octave ->
            whiteOffsets.forEach { add(startMidi + octave * 12 + it) }
        }
    }
    val blackKeys = buildList {
        repeat(octaves) { octave ->
            blackOffsets.forEachIndexed { index, offset ->
                add(
                    Triple(
                        startMidi + octave * 12 + offset,
                        octave * 7 + blackAnchors[index],
                        index,
                    )
                )
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("piano_keyboard")
            .semantics {
                contentDescription = "Piano keyboard, ${Pitch.name(startMidi)} to ${Pitch.name(startMidi + octaves * 12 - 1)}"
            }
            .pointerInput(startMidi, octaves) {
                detectTapGestures { tap ->
                    val whiteWidth = size.width.toFloat() / whiteCount
                    val blackHeight = size.height * 0.62f
                    val blackWidth = whiteWidth * 0.62f
                    val hitBlack = blackKeys.firstOrNull { (midi, anchor, _) ->
                        val centerX = (anchor + 1) * whiteWidth
                        val left = centerX - blackWidth / 2f
                        tap.y < blackHeight && tap.x >= left && tap.x <= left + blackWidth
                    }
                    val midi = hitBlack?.first ?: run {
                        val index = floor(tap.x / whiteWidth).toInt().coerceIn(0, whiteCount - 1)
                        whiteMidi[index]
                    }
                    onKey(midi)
                }
            },
    ) {
        val whiteWidth = size.width / whiteCount
        val keyHeight = size.height
        val lip = 3.dp.toPx()
        val radius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        val whiteFace = colors.textPrimary
        val whiteLip = colors.hairline
        val blackFace = colors.well
        val blackLip = colors.bgCanvasBottom
        val ink = colors.bgCanvasBottom
        val whiteLabel = colors.textSecondary

        whiteMidi.forEachIndexed { index, midi ->
            val x = index * whiteWidth
            drawRoundRect(
                color = whiteLip,
                topLeft = Offset(x + 1.dp.toPx(), lip),
                size = Size(whiteWidth - 2.dp.toPx(), keyHeight - lip),
                cornerRadius = radius,
            )
            val face = when (midi) {
                rootMidi -> colors.accentBlue
                targetMidi -> colors.accentSage
                else -> whiteFace
            }
            drawRoundRect(
                color = face,
                topLeft = Offset(x + 1.dp.toPx(), 0f),
                size = Size(whiteWidth - 2.dp.toPx(), keyHeight - lip),
                cornerRadius = radius,
            )
            if (showLabels || midi == rootMidi || midi == targetMidi) {
                drawContext.canvas.nativeCanvas.drawText(
                    Pitch.name(midi),
                    x + whiteWidth / 2f,
                    keyHeight - 8.dp.toPx(),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (midi == rootMidi || midi == targetMidi) ink.toArgb() else whiteLabel.toArgb()
                        textSize = 8.sp.toPx()
                        textAlign = Paint.Align.CENTER
                    },
                )
            }
        }

        blackKeys.forEach { (midi, anchor, _) ->
            val blackWidth = whiteWidth * 0.62f
            val centerX = (anchor + 1) * whiteWidth
            val left = centerX - blackWidth / 2f
            val blackHeight = keyHeight * 0.62f
            drawRoundRect(
                color = blackLip,
                topLeft = Offset(left, 2.dp.toPx()),
                size = Size(blackWidth, blackHeight),
                cornerRadius = radius,
            )
            val face = when (midi) {
                rootMidi -> colors.accentBlue
                targetMidi -> colors.accentSage
                else -> blackFace
            }
            drawRoundRect(
                color = face,
                topLeft = Offset(left, 0f),
                size = Size(blackWidth, blackHeight - 2.dp.toPx()),
                cornerRadius = radius,
            )
            if (showLabels || midi == rootMidi || midi == targetMidi) {
                drawContext.canvas.nativeCanvas.drawText(
                    Pitch.name(midi),
                    centerX,
                    blackHeight - 6.dp.toPx(),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (midi == rootMidi || midi == targetMidi) ink.toArgb() else colors.textPrimary.toArgb()
                        textSize = 6.5.sp.toPx()
                        textAlign = Paint.Align.CENTER
                    },
                )
            }
        }
    }
}

private fun Color.toArgb(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(),
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt(),
)
