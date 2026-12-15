package com.eartraining.ui.circle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme
import kotlin.math.cos
import kotlin.math.sin

private val majorKeys = listOf(
    "C", "G", "D", "A", "E", "B", "F#", "Db", "Ab", "Eb", "Bb", "F",
)
private val minorKeys = listOf(
    "Am", "Em", "Bm", "F#m", "C#m", "G#m", "D#m", "Bbm", "Fm", "Cm", "Gm", "Dm",
)
private val signatures = listOf(
    "0", "1#", "2#", "3#", "4#", "5#", "6#", "5b", "4b", "3b", "2b", "1b",
)

// One hue per fifth. The order is the circle itself, not a decorative rainbow.
private val wheelColors = listOf(
    Color(0xFF8FB2E8),
    Color(0xFF7FA6DD),
    Color(0xFFA6B7D6),
    Color(0xFFC2A6B8),
    Color(0xFFC2587A),
    Color(0xFFCC7A6A),
    Color(0xFFD8A24A),
    Color(0xFFC98F4E),
    Color(0xFFA89A6A),
    Color(0xFF86A394),
    Color(0xFF6F8F86),
    Color(0xFF5F7F7A),
)

private fun signatureText(index: Int): String = when (index) {
    0 -> "0 SHARPS"
    1 -> "1 SHARP"
    7 -> "5 FLATS"
    in 2..6 -> "${index} SHARPS"
    else -> "${12 - index} FLATS"
}

