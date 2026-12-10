package com.eartraining.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleOfFifths
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.GameHud
import com.eartraining.ui.components.LessonPath
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.circleKeyName
import com.eartraining.ui.components.circleRelativeMinor
import com.eartraining.ui.components.circleSignature
import com.eartraining.ui.theme.EarTheme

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
    val pianoRoot = 60
    val pianoTarget = 67

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("home_screen")
    ) {
        GameHud(progress = progress)

        Spacer(Modifier.height(spacing.md))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(colors.surface2, colors.surface1),
                    )
                )
                .border(1.dp, colors.hairline, RoundedCornerShape(24.dp))
                .padding(spacing.md)
                .testTag("home_hero"),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AetherMascot(
                        mood = MascotMood.Happy,
                        modifier = Modifier.width(88.dp).height(88.dp),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Column(Modifier.weight(1f)) {
                        Text("SECTION 1 · UNIT 1", style = typography.monoBadge, color = colors.accentAmber)
                        Spacer(Modifier.height(2.dp))
                        Text("Interval World", style = typography.titleLarge, color = colors.textPrimary)
                        Text(
                            "Hear the distance.",
                            style = typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                    DailyGoalRing(progress)
                }
                Spacer(Modifier.height(spacing.sm))
                ChunkyButton(
                    label = "Continue  +10 XP",
                    onClick = onStartSession,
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

        Spacer(Modifier.height(spacing.lg))
        SectionHeader("YOUR PATH", "${progress.completedLessons} / ${progress.totalLessons} lessons")
        LessonPath(
            completedLessons = progress.completedLessons,
            onCurrent = onStartSession,
        )

        Spacer(Modifier.height(spacing.lg))
        SectionHeader("HARMONY MAP", "Tap a key")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surface1)
                .border(1.dp, colors.hairline, RoundedCornerShape(22.dp))
                .padding(12.dp)
                .testTag("home_tools"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(Modifier.height(4.dp))
                    Text("Relative", style = typography.monoBadge, color = colors.textMuted)
                    Text(circleRelativeMinor(selectedKey), style = typography.labelLarge, color = colors.accentSage)
                    Spacer(Modifier.height(10.dp))
                    ChunkyButton(
                        label = "Play",
                        onClick = { audioEngine.playNote(60 + selectedKey) },
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.lg))
        SectionHeader("KEYS", "Tap to hear")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surface1)
                .border(1.dp, colors.hairline, RoundedCornerShape(22.dp))
                .padding(10.dp)
                .testTag("home_piano"),
        ) {
            Column {
                PianoKeyboard(
                    startMidi = 60,
                    octaves = 2,
                    rootMidi = pianoRoot,
                    targetMidi = pianoTarget,
                    onKey = { audioEngine.playNote(it) },
                    height = 128.dp,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("C4 → G4", style = typography.monoBadge, color = colors.accentBlue)
                    Text("perfect fifth · 7 semitones", style = typography.monoBadge, color = colors.textMuted)
                }
            }
        }

        Spacer(Modifier.height(spacing.xl))
    }
}

@Composable
private fun SectionHeader(title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = EarTheme.typography.monoBadge, color = EarTheme.colors.textMuted)
        Text(detail, style = EarTheme.typography.monoBadge, color = EarTheme.colors.textMuted)
    }
}
