package com.eartraining.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleOfFifths
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.LessonPath
import com.eartraining.ui.components.MascotBodyForm
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.circleKeyName
import com.eartraining.ui.components.circleSignature
import com.eartraining.ui.theme.EarTheme

private enum class HomeToolTab(val label: String) {
    JOURNEY("Journey"),
    HARMONY("Harmony Map"),
    KEYS("Keys"),
}

@Composable
fun HomeScreen(
    lastSession: SessionSummary?,
    progress: GameProgress,
    audioEngine: AudioEngine,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography

    var selectedKey by rememberSaveable { mutableIntStateOf(0) }
    var activeTool by rememberSaveable { mutableStateOf(HomeToolTab.JOURNEY) }
    var mascotFormIndex by remember { mutableIntStateOf(0) }
    val mascotForms = MascotBodyForm.entries

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("home_screen")
    ) {
        // Breathable studio header (replaces 4-chip dashboard clutter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("UNIT 1 · INTERVAL WORLD", style = typography.monoBadge, color = colors.accentAmber)
                Spacer(Modifier.height(2.dp))
                Text("Hear the distance.", style = typography.titleLarge, color = colors.textPrimary)
                Text(
                    "${progress.streak} day streak · ${progress.xp} XP",
                    style = typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            DailyGoalRing(progress)
        }

        Spacer(Modifier.height(spacing.md))

        // Interactive Morphing Mascot Stage (no heavy bordered card)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface1)
                .padding(spacing.md)
                .testTag("home_hero"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AetherMascot(
                mood = MascotMood.Happy,
                bodyForm = mascotForms[mascotFormIndex % mascotForms.size],
                modifier = Modifier
                    .size(96.dp)
                    .clickable {
                        mascotFormIndex = (mascotFormIndex + 1) % mascotForms.size
                        audioEngine.playNote(60 + (mascotFormIndex * 2))
                    }
            )
            Spacer(Modifier.width(spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    "Tap Aether",
                    style = typography.monoBadge,
                    color = colors.accentTeal
                )
                Spacer(Modifier.height(6.dp))
                ChunkyButton(
                    label = "Continue",
                    onClick = onStartSession,
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    modifier = Modifier.fillMaxWidth().testTag("start_session"),
                    leading = "▶",
                )
            }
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

        Spacer(Modifier.height(spacing.md))

        // Clean pill switcher instead of stacking 3 giant bordered boxes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(colors.surface1)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HomeToolTab.entries.forEach { tab ->
                val selected = tab == activeTool
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.surface3 else colors.surface1)
                        .clickable { activeTool = tab }
                        .testTag("home_tab_${tab.name}")
                        .heightIn(min = 48.dp)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = typography.labelSmall,
                        color = if (selected) colors.accentAmber else colors.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.md))

        AnimatedContent(targetState = activeTool, label = "homeToolSwitch") { tool ->
            when (tool) {
                HomeToolTab.JOURNEY -> LessonPath(
                    completedLessons = progress.completedLessons,
                    onCurrent = onStartSession,
                )

                HomeToolTab.HARMONY -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface1)
                        .padding(spacing.md)
                        .testTag("home_tools"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleOfFifths(
                        selectedPitchClass = selectedKey,
                        onKeySelected = {
                            selectedKey = it
                            audioEngine.playNote(60 + it)
                        },
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${circleKeyName(selectedKey)} major", style = typography.titleMedium, color = colors.textPrimary)
                        Text(circleSignature(selectedKey), style = typography.monoBadge, color = colors.accentAmber)
                        Spacer(Modifier.height(10.dp))
                        ChunkyButton(
                            label = "Play",
                            onClick = { audioEngine.playNote(60 + selectedKey) },
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                HomeToolTab.KEYS -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface1)
                        .padding(spacing.md)
                        .testTag("home_piano")
                ) {
                    PianoKeyboard(
                        startMidi = 60,
                        octaves = 2,
                        rootMidi = 60,
                        targetMidi = 67,
                        onKey = { audioEngine.playNote(it) },
                        height = 148.dp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Tap any key to explore intervals freely", style = typography.monoBadge, color = colors.textMuted)
                }
            }
        }

        Spacer(Modifier.height(spacing.xl))
    }
}