@Composable
fun CircleOfFifthsScreen(
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0,
) {
    val colors = EarTheme.colors
    val index = selectedIndex.coerceIn(0, 11)
    val accent = wheelColors[index]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .testTag("circle_of_fifths_screen"),
    ) {
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "HARMONY MAP",
                style = EarTheme.typography.monoBadge.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.accentTeal,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.surface1)
                    .border(1.dp, colors.hairline, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "12 KEYS",
                    style = EarTheme.typography.monoBadge.copy(
                        fontSize = 8.sp,
                        letterSpacing = 0.8.sp,
                    ),
                    color = colors.textMuted,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Circle of Fifths",
            style = EarTheme.typography.displayLarge.copy(
                fontSize = 34.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.textPrimary,
        )
        Text(
            text = "Twelve keys. One orbit.",
            style = EarTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(12.dp))

        HarmonyWheel(
            selectedIndex = index,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            LegendDot(accent, "MAJOR", colors.textSecondary)
            LegendDot(accent.copy(alpha = 0.45f), "RELATIVE MINOR", colors.textMuted)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "NEIGHBOURS",
            style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp, letterSpacing = 0.8.sp),
            color = colors.textMuted,
        )
        Spacer(Modifier.height(8.dp))
        NeighbourStrip(index = index, accent = accent)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Each step adds one accidental.",
            style = EarTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = colors.textMuted,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            RuleCard(accent)
        }
        KeyCard(index = index, accent = accent)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun HarmonyWheel(
    selectedIndex: Int,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val selectedColor = wheelColors[selectedIndex]

    BoxWithConstraints(
        modifier = modifier.testTag("circle_of_fifths_wheel"),
    ) {
        val diameter = maxWidth
        val outerRadius = diameter * 0.415f
        val majorInner = diameter * 0.295f
        val minorOuter = diameter * 0.285f
        val minorInner = diameter * 0.195f
        val centerRadius = diameter * 0.17f
        val majorLabelRadius = diameter * 0.355f
        val minorLabelRadius = diameter * 0.240f
        val signatureRadius = diameter * 0.450f
        val small = diameter < 330.dp

        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerPx = outerRadius.toPx()
            val majorInnerPx = majorInner.toPx()
            val minorOuterPx = minorOuter.toPx()
            val minorInnerPx = minorInner.toPx()
            val centerPx = centerRadius.toPx()
            val gap = 1.6f
            val sweep = 30f - gap

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        selectedColor.copy(alpha = 0.18f),
                        colors.bgCanvas.copy(alpha = 0f),
                    ),
                    center = center,
                    radius = size.minDimension * 0.62f,
                ),
                radius = size.minDimension * 0.62f,
                center = center,
            )
            drawCircle(
                color = colors.hairline.copy(alpha = 0.45f),
                radius = size.minDimension * 0.475f,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // The selected fifth gets a soft halo before the wedges cover its core.
            val selectedStart = -105f + selectedIndex * 30f + gap / 2f
            drawArc(
                color = selectedColor.copy(alpha = 0.30f),
                startAngle = selectedStart - 2f,
                sweepAngle = sweep + 4f,
                useCenter = false,
                topLeft = Offset(center.x - outerPx, center.y - outerPx),
                size = Size(outerPx * 2f, outerPx * 2f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
            )

            for (i in 0..11) {
                val start = -105f + i * 30f + gap / 2f
                val color = wheelColors[i]
                drawRingSegment(
                    center = center,
                    innerRadius = majorInnerPx,
                    outerRadius = outerPx,
                    startAngle = start,
                    sweepAngle = sweep,
                    color = color.copy(alpha = 0.94f),
                )
                drawRingSegment(
                    center = center,
                    innerRadius = minorInnerPx,
                    outerRadius = minorOuterPx,
                    startAngle = start,
                    sweepAngle = sweep,
                    color = color.copy(alpha = 0.42f),
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.15f),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - outerPx, center.y - outerPx),
                    size = Size(outerPx * 2f, outerPx * 2f),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = selectedStart,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(
                    center.x - (outerPx - 1.dp.toPx()),
                    center.y - (outerPx - 1.dp.toPx()),
                ),
                size = Size(
                    (outerPx - 1.dp.toPx()) * 2f,
                    (outerPx - 1.dp.toPx()) * 2f,
                ),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )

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
                color = selectedColor.copy(alpha = 0.55f),
                radius = centerPx - 3.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )

            for (i in 0..11) {
                val angle = Math.toRadians(-90.0 + i * 30.0)
                val dot = Offset(
                    center.x + size.minDimension * 0.475f * cos(angle).toFloat(),
                    center.y + size.minDimension * 0.475f * sin(angle).toFloat(),
                )
                drawCircle(
                    color = if (i == selectedIndex) selectedColor else colors.textMuted.copy(alpha = 0.5f),
                    radius = if (i == selectedIndex) 2.5.dp.toPx() else 1.5.dp.toPx(),
                    center = dot,
                )
            }
        }

        majorKeys.forEachIndexed { i, label ->
            val angle = Math.toRadians(-90.0 + i * 30.0)
            val x = diameter / 2f + majorLabelRadius * cos(angle).toFloat() - 22.dp
            val y = diameter / 2f + majorLabelRadius * sin(angle).toFloat() - 12.dp
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .width(44.dp)
                    .height(24.dp)
                    .testTag("circle_key_$label"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = EarTheme.typography.monoBadge.copy(
                        fontSize = if (small) 9.sp else 10.sp,
                        fontWeight = if (i == selectedIndex) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (i == selectedIndex) colors.bgCanvas else colors.bgCanvas.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        minorKeys.forEachIndexed { i, label ->
            val angle = Math.toRadians(-90.0 + i * 30.0)
            val x = diameter / 2f + minorLabelRadius * cos(angle).toFloat() - 19.dp
            val y = diameter / 2f + minorLabelRadius * sin(angle).toFloat() - 9.dp
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .width(38.dp)
                    .height(18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = EarTheme.typography.monoBadge.copy(
                        fontSize = if (small) 7.5.sp else 8.sp,
                        fontWeight = if (i == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (i == selectedIndex) colors.textPrimary else colors.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        signatures.forEachIndexed { i, label ->
            val angle = Math.toRadians(-90.0 + i * 30.0)
            val x = diameter / 2f + signatureRadius * cos(angle).toFloat() - 15.dp
            val y = diameter / 2f + signatureRadius * sin(angle).toFloat() - 8.dp
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .width(30.dp)
                    .height(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = EarTheme.typography.monoBadge.copy(
                        fontSize = if (small) 7.sp else 7.5.sp,
                    ),
                    color = if (i == selectedIndex) selectedColor else colors.textMuted,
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
                text = majorKeys[selectedIndex],
                style = EarTheme.typography.displayLarge.copy(
                    fontSize = if (small) 36.sp else 42.sp,
                    lineHeight = if (small) 38.sp else 44.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.textPrimary,
            )
            Text(
                text = "MAJOR",
                style = EarTheme.typography.monoBadge.copy(
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = selectedColor,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = signatureText(selectedIndex),
                style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp),
                color = colors.textMuted,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "RELATIVE ${minorKeys[selectedIndex]}",
                style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp),
                color = colors.textSecondary,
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

@Composable
private fun RuleCard(accent: Color) {
    val colors = EarTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface1.copy(alpha = 0.55f))
            .border(1.dp, colors.hairline, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp),
    ) {
        Text(
            text = "THE RULE",
            style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp, letterSpacing = 0.8.sp),
            color = colors.textMuted,
        )
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RuleStat("SHARPS", "1# → 6#", accent, Modifier.weight(1f))
            RuleDivider()
            RuleStat("FLATS", "1b → 5b", colors.textSecondary, Modifier.weight(1f))
            RuleDivider()
            RuleStat("MINOR", "down a 3rd", colors.textSecondary, Modifier.weight(1f))
        }
    }
}

@Composable
private fun RuleStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val colors = EarTheme.colors
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp, letterSpacing = 0.5.sp),
            color = colors.textMuted,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = EarTheme.typography.monoBadge.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
private fun RuleDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(EarTheme.colors.hairline),
    )
}

@Composable
private fun NeighbourStrip(index: Int, accent: Color) {
    val previous = (index + 11) % 12
    val next = (index + 1) % 12
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NeighbourChip("IV", majorKeys[previous], false, accent, Modifier.weight(1f))
        NeighbourChip("I", majorKeys[index], true, accent, Modifier.weight(1f))
        NeighbourChip("V", majorKeys[next], false, accent, Modifier.weight(1f))
    }
}

@Composable
private fun NeighbourChip(
    roman: String,
    key: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else colors.surface1.copy(alpha = 0.62f))
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.55f) else colors.hairline,
                shape = RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = roman,
            style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp),
            color = if (selected) accent else colors.textMuted,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = key,
            style = EarTheme.typography.titleMedium.copy(
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) colors.textPrimary else colors.textSecondary,
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String, textColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp, letterSpacing = 0.6.sp),
            color = textColor,
        )
    }
}

@Composable
private fun KeyCard(index: Int, accent: Color) {
    val colors = EarTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface1.copy(alpha = 0.88f))
            .border(1.dp, colors.hairline, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = majorKeys[index],
                style = EarTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.bgCanvas,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "${majorKeys[index]} MAJOR",
                style = EarTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = colors.textPrimary,
            )
            Text(
                text = "Relative minor · ${minorKeys[index]}",
                style = EarTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = colors.textSecondary,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "KEY SIGNATURE",
                style = EarTheme.typography.monoBadge.copy(fontSize = 7.sp, letterSpacing = 0.5.sp),
                color = colors.textMuted,
            )
            Text(
                text = signatureText(index).lowercase().replaceFirstChar { it.uppercase() },
                style = EarTheme.typography.monoBadge.copy(fontSize = 9.sp),
                color = accent,
            )
        }
    }
}
