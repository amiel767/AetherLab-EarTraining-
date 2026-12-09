package com.eartraining.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eartraining.audio.ToneSynth
import com.eartraining.domain.Interval
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.Timbre
import com.eartraining.ui.components.EarTactileButton
import com.eartraining.ui.components.WaveformStrip
import com.eartraining.ui.theme.EarTheme

@Composable
fun HomeScreen(
    lastSession: SessionSummary?,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    val preview = remember {
        ToneSynth.waveformPreview(
            IntervalExercise(
                rootMidi = 60,
                interval = Interval.MajorThird,
                direction = IntervalDirection.Ascending,
                timbre = Timbre.Warm,
            ),
            bars = 64,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.md)
            .testTag("home_screen")
    ) {
        Text("TODAY", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.xxs))
        Text(
            text = "Hear the distance.",
            style = typography.displayLarge,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.xs))
        Text(
            text = "A five-question interval session. Listen first, name second.",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(spacing.lg))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(EarTheme.shapes.containerLarge)
                .background(colors.surface1)
                .padding(spacing.md)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("RECOMMENDED", style = typography.labelSmall, color = colors.textMuted)
                    Spacer(Modifier.weight(1f))
                    Text("5 MIN", style = typography.monoBadge, color = colors.textMuted)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Interval recognition",
                    style = typography.titleLarge,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.xxs))
                Text(
                    text = "Major 3rd · Minor 3rd · Perfect 5th · Octave",
                    style = typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.md))
                WaveformStrip(
                    peaks = preview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    color = colors.accentBlue,
                )
                Spacer(Modifier.height(spacing.md))
                EarTactileButton(
                    label = "Start session",
                    onClick = onStartSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_session"),
                )
            }
        }

        Spacer(Modifier.height(spacing.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text("EAR PROFILE", style = typography.monoBadge, color = colors.textMuted)
                Spacer(Modifier.height(spacing.xxs))
                Text(
                    text = if (lastSession == null) {
                        "No session yet"
                    } else {
                        "Intervals  ${lastSession.correct}/${lastSession.total}"
                    },
                    style = typography.titleMedium,
                    color = colors.textPrimary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("LAST SCORE", style = typography.monoBadge, color = colors.textMuted)
                Spacer(Modifier.height(spacing.xxs))
                Text(
                    text = if (lastSession == null) "—" else "${lastSession.percent}%",
                    style = typography.monoMetric,
                    color = colors.accentBlue,
                )
            }
        }

        Spacer(Modifier.height(spacing.lg))

        Text("HOW IT WORKS", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.xs))
        StepRow("01", "Listen", "Two notes, one interval.")
        StepRow("02", "Choose", "Name what you hear.")
        StepRow("03", "Review", "See the distance in semitones.")
    }
}

@Composable
private fun StepRow(number: String, title: String, body: String) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = spacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = number,
                style = typography.monoBadge,
                color = colors.accentBlue,
                modifier = Modifier.width(32.dp),
            )
            Column {
                Text(title, style = typography.labelLarge, color = colors.textPrimary)
                Text(body, style = typography.bodyMedium, color = colors.textSecondary)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.hairline)
        )
    }
}
