package com.eartraining.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.JourneyMap
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.theme.EarTheme

@Composable
fun HomeScreen(
    lastSession: SessionSummary?,
    progress: GameProgress,
    onStartLevel: (JourneyLevel) -> Unit,
    onSheetVisibilityChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var selectedLevel by remember { mutableStateOf<JourneyLevel?>(null) }

    DisposableEffect(Unit) {
        onDispose { onSheetVisibilityChange(false) }
    }

    val completedCount = progress.completedLessons.coerceIn(0, journeyLevels.size)
    val currentIndex = if (completedCount >= journeyLevels.size) -1 else completedCount
    val nextLevel = journeyLevels.getOrNull(currentIndex) ?: journeyLevels.last()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.lg, vertical = spacing.sm)
                .testTag("home_screen"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("UNIT 1 · INTERVAL WORLD", style = typography.monoBadge, color = colors.accentAmber)
                    Spacer(Modifier.height(2.dp))
                    Text("Hear the distance.", style = typography.titleLarge, color = colors.textPrimary)
                    Text(
                        "${progress.streak} day streak · ${progress.xp} XP",
                        style = typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                DailyGoalRing(progress)
            }

            Spacer(Modifier.height(spacing.sm))

            JourneyMap(
                levels = journeyLevels,
                completedCount = completedCount,
                currentIndex = currentIndex,
                onLevelClick = {
                    selectedLevel = it
                    onSheetVisibilityChange(true)
                },
            )

            Spacer(Modifier.height(spacing.sm))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surface1)
                    .padding(spacing.md),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AetherMascot(
                        mood = MascotMood.Happy,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (currentIndex < 0) "UNIT COMPLETE" else "NEXT · LEVEL ${nextLevel.index + 1}",
                            style = typography.monoBadge,
                            color = colors.accentTeal,
                        )
                        Text(nextLevel.skill, style = typography.titleMedium, color = colors.textPrimary)
                        Text(nextLevel.detail, style = typography.bodyMedium, color = colors.textSecondary)
                    }
                }
                Spacer(Modifier.height(spacing.sm))
                ChunkyButton(
                    label = if (currentIndex < 0) "Replay" else "Continue",
                    onClick = { onStartLevel(nextLevel) },
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    modifier = Modifier.fillMaxWidth().testTag("start_session"),
                    leading = "▶",
                )
            }

            if (lastSession != null) {
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = "LAST SESSION  ${lastSession.correct}/${lastSession.total}  ·  ${lastSession.percent}%",
                    style = typography.monoBadge,
                    color = colors.accentSage,
                    modifier = Modifier.testTag("last_session"),
                )
            }

            Spacer(Modifier.height(spacing.sm))
            Text(
                "Tap any level to inspect it.",
                style = typography.monoBadge,
                color = colors.textMuted,
            )
            Spacer(Modifier.height(spacing.xl))
        }

        selectedLevel?.let { level ->
            val completed = level.index < completedCount
            val unlocked = completed || level.index == currentIndex
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        selectedLevel = null
                        onSheetVisibilityChange(false)
                    },
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(colors.surface2)
                    .padding(horizontal = spacing.lg, vertical = spacing.md)
                    .testTag("level_sheet"),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.hairline),
                )
                Spacer(Modifier.height(spacing.md))
                Text(
                    "LEVEL ${level.index + 1} · ${level.kind.name.uppercase()}",
                    style = typography.monoBadge,
                    color = colors.accentAmber,
                )
                Spacer(Modifier.height(4.dp))
                Text(level.title, style = typography.displayLarge, color = colors.textPrimary)
                Text(level.skill, style = typography.titleMedium, color = colors.textSecondary)
                Spacer(Modifier.height(6.dp))
                Text(level.detail, style = typography.bodyMedium, color = colors.textSecondary)
                Spacer(Modifier.height(spacing.sm))
                Text(
                    when {
                        completed -> "Completed · replay to sharpen it."
                        unlocked -> "Ready. Five questions, then the next level."
                        else -> "Locked · finish ${journeyLevels.getOrNull(level.index - 1)?.title ?: "the previous level"} first."
                    },
                    style = typography.monoBadge,
                    color = when {
                        completed -> colors.accentSage
                        unlocked -> colors.accentTeal
                        else -> colors.textMuted
                    },
                )
                Spacer(Modifier.height(spacing.md))
                ChunkyButton(
                    label = when {
                        completed -> "Replay lesson"
                        unlocked -> "Start lesson"
                        else -> "Locked"
                    },
                    onClick = {
                        selectedLevel = null
                        onSheetVisibilityChange(false)
                        onStartLevel(level)
                    },
                    enabled = unlocked,
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    modifier = Modifier.fillMaxWidth().testTag("level_sheet_start"),
                    leading = if (unlocked) "▶" else null,
                )
                Spacer(Modifier.height(spacing.xs))
            }
        }
    }
}
