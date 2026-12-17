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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.eartraining.ui.components.CircleDisplayMode
import com.eartraining.ui.components.CircleOfFifths
import com.eartraining.ui.components.CirclePalette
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
    var selected by remember(selectedIndex) { mutableIntStateOf(selectedIndex.coerceIn(0, 11)) }
    val index = selected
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

        CircleOfFifths(
            selectedKeyIndex = index,
            onKeySelected = { selected = it },
            modifier = Modifier.fillMaxWidth(),
            displayMode = CircleDisplayMode.LETTERS,
            palette = CirclePalette.FULL,
            backgroundColor = colors.bgCanvas,
            hubColor = colors.surface1,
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
