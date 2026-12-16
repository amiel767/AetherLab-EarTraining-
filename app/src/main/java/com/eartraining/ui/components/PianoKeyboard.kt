package com.eartraining.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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

private val IvoryTop = Color(0xFFFBF6E9)
private val IvoryMid = Color(0xFFEDE4D2)
private val IvoryLow = Color(0xFFD2C7B2)
private val BlackTop = Color(0xFF3D4657)
private val BlackMid = Color(0xFF171D27)
private val BlackLow = Color(0xFF070A0F)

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
    val haptic = LocalHapticFeedback.current
    var pressedMidi by remember { mutableStateOf<Int?>(null) }
    val press by animateFloatAsState(
        targetValue = if (pressedMidi != null) 1f else 0f,
        animationSpec = tween(80),
        label = "pianoKeyPress",
    )
    val whiteCount = octaves * 7
    val whiteMidi = buildList {
        repeat(octaves) { octave ->
            whiteOffsets.forEach { add(startMidi + octave * 12 + it) }
        }
    }
    val blackKeys = buildList {
        repeat(octaves) { octave ->
            blackOffsets.forEachIndexed { index, offset ->
                add(Triple(startMidi + octave * 12 + offset, octave * 7 + blackAnchors[index], index))
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("piano_keyboard")
            .semantics {
                contentDescription =
                    "Piano keyboard, ${Pitch.name(startMidi)} to ${Pitch.name(startMidi + octaves * 12 - 1)}"
            }
            .pointerInput(startMidi, octaves) {
                fun keyAt(x: Float, y: Float): Int {
                    val side = 5.dp.toPx()
                    val top = 10.dp.toPx()
                    val bottom = 6.dp.toPx()
                    val contentWidth = size.width.toFloat() - side * 2f
                    val contentHeight = size.height.toFloat() - top - bottom
                    val whiteWidth = contentWidth / whiteCount
                    val blackHeight = contentHeight * 0.62f
                    val blackWidth = whiteWidth * 0.56f
                    val localX = x - side
                    val localY = y - top
                    val hitBlack = blackKeys.firstOrNull { (_, anchor, _) ->
                        val centerX = (anchor + 1) * whiteWidth
                        val left = centerX - blackWidth / 2f
                        localY in 0f..blackHeight && localX >= left && localX <= left + blackWidth
                    }
                    return hitBlack?.first ?: run {
                        val index = floor(localX / whiteWidth).toInt().coerceIn(0, whiteCount - 1)
                        whiteMidi[index]
                    }
                }

                detectTapGestures(
                    onPress = { offset ->
                        pressedMidi = keyAt(offset.x, offset.y)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressedMidi = null
                        }
                    },
                    onTap = { offset -> onKey(keyAt(offset.x, offset.y)) },
                )
            },
    ) {
        val bedTop = 10.dp.toPx()
        val bedSide = 5.dp.toPx()
        val bedBottom = 6.dp.toPx()
        val contentWidth = size.width - bedSide * 2f
        val contentHeight = size.height - bedTop - bedBottom
        val whiteWidth = contentWidth / whiteCount
        val whiteGap = 1.2.dp.toPx()
        val whiteLip = 5.dp.toPx()
        val faceHeight = contentHeight - whiteLip
        val blackHeight = contentHeight * 0.62f
        val blackWidth = whiteWidth * 0.56f
        val blackLip = 4.dp.toPx()
        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        val bedRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        val pressDepth = 3.5.dp.toPx() * press
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

        drawRoundRect(
            color = colors.bgCanvasBottom.copy(alpha = 0.55f),
            topLeft = Offset(0f, 3.dp.toPx()),
            size = Size(size.width, size.height - 3.dp.toPx()),
            cornerRadius = bedRadius,
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.surface2, colors.well, colors.bgCanvasBottom),
                startY = 0f,
                endY = size.height,
            ),
            size = size,
            cornerRadius = bedRadius,
        )
        drawRoundRect(
            color = colors.textPrimary.copy(alpha = 0.07f),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
            cornerRadius = CornerRadius(17.dp.toPx(), 17.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )

        val feltHeight = 4.dp.toPx()
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.bgCanvasBottom,
                    colors.accentDanger.copy(alpha = 0.55f),
                    colors.bgCanvasBottom,
                ),
                startX = bedSide,
                endX = bedSide + contentWidth,
            ),
            topLeft = Offset(bedSide, bedTop - feltHeight),
            size = Size(contentWidth, feltHeight),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
        )
        drawLine(
            color = colors.textPrimary.copy(alpha = 0.12f),
            start = Offset(bedSide, bedTop - feltHeight),
            end = Offset(bedSide + contentWidth, bedTop - feltHeight),
            strokeWidth = 0.8.dp.toPx(),
            cap = StrokeCap.Round,
        )

        whiteMidi.forEachIndexed { index, midi ->
            val x = bedSide + index * whiteWidth + whiteGap / 2f
            val w = whiteWidth - whiteGap
            val isPressed = pressedMidi == midi
            val depth = if (isPressed) pressDepth else 0f
            val top = bedTop + depth
            val faceBottom = top + faceHeight - depth
            val isRoot = midi == rootMidi
            val isTarget = midi == targetMidi
            val faceColors = when {
                isRoot -> listOf(
                    lerp(colors.accentBlue, Color.White, 0.55f),
                    colors.accentBlue,
                    lerp(colors.accentBlue, colors.bgCanvasBottom, 0.25f),
                )
                isTarget -> listOf(
                    lerp(colors.accentSage, Color.White, 0.55f),
                    colors.accentSage,
                    lerp(colors.accentSage, colors.bgCanvasBottom, 0.25f),
                )
                else -> listOf(IvoryTop, IvoryMid, IvoryLow)
            }

            drawRoundRect(
                color = colors.bgCanvasBottom.copy(alpha = 0.42f),
                topLeft = Offset(x + 1.dp.toPx(), bedTop + 3.dp.toPx()),
                size = Size(w, contentHeight - 3.dp.toPx()),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lerp(faceColors[1], colors.bgCanvasBottom, 0.18f),
                        lerp(faceColors[2], colors.bgCanvasBottom, 0.55f),
                    ),
                    startY = faceBottom,
                    endY = bedTop + contentHeight,
                ),
                topLeft = Offset(x, faceBottom - 1.dp.toPx()),
                size = Size(w, whiteLip + 1.dp.toPx()),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.verticalGradient(faceColors, startY = top, endY = faceBottom),
                topLeft = Offset(x, top),
                size = Size(w, faceBottom - top),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.Transparent,
                        colors.bgCanvasBottom.copy(alpha = 0.13f),
                    ),
                    startX = x,
                    endX = x + w,
                ),
                topLeft = Offset(x, top),
                size = Size(w, faceBottom - top),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, colors.bgCanvasBottom.copy(alpha = 0.20f)),
                    startY = top + (faceBottom - top) * 0.68f,
                    endY = faceBottom,
                ),
                topLeft = Offset(x, top + (faceBottom - top) * 0.68f),
                size = Size(w, (faceBottom - top) * 0.32f),
                cornerRadius = radius,
            )
            if (isPressed) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.10f * press),
                    topLeft = Offset(x, top),
                    size = Size(w, faceBottom - top),
                    cornerRadius = radius,
                )
            }
            drawLine(
                color = Color.White.copy(alpha = 0.62f),
                start = Offset(x + 3.dp.toPx(), top + 1.dp.toPx()),
                end = Offset(x + w - 3.dp.toPx(), top + 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
            if (w > 22.dp.toPx()) {
                repeat(2) { grain ->
                    val gx = x + w * (0.30f + grain * 0.38f)
                    drawLine(
                        color = colors.textSecondary.copy(alpha = 0.055f),
                        start = Offset(gx, top + (faceBottom - top) * 0.18f),
                        end = Offset(gx, faceBottom - (faceBottom - top) * 0.10f),
                        strokeWidth = 0.7.dp.toPx(),
                    )
                }
            }
            if (showLabels || isRoot || isTarget) {
                labelPaint.color = if (isRoot || isTarget) {
                    colors.bgCanvasBottom.toArgb()
                } else {
                    colors.bgCanvasBottom.copy(alpha = 0.62f).toArgb()
                }
                labelPaint.textSize = 8.sp.toPx()
                drawContext.canvas.nativeCanvas.drawText(
                    Pitch.name(midi),
                    x + w / 2f,
                    faceBottom - 7.dp.toPx(),
                    labelPaint,
                )
            }
        }

        blackKeys.forEach { (midi, anchor, _) ->
            val centerX = bedSide + (anchor + 1) * whiteWidth
            val left = centerX - blackWidth / 2f
            val isPressed = pressedMidi == midi
            val depth = if (isPressed) pressDepth else 0f
            val top = bedTop + 1.5.dp.toPx() + depth
            val h = blackHeight - blackLip - depth
            val isRoot = midi == rootMidi
            val isTarget = midi == targetMidi
            val faceColors = when {
                isRoot -> listOf(
                    lerp(colors.accentBlue, Color.White, 0.30f),
                    colors.accentBlue,
                    lerp(colors.accentBlue, colors.bgCanvasBottom, 0.55f),
                )
                isTarget -> listOf(
                    lerp(colors.accentSage, Color.White, 0.30f),
                    colors.accentSage,
                    lerp(colors.accentSage, colors.bgCanvasBottom, 0.55f),
                )
                else -> listOf(BlackTop, BlackMid, BlackLow)
            }

            drawRoundRect(
                color = Color.Black.copy(alpha = 0.14f),
                topLeft = Offset(left + blackWidth - 1.dp.toPx(), top + 4.dp.toPx()),
                size = Size(3.dp.toPx(), h * 0.82f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.62f),
                topLeft = Offset(left + 2.dp.toPx(), top + 3.dp.toPx()),
                size = Size(blackWidth, h + blackLip),
                cornerRadius = radius,
            )
            drawRoundRect(
                color = BlackLow,
                topLeft = Offset(left, top + blackLip * 0.55f),
                size = Size(blackWidth, h + blackLip),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.verticalGradient(faceColors, startY = top, endY = top + h),
                topLeft = Offset(left, top),
                size = Size(blackWidth, h),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.20f),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.08f),
                    ),
                    startX = left,
                    endX = left + blackWidth,
                ),
                topLeft = Offset(left, top),
                size = Size(blackWidth, h),
                cornerRadius = radius,
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                    startY = top + 1.dp.toPx(),
                    endY = top + h * 0.34f,
                ),
                topLeft = Offset(left + 2.dp.toPx(), top + 1.dp.toPx()),
                size = Size(blackWidth - 4.dp.toPx(), h * 0.32f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            drawLine(
                color = Color.White.copy(alpha = 0.13f),
                start = Offset(left + blackWidth - 1.dp.toPx(), top + 4.dp.toPx()),
                end = Offset(left + blackWidth - 1.dp.toPx(), top + h - 4.dp.toPx()),
                strokeWidth = 0.8.dp.toPx(),
            )
            if (isPressed) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.14f * press),
                    topLeft = Offset(left, top),
                    size = Size(blackWidth, h),
                    cornerRadius = radius,
                )
            }
            if (showLabels || isRoot || isTarget) {
                labelPaint.color = if (isRoot || isTarget) {
                    colors.bgCanvasBottom.toArgb()
                } else {
                    colors.textPrimary.copy(alpha = 0.80f).toArgb()
                }
                labelPaint.textSize = 6.5.sp.toPx()
                drawContext.canvas.nativeCanvas.drawText(
                    Pitch.name(midi),
                    centerX,
                    top + h - 6.dp.toPx(),
                    labelPaint,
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
