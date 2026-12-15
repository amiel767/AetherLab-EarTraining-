package com.eartraining.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.JourneyChapterSection
import com.eartraining.ui.theme.EarTheme

@Composable
fun HomeScreen(
    lastSession: SessionSummary?,
    progress: GameProgress,
    onStartLevel: (JourneyLevel) -> Unit,
    onSheetVisibilityChange: (Boolean) -> Unit,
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("journey_map"),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen"),
            contentPadding = PaddingValues(
                start = spacing.lg,
                end = spacing.lg,
                top = spacing.sm,
                bottom = 112.dp,
            ),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("PROGRESS", style = typography.monoBadge, color = colors.accentTeal)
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
            }

            if (lastSession != null) {
                item(key = "last_session") {
                    Text(
                        text = "LAST SESSION  ${lastSession.correct}/${lastSession.total}  ·  ${lastSession.percent}%",
                        style = typography.monoBadge,
                        color = colors.accentSage,
                        modifier = Modifier
                            .padding(top = spacing.sm)
                            .testTag("last_session"),
                    )
                }
            }

            journeyChapters.forEach { chapter ->
                item(key = "chapter_${chapter.index}") {
                    JourneyChapterSection(
                        chapter = chapter,
                        accent = when (chapter.index) {
                            0 -> colors.accentTeal
                            1 -> colors.accentBlue
                            else -> colors.accentAmber
                        },
                        completedCount = completedCount,
                        currentIndex = currentIndex,
                        onLevelClick = {
                            selectedLevel = it
                            onSheetVisibilityChange(true)
                        },
                        onStartLevel = onStartLevel,
                        modifier = Modifier.padding(top = if (chapter.index == 0) spacing.sm else 28.dp),
                    )
                }
            }

            item(key = "footer") {
                Spacer(Modifier.height(spacing.xl))
            }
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
                Spacer(Modifier.height(4.dp))
                Text(
                    "${level.exerciseCount} exercises",
                    style = typography.monoBadge,
                    color = colors.accentTeal,
                )
                Spacer(Modifier.height(6.dp))
                Text(level.detail, style = typography.bodyMedium, color = colors.textSecondary)
                Spacer(Modifier.height(spacing.sm))
                Text(
                    when {
                        completed -> "Completed · replay ${level.exerciseCount} exercises."
                        unlocked -> "Ready. ${level.exerciseCount} exercises, then the next level."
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
