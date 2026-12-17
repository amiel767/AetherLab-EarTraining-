package com.eartraining.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.domain.EarProfile
import com.eartraining.domain.GameProgress
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SkillState
import com.eartraining.ui.components.AnimatedFlameBadge
import com.eartraining.ui.components.AnimatedGemBadge
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.PrecisionProgressRing
import com.eartraining.ui.theme.EarTheme

/**
 * Redesigned ProgressScreen (v3):
 * - Clean Ear Profile / Level header
 * - Hero card with PrecisionProgressRing (accuracy %), animated Streak & XP tiles,
 *   and color-coded 7-session activity bar chart
 * - Mastery by interval card with thick rounded progress bars & common mix-ups
 */
@Composable
fun ProgressScreen(
    progress: GameProgress,
    history: List<SessionRecord>,
    earProfile: EarProfile,
    onTrainFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography

    val totalAttempts = remember(earProfile) { earProfile.attempts }
    val accuracy = remember(earProfile) {
        if (totalAttempts == 0) 0 else (earProfile.accuracy * 100).toInt()
    }
    val weakest = remember(earProfile) { earProfile.weakest() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.xs)
            .testTag("progress_screen"),
    ) {
        Text(
            text = "EAR PROFILE",
            style = typography.monoBadge.copy(fontSize = 11.sp),
            color = colors.accentSage,
        )
        Text(
            text = "Level ${progress.level}",
            style = typography.displayLarge,
            color = colors.textPrimary,
        )

        Spacer(Modifier.height(spacing.md))

        // Hero stats + 7-session chart
        ProgressTonalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PrecisionProgressRing(
                    progress = accuracy / 100f,
                    size = 86.dp,
                    strokeWidth = 7.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$accuracy%",
                            style = typography.monoMetric.copy(fontSize = 18.sp),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "ACC",
                            style = typography.monoBadge.copy(fontSize = 9.sp),
                            color = colors.textMuted,
                        )
                    }
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface2)
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AnimatedFlameBadge(size = 16.dp)
                            Text(
                                text = "${progress.streak}",
                                style = typography.monoMetric.copy(fontSize = 17.sp),
                                color = colors.accentAmber,
                            )
                        }
                        Text("Streak", style = typography.labelSmall, color = colors.textMuted)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface2)
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AnimatedGemBadge(size = 16.dp)
                            Text(
                                text = "${progress.xp}",
                                style = typography.monoMetric.copy(fontSize = 17.sp),
                                color = colors.accentBlue,
                            )
                        }
                        Text("Total XP", style = typography.labelSmall, color = colors.textMuted)
                    }
                }
            }

            Spacer(Modifier.height(spacing.md))
            Text(
                text = "LAST 7 SESSIONS",
                style = typography.monoBadge.copy(fontSize = 10.sp),
                color = colors.textMuted,
                modifier = Modifier.testTag("progress_history"),
            )
            Spacer(Modifier.height(8.dp))
            val recent = history.takeLast(7)
            val offset = 7 - recent.size
            val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(7) { idx ->
                    val record = recent.getOrNull(idx - offset)
                    val barFrac = (record?.percent?.coerceIn(8, 100) ?: 10) / 100f
                    val barColor = when {
                        record == null -> colors.surface3
                        record.percent >= 80 -> colors.accentSage
                        record.percent >= 60 -> colors.accentAmber
                        else -> colors.accentDanger
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barFrac)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(barColor),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dayLabels[idx],
                            style = typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(spacing.lg))
        Text(
            text = "MASTERY BY INTERVAL",
            style = typography.monoBadge.copy(fontSize = 10.sp),
            color = colors.textMuted,
            modifier = Modifier.testTag("progress_skills"),
        )
        Spacer(Modifier.height(spacing.xs))
        ProgressTonalCard {
            Interval.entries.forEachIndexed { i, interval ->
                val stat = earProfile.stat(interval)
                val pct = (stat.accuracy * 100).toInt()
                val barColor = when (stat.state) {
                    SkillState.Stable -> colors.accentSage
                    SkillState.Fragile -> colors.accentDanger
                    SkillState.Learning -> colors.accentAmber
                    SkillState.NotAssessed -> colors.surface3
                }
                if (i > 0) Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${interval.shortName} · ${interval.displayName}",
                            style = typography.labelLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = stat.state.name.uppercase(),
                            style = typography.monoBadge.copy(fontSize = 8.sp),
                            color = barColor,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "$pct%",
                            style = typography.monoBadge,
                            color = if (stat.attempts == 0) colors.textMuted else barColor,
                        )
                        Text(
                            text = "(${stat.correct}/${stat.attempts})",
                            style = typography.monoBadge,
                            color = colors.textMuted,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface3),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((stat.accuracy).coerceIn(0f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barColor),
                    )
                }
                confusionHint(stat.confusions)?.let { hint ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = hint,
                        style = typography.labelSmall.copy(fontSize = 10.sp),
                        color = colors.accentDanger,
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.md))
        ChunkyButton(
            label = if (weakest == null) "Start practicing" else "Train ${weakest.displayName}",
            onClick = onTrainFocus,
            containerColor = colors.accentBlue,
            contentColor = colors.onAccentBlue,
            lipColor = colors.accentBlueLip,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("progress_train_focus"),
        )
        Spacer(Modifier.height(112.dp))
    }
}

private fun confusionHint(confusions: Map<String, Int>): String? {
    val top = confusions.maxByOrNull { it.value } ?: return null
    val iv = runCatching { Interval.valueOf(top.key) }.getOrNull() ?: return null
    return "Common mix-up: ${iv.shortName} (×${top.value})"
}

@Composable
private fun ProgressTonalCard(content: @Composable () -> Unit) {
    val colors = EarTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) Color(0xFF0A0E16) else Color(0xFFC4CFE0)),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) colors.surface1 else colors.surface2)
                .padding(16.dp),
        ) {
            content()
        }
    }
}
