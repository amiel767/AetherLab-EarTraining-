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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.R
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.JourneyChapterSection
import com.eartraining.ui.components.LevelOrb
import com.eartraining.ui.components.StatPill
import com.eartraining.ui.components.WorldGlyph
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
    val currentIndex = journeyLevels
        .firstOrNull { it.available && it.index >= completedCount }
        ?.index ?: -1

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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LevelOrb(level = progress.level, fraction = progress.levelFraction, size = 56.dp)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatPill(R.drawable.ic_flame, "${progress.streak}", colors.accentAmber, "Streak ${progress.streak} days")
                        StatPill(R.drawable.ic_gem, "${progress.xp}", colors.accentBlue, "${progress.xp} XP")
                        StatPill(
                            R.drawable.ic_target,
                            "${progress.completedLessons}/${progress.totalLessons}",
                            colors.accentSage,
                            "${progress.completedLessons} of ${progress.totalLessons} lessons",
                        )
                    }
                    DailyGoalRing(progress)
                }
            }

            if (lastSession != null) {
                item(key = "last_session") {
                    Row(
                        modifier = Modifier
                            .padding(top = spacing.sm)
                            .clip(RoundedCornerShape(50))
                            .background(colors.surface1.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("last_session"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_star),
                            contentDescription = "Last session",
                            tint = colors.accentSage,
                            modifier = Modifier.width(14.dp).height(14.dp),
                        )
                        Text(
                            "${lastSession.correct}/${lastSession.total}",
                            style = typography.labelSmall,
                            color = colors.textPrimary,
                        )
                    }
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
            val completed = level.available && level.index < completedCount
            val unlocked = level.available && (completed || level.index == currentIndex)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WorldGlyph(
                        icon = when (level.kind) {
                            JourneyLevelKind.Boss -> R.drawable.ic_trophy
                            JourneyLevelKind.Checkpoint -> R.drawable.ic_target
                            JourneyLevelKind.Lesson -> R.drawable.ic_waves
                        },
                        tint = colors.accentAmber,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("LEVEL ${level.index + 1}", style = typography.monoBadge, color = colors.accentAmber)
                        Text(level.title, style = typography.titleLarge, color = colors.textPrimary)
                    }
                }
                Spacer(Modifier.height(spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatPill(R.drawable.ic_target, "${level.exerciseCount}", colors.accentTeal, "${level.exerciseCount} exercises")
                    StatPill(
                        when {
                            !level.available -> R.drawable.ic_lock
                            completed -> R.drawable.ic_check
                            unlocked -> R.drawable.ic_bolt
                            else -> R.drawable.ic_lock
                        },
                        when {
                            !level.available -> "Soon"
                            completed -> "Done"
                            unlocked -> "Ready"
                            else -> "Locked"
                        },
                        when {
                            !level.available -> colors.textMuted
                            completed -> colors.accentSage
                            unlocked -> colors.accentAmber
                            else -> colors.textMuted
                        },
                        when {
                            !level.available -> "Coming soon"
                            completed -> "Completed"
                            unlocked -> "Ready"
                            else -> "Locked"
                        },
                    )
                }
                Spacer(Modifier.height(spacing.md))
                ChunkyButton(
                    label = when {
                        !level.available -> "Soon"
                        completed -> "Replay"
                        unlocked -> "Play"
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
