package com.eartraining.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.domain.Pitch
import com.eartraining.ui.theme.EarTheme
import kotlin.math.cos
import kotlin.math.sin

enum class CircleNotation { Nashville, Letters }

private val exercisePitchClasses = intArrayOf(0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5)
private val exerciseKeyNames = listOf(
    "C", "G", "D", "A", "E", "B", "F#", "Db", "Ab", "Eb", "Bb", "F",
)
private val nashvilleDegrees = arrayOf(
    "I", "bII", "II", "bIII", "III", "IV", "#IV", "V", "bVI", "VI", "bVII", "VII",
)

fun nashvilleDegree(pitchClass: Int, rootPitchClass: Int): String {
    val degree = ((pitchClass - rootPitchClass) % 12 + 12) % 12
    return nashvilleDegrees[degree]
}

@Composable
fun ExerciseCircle(
    rootMidi: Int,
    targetMidi: Int,
    notation: CircleNotation = CircleNotation.Nashville,
    onPitchSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val rootPitchClass = Pitch.pitchClass(rootMidi)
    val targetPitchClass = Pitch.pitchClass(targetMidi)
    val rootIndex = exercisePitchClasses.indexOf(rootPitchClass).coerceAtLeast(0)
    val targetIndex = exercisePitchClasses.indexOf(targetPitchClass).coerceAtLeast(0)
    val rootColor = colors.accentTeal
    val targetColor = colors.accentAmber

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("exercise_circle"),
    ) {
        val diameter = maxWidth
        val outerRadius = diameter * 0.44f
        val innerRadius = diameter * 0.28f
        val centerRadius = diameter * 0.18f
        val labelRadius = diameter * 0.36f

        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerPx = outerRadius.toPx()
            val innerPx = innerRadius.toPx()
            val centerPx = centerRadius.toPx()
            val gap = 1.8f
            val sweep = 30f - gap

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rootColor.copy(alpha = 0.16f),
                        colors.bgCanvas.copy(alpha = 0f),
                    ),
                    center = center,
                    radius = size.minDimension * 0.58f,
                ),
                radius = size.minDimension * 0.58f,
                center = center,
            )

            for (i in 0..11) {
                val isRoot = i == rootIndex
                val isTarget = i == targetIndex
                val angleIndex = (i - rootIndex + 12) % 12
                val start = -105f + angleIndex * 30f + gap / 2f
                val fill = when {
                    isRoot -> rootColor
                    isTarget -> targetColor
                    else -> colors.surface2
                }
                drawRingSegment(
                    center = center,
                    innerRadius = innerPx,
                    outerRadius = outerPx,
                    startAngle = start,
                    sweepAngle = sweep,
                    color = fill,
                )
                drawArc(
                    color = when {
                        isRoot -> Color.White.copy(alpha = 0.65f)
                        isTarget -> targetColor.copy(alpha = 0.95f)
                        else -> colors.hairline.copy(alpha = 0.7f)
                    },
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - outerPx, center.y - outerPx),
                    size = Size(outerPx * 2f, outerPx * 2f),
                    style = Stroke(
                        width = if (isRoot || isTarget) 2.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round,
                    ),
                )
            }

            // Octave case: target shares the root segment, so keep an amber outer marker.
            if (targetIndex == rootIndex) {
                drawArc(
                    color = targetColor,
                    startAngle = -105f + gap / 2f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - outerPx, center.y - outerPx),
                    size = Size(outerPx * 2f, outerPx * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.surface3, colors.bgCanvasBottom),
                    center = center,
                    radius = centerPx,
                ),
                radius = centerPx,
                center = center,
            )
            drawCircle(
                color = colors.hairline,
                radius = centerPx,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = rootColor.copy(alpha = 0.55f),
                radius = centerPx - 3.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        for (i in 0..11) {
            val pitchClass = exercisePitchClasses[i]
            val angleIndex = (i - rootIndex + 12) % 12
            val angle = Math.toRadians(-90.0 + angleIndex * 30.0)
            val x = diameter / 2f + labelRadius * cos(angle).toFloat() - 17.dp
            val y = diameter / 2f + labelRadius * sin(angle).toFloat() - 9.dp
            val label = when (notation) {
                CircleNotation.Nashville -> nashvilleDegree(pitchClass, rootPitchClass)
                CircleNotation.Letters -> exerciseKeyNames[i]
            }
            val isRoot = i == rootIndex
            val isTarget = i == targetIndex
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .width(34.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .testTag("exercise_circle_$i")
                    .semantics { contentDescription = "$label ${exerciseKeyNames[i]}" }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                    ) { onPitchSelected(pitchClass) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = EarTheme.typography.monoBadge.copy(
                        fontSize = if (diameter < 180.dp) 7.sp else 8.sp,
                        fontWeight = if (isRoot || isTarget) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = when {
                        isRoot -> colors.onAccentTeal
                        isTarget -> colors.onAccentAmber
                        else -> colors.textMuted
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = exerciseKeyNames[rootIndex],
                style = EarTheme.typography.titleLarge.copy(
                    fontSize = if (diameter < 180.dp) 22.sp else 26.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.textPrimary,
            )
            Text(
                text = "I",
                style = EarTheme.typography.monoBadge.copy(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = rootColor,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "→ ${nashvilleDegree(targetPitchClass, rootPitchClass)}",
                style = EarTheme.typography.monoBadge.copy(fontSize = 8.sp),
                color = targetColor,
            )
        }
    }
}

private fun DrawScope.drawRingSegment(
    center: Offset,
    innerRadius: Float,
    outerRadius: Float,
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
) {
    val startRad = Math.toRadians(startAngle.toDouble())
    val endRad = Math.toRadians((startAngle + sweepAngle).toDouble())
    val path = Path().apply {
        moveTo(
            center.x + outerRadius * cos(startRad).toFloat(),
            center.y + outerRadius * sin(startRad).toFloat(),
        )
        arcTo(
            rect = Rect(
                center.x - outerRadius,
                center.y - outerRadius,
                center.x + outerRadius,
                center.y + outerRadius,
            ),
            startAngleDegrees = startAngle,
            sweepAngleDegrees = sweepAngle,
            forceMoveTo = false,
        )
        lineTo(
            center.x + innerRadius * cos(endRad).toFloat(),
            center.y + innerRadius * sin(endRad).toFloat(),
        )
        arcTo(
            rect = Rect(
                center.x - innerRadius,
                center.y - innerRadius,
                center.x + innerRadius,
                center.y + innerRadius,
            ),
            startAngleDegrees = startAngle + sweepAngle,
            sweepAngleDegrees = -sweepAngle,
            forceMoveTo = false,
        )
        close()
    }
    drawPath(path = path, color = color)
}
