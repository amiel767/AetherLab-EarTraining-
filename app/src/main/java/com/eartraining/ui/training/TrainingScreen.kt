package com.eartraining.ui.training

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eartraining.R
import com.eartraining.audio.AudioEngine
import com.eartraining.audio.ToneSynth
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingAnswer
import com.eartraining.domain.TrainingState
import com.eartraining.ui.components.EarButtonTone
import com.eartraining.ui.components.EarTactileButton
import com.eartraining.ui.components.WaveformStrip
import com.eartraining.ui.theme.EarTheme

@Composable
fun TrainingScreen(
    state: TrainingState,
    audioEngine: AudioEngine,
    onStateChange: (TrainingState) -> Unit,
    onFinished: (SessionSummary) -> Unit,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var isPlaying by remember { mutableStateOf(false) }
    val current = state.current

    val playCurrent: () -> Unit = {
        current?.let { question ->
            isPlaying = true
            audioEngine.play(question.exercise) { isPlaying = false }
        }
    }

    LaunchedEffect(state.index, state.questions) {
        if (!state.isFinished) playCurrent()
    }
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onFinished(SessionSummary(state.correct, state.total))
    }

    if (state.isFinished) {
        TrainingResult(
            state = state,
            onAgain = onAgain,
            onBackHome = onBackHome,
            modifier = modifier,
        )
        return
    }

    val question = current ?: return
    val exercise = question.exercise
    val peaks = remember(exercise) { ToneSynth.waveform(exercise, bars = 64) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.md)
            .testTag("training_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("TRAINING / INTERVAL", style = typography.monoBadge, color = colors.textMuted)
            Spacer(Modifier.weight(1f))
            Text(
                text = "${state.index + 1} / ${state.total}",
                style = typography.monoBadge,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.height(spacing.sm))
        Text("Which interval?", style = typography.displayLarge, color = colors.textPrimary)
        Spacer(Modifier.height(spacing.xxs))
        Text(
            text = "Listen to the two notes, then name the distance.",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.md))

        ListeningWell(
            peaks = peaks,
            isPlaying = isPlaying,
            onToggle = {
                if (isPlaying) {
                    audioEngine.stop()
                    isPlaying = false
                } else {
                    playCurrent()
                }
            },
        )

        Spacer(Modifier.height(spacing.md))

        Interval.entries.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { interval ->
                    AnswerChoice(
                        interval = interval,
                        answer = state.answer,
                        enabled = state.answer == null,
                        onClick = { onStateChange(state.select(interval)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        state.answer?.let { answer ->
            Spacer(Modifier.height(spacing.xs))
            Feedback(answer)
            Spacer(Modifier.height(spacing.sm))
            EarTactileButton(
                label = if (state.isLastQuestion) "See result" else "Next question",
                onClick = { onStateChange(state.next()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("next_question"),
            )
        }
    }
}

@Composable
private fun ListeningWell(
    peaks: FloatArray,
    isPlaying: Boolean,
    onToggle: () -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(EarTheme.shapes.containerLarge)
            .background(colors.well)
    ) {
        Text(
            text = if (isPlaying) "LISTENING" else "TAP TO REPLAY",
            style = typography.monoBadge,
            color = colors.textMuted,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        )
        WaveformStrip(
            peaks = peaks,
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp),
            color = if (isPlaying) colors.accentBlue else colors.textMuted,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.accentBlue)
                .clickable(role = Role.Button, onClick = onToggle)
                .testTag("play_button"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (isPlaying) R.drawable.ic_stop else R.drawable.ic_play),
                contentDescription = if (isPlaying) "Stop" else "Replay",
                tint = colors.onAccentBlue,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun AnswerChoice(
    interval: Interval,
    answer: TrainingAnswer?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val revealed = answer != null
    val isSelected = answer?.selected == interval
    val isCorrect = answer?.correctInterval == interval

    val background = when {
        revealed && isCorrect -> colors.accentSage
        revealed && isSelected -> colors.accentDanger
        else -> colors.surface1
    }
    val content = when {
        revealed && isCorrect -> colors.onAccentSage
        revealed && isSelected -> colors.onAccentDanger
        else -> colors.textPrimary
    }
    val border = when {
        revealed && isCorrect -> colors.accentSage
        revealed && isSelected -> colors.accentDanger
        else -> colors.hairline
    }

    Column(
        modifier = modifier
            .clip(EarTheme.shapes.cardMedium)
            .background(background)
            .border(1.dp, border, EarTheme.shapes.cardMedium)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("answer_${interval.name}")
    ) {
        Text(interval.displayName, style = typography.labelLarge, color = content)
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${interval.semitones} semitones",
            style = typography.monoBadge,
            color = content.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun Feedback(answer: TrainingAnswer) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    val accent = if (answer.isCorrect) colors.accentSage else colors.accentDanger
    val title = if (answer.isCorrect) "Correct" else "Not quite"
    val detail = if (answer.isCorrect) {
        "${answer.correctInterval.displayName} is ${answer.correctInterval.semitones} semitones."
    } else {
        "You heard ${answer.correctInterval.displayName}. " +
            "${answer.selected.displayName} is ${answer.selected.semitones} semitones."
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(EarTheme.shapes.cardMedium)
            .background(accent.copy(alpha = 0.14f))
            .padding(spacing.md)
    ) {
        Text(title, style = typography.titleMedium, color = accent)
        Spacer(Modifier.height(2.dp))
        Text(detail, style = typography.bodyMedium, color = colors.textSecondary)
    }
}

@Composable
private fun TrainingResult(
    state: TrainingState,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    val summary = SessionSummary(state.correct, state.total)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.xl)
            .testTag("training_result")
    ) {
        Text("SESSION COMPLETE", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.xs))
        Text("${summary.correct} / ${summary.total}", style = typography.displayLarge, color = colors.textPrimary)
        Spacer(Modifier.height(spacing.xxs))
        Text("${summary.percent}% correct", style = typography.bodyLarge, color = colors.textSecondary)
        Spacer(Modifier.height(spacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            state.answers.forEach { answer ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (answer.isCorrect) colors.accentSage else colors.accentDanger)
                )
            }
        }
        Spacer(Modifier.height(spacing.xl))
        EarTactileButton(
            label = "Train again",
            onClick = onAgain,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("train_again"),
        )
        Spacer(Modifier.height(spacing.xs))
        EarTactileButton(
            label = "Back to Home",
            onClick = onBackHome,
            tone = EarButtonTone.SubtleSurface,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("back_home"),
        )
    }
}
