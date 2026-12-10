package com.eartraining.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val majorKeys = listOf("C", "G", "D", "A", "E", "B", "F#", "Db", "Ab", "Eb", "Bb", "F")
private val minorKeys = listOf("Am", "Em", "Bm", "F#m", "C#m", "G#m", "D#m", "Bbm", "Fm", "Cm", "Gm", "Dm")
private val pitchClasses = listOf(0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5)

fun circleIndexForPitchClass(pitchClass: Int): Int =
    pitchClasses.indexOf(((pitchClass % 12) + 12) % 12).coerceAtLeast(0)

fun circleKeyName(pitchClass: Int): String = majorKeys[circleIndexForPitchClass(pitchClass)]

fun circleRelativeMinor(pitchClass: Int): String = minorKeys[circleIndexForPitchClass(pitchClass)]

fun circleSignature(pitchClass: Int): String {
    val sharps = listOf(0, 1, 2, 3, 4, 5, 6, 5, 4, 3, 2, 1)
    val flats = listOf(0, 0, 0, 0, 0, 0, 0, 5, 4, 3, 2, 1)
    val index = circleIndexForPitchClass(pitchClass)
    val count = if (index <= 6) sharps[index] else flats[index]
    return when {
        count == 0 -> "0 sharps"
        count == 1 -> if (index <= 6) "1 sharp" else "1 flat"
        index <= 6 -> "$count sharps"
        else -> "$count flats"
    }
}

@Composable
fun CircleOfFifths(
    selectedPitchClass: Int,
    modifier: Modifier = Modifier,
    targetPitchClass: Int? = null,
    compact: Boolean = false,
    onKeySelected: (Int) -> Unit = {},
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val selectedIndex = circleIndexForPitchClass(selectedPitchClass)
    val targetIndex = targetPitchClass?.let(::circleIndexForPitchClass)

    BoxWithConstraints(
        modifier = modifier
            .testTag("circle_of_fifths")
            .then(if (compact) Modifier.size(164.dp) else Modifier.size(228.dp)),
    ) {
        val diameter = min(maxWidth.value, maxHeight.value)
        val radius = diameter * 0.36f
        val labelWidth = if (compact) 30.dp else 38.dp
        val labelHeight = if (compact) 20.dp else 24.dp

        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val r = radius.dp.toPx()
            drawCircle(
                color = colors.hairline,
                radius = r,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            if (targetIndex != null && targetIndex != selectedIndex) {
                var diff = (targetIndex - selectedIndex + 12) % 12
                if (diff > 6) diff -= 12
                drawArc(
                    color = colors.accentAmber,
                    startAngle = -90f + selectedIndex * 30f,
                    sweepAngle = diff * 30f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        majorKeys.forEachIndexed { index, label ->
            val angle = Math.toRadians(-90.0 + index * 30.0)
            val x = (diameter / 2f + radius * cos(angle).toFloat()).dp - labelWidth / 2
            val y = (diameter / 2f + radius * sin(angle).toFloat()).dp - labelHeight / 2
            val isSelected = index == selectedIndex
            val isTarget = index == targetIndex
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .width(labelWidth)
                    .height(labelHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) colors.accentBlue else colors.surface1)
                    .then(
                        if (isTarget && !isSelected) {
                            Modifier.border(2.dp, colors.accentAmber, RoundedCornerShape(50))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(role = Role.Button) { onKeySelected(pitchClasses[index]) }
                    .testTag("circle_key_$label")
                    .semantics { contentDescription = "$label major" },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = typography.monoBadge.copy(fontSize = if (compact) 8.sp else 10.sp),
                    color = if (isSelected) colors.onAccentBlue else colors.textPrimary,
                )
            }
        }

        if (!compact) {
            minorKeys.forEachIndexed { index, label ->
                val angle = Math.toRadians(-90.0 + index * 30.0)
                val innerRadius = radius * 0.66f
                val x = (diameter / 2f + innerRadius * cos(angle).toFloat()).dp - 15.dp
                val y = (diameter / 2f + innerRadius * sin(angle).toFloat()).dp - 8.dp
                Text(
                    label,
                    modifier = Modifier.offset(x = x, y = y).width(30.dp),
                    style = typography.monoBadge.copy(fontSize = 8.sp),
                    color = colors.textMuted,
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                circleKeyName(selectedPitchClass),
                style = if (compact) typography.titleMedium else typography.titleLarge,
                color = colors.textPrimary,
            )
            Text(
                "major",
                style = typography.monoBadge.copy(fontSize = if (compact) 8.sp else 9.sp),
                color = colors.textMuted,
            )
            Text(
                circleSignature(selectedPitchClass),
                style = typography.monoBadge.copy(fontSize = if (compact) 7.sp else 8.sp),
                color = colors.accentAmber,
            )
        }
    }
}
