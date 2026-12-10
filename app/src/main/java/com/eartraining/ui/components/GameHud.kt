package com.eartraining.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eartraining.domain.GameProgress
import com.eartraining.ui.theme.EarTheme

@Composable
fun GameHud(
    progress: GameProgress,
    modifier: Modifier = Modifier,
    hearts: Int = progress.hearts,
    combo: Int = 0,
) {
    Row(
        modifier = modifier.fillMaxWidth().testTag("game_hud"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatChip("STREAK", "${progress.streak}", EarTheme.colors.accentAmber, Modifier.weight(1f))
        StatChip("XP", "${progress.xp}", EarTheme.colors.accentBlue, Modifier.weight(1f))
        StatChip("HEARTS", "${hearts.coerceAtLeast(0)}/5", EarTheme.colors.accentDanger, Modifier.weight(1f))
        if (combo >= 2) {
            StatChip("COMBO", "x$combo", EarTheme.colors.accentSage, Modifier.weight(1f))
        } else {
            StatChip("LEVEL", "${progress.level}", EarTheme.colors.accentSage, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(EarTheme.colors.surface1)
            .padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
        Text(label, style = EarTheme.typography.monoBadge, color = EarTheme.colors.textMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = EarTheme.typography.labelLarge, color = accent)
    }
}

@Composable
fun ProgressSegments(
    answered: Int,
    total: Int,
    modifier: Modifier = Modifier,
    current: Boolean = true,
    description: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .testTag("progress_segments")
            .semantics {
                contentDescription = description ?: if (answered >= total) {
                    "All $total questions answered"
                } else {
                    "Question ${answered + 1} of $total"
                }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = answered.toFloat(),
                    range = 0f..total.toFloat(),
                )
            },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(total) { index ->
            val filled = index < answered
            val active = current && index == answered
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        when {
                            filled -> EarTheme.colors.accentSage
                            active -> EarTheme.colors.accentBlue
                            else -> EarTheme.colors.surface3
                        }
                    )
            )
        }
    }
}

@Composable
fun DailyGoalRing(progress: GameProgress, modifier: Modifier = Modifier) {
    val colors = EarTheme.colors
    Box(
        modifier = modifier
            .size(64.dp)
            .semantics {
                contentDescription = "Daily goal ${progress.dailyXp} of ${progress.dailyGoal} XP"
            },
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(64.dp)) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = colors.surface3,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
            drawArc(
                color = colors.accentAmber,
                startAngle = -90f,
                sweepAngle = 360f * progress.dailyFraction,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val met = progress.dailyXp >= progress.dailyGoal
            Text(
                if (met) "✓" else "${progress.dailyXp}",
                style = EarTheme.typography.monoMetric,
                color = colors.textPrimary,
            )
            Text(
                if (met) "MET" else "/ ${progress.dailyGoal}",
                style = EarTheme.typography.monoBadge,
                color = colors.textMuted,
            )
        }
    }
}

@Composable
fun ComboBurst(combo: Int, modifier: Modifier = Modifier) {
    if (combo < 2) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(EarTheme.colors.accentAmber.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("PERFECT", style = EarTheme.typography.monoBadge, color = EarTheme.colors.accentAmber)
        Spacer(Modifier.width(6.dp))
        Text("x$combo", style = EarTheme.typography.labelLarge, color = EarTheme.colors.accentAmber)
    }
}
