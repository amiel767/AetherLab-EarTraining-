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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.R
import com.eartraining.audio.AudioEngine
import com.eartraining.audio.ToneSynth
import com.eartraining.domain.Interval
import com.eartraining.domain.Pitch
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingAnswer
import com.eartraining.domain.TrainingState
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleOfFifths
import com.eartraining.ui.components.ComboBurst
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.ProgressSegments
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
    val wrong = state.answers.count { !it.isCorrect }
    val hearts = (5 - wrong).coerceAtLeast(0)
    val combo = state.answers.reversed().takeWhile { it.isCorrect }.size
    val earnedXp = state.correct * 10 + if (state.total > 0 && state.correct == state.total) 15 else 0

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
            hearts = hearts,
            earnedXp = earnedXp,
            onAgain = onAgain,
            onBackHome = onBackHome,
            modifier = modifier,
        )
        return
    }

    val question = current ?: return
    val exercise = question.exercise
    val peaks = remember(exercise) { ToneSynth.waveform(exercise, bars = 64) }
    val pianoStart = exercise.rootMidi - (exercise.rootMidi % 12)
    val targetMidi = exercise.rootMidi + exercise.interval.semitones

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("training_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("INTERVAL RUN", style = typography.monoBadge, color = colors.textMuted)
            Spacer(Modifier.weight(1f))
            Hearts(hearts)
            Spacer(Modifier.width(8.dp))
            Text("+${state.correct * 10} XP", style = typography.monoBadge, color = colors.accentAmber)
        }
        Spacer(Modifier.height(8.dp))
        ProgressSegments(answered = state.answers.size, total = state.total)
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Which interval?", style = typography.displayLarge, color = colors.textPrimary)
                Text(
                    "Listen first. Name the distance.",
                    style = typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            ComboBurst(combo)
        }

        Spacer(Modifier.height(12.dp))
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

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface1)
                .border(1.dp, colors.hairline, RoundedCornerShape(20.dp))
                .padding(10.dp)
                .testTag("training_music_map"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleOfFifths(
                    selectedPitchClass = Pitch.pitchClass(exercise.rootMidi),
                    targetPitchClass = Pitch.pitchClass(targetMidi),
                    compact = true,
                    onKeySelected = { audioEngine.playNote(60 + it) },
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "${Pitch.name(exercise.rootMidi)} → ${Pitch.name(targetMidi)}",
                        style = typography.labelLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        "${exercise.direction.label} · ${exercise.timbre.label}",
                        style = typography.monoBadge,
                        color = colors.textMuted,
                    )
                    Spacer(Modifier.height(6.dp))
                    PianoKeyboard(
                        startMidi = pianoStart,
                        octaves = 2,
                        rootMidi = exercise.rootMidi,
                        targetMidi = targetMidi,
                        onKey = { audioEngine.playNote(it) },
                        height = 92.dp,
                        showLabels = false,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Interval.entries.chunked(2).forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEachIndexed { columnIndex, interval ->
                    AnswerChoice(
                        interval = interval,
                        letter = "ABCD"[rowIndex * 2 + columnIndex].toString(),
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
            Feedback(answer, earnedXp = 10)
            Spacer(Modifier.height(10.dp))
            ChunkyButton(
                label = if (state.isLastQuestion) "Finish lesson" else "Next question",
                onClick = { onStateChange(state.next()) },
                modifier = Modifier.fillMaxWidth().testTag("next_question"),
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Hearts(hearts: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Text(
                "♥",
                style = EarTheme.typography.labelLarge,
                color = if (index < hearts) EarTheme.colors.accentDanger else EarTheme.colors.surface3,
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
            .height(140.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.well)
            .testTag("listening_well"),
    ) {
        Text(
            text = if (isPlaying) "LISTENING" else "TAP TO REPLAY",
            style = typography.monoBadge,
            color = if (isPlaying) colors.accentBlue else colors.textMuted,
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
        )
        WaveformStrip(
            peaks = peaks,
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .align(Alignment.Center)
                .padding(horizontal = 14.dp),
            color = if (isPlaying) colors.accentBlue else colors.textMuted,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .size(58.dp)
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
    letter: String,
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
    val lip = when {
        revealed && isCorrect -> colors.accentSage.copy(alpha = 0.55f)
        revealed && isSelected -> colors.accentDanger.copy(alpha = 0.55f)
        else -> colors.well
    }

    Box(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(lip)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag("answer_${interval.name}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(background)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(content.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(letter, style = typography.monoBadge, color = content)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(interval.displayName, style = typography.labelLarge, color = content)
                Text(
                    "${interval.semitones} semitones",
                    style = typography.monoBadge.copy(fontSize = 9.sp),
                    color = content.copy(alpha = 0.72f),
                )
            }
            if (revealed && isCorrect) {
                Text("✓", style = typography.titleMedium, color = content)
            }
        }
    }
}

@Composable
private fun Feedback(answer: TrainingAnswer, earnedXp: Int) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val accent = if (answer.isCorrect) colors.accentSage else colors.accentDanger
    val title = if (answer.isCorrect) "Perfect!" else "Not quite"
    val detail = if (answer.isCorrect) {
        "${answer.correctInterval.displayName} is ${answer.correctInterval.semitones} semitones."
    } else {
        "You heard ${answer.correctInterval.displayName}. " +
            "${answer.selected.displayName} is ${answer.selected.semitones} semitones."
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherMascot(
            mood = if (answer.isCorrect) MascotMood.Proud else MascotMood.Curious,
            modifier = Modifier.size(52.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = typography.titleMedium, color = accent)
            Text(detail, style = typography.bodyMedium, color = colors.textSecondary)
        }
        if (answer.isCorrect) {
            Text("+$earnedXp XP", style = typography.monoBadge, color = colors.accentAmber)
        }
    }
}

@Composable
private fun TrainingResult(
    state: TrainingState,
    hearts: Int,
    earnedXp: Int,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    val summary = SessionSummary(state.correct, state.total)
    val perfect = summary.percent == 100

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.lg)
            .testTag("training_result"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("LESSON COMPLETE", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.xs))
        AetherMascot(
            mood = MascotMood.Proud,
            modifier = Modifier.size(124.dp),
        )
        Text(
            if (perfect) "Perfect lesson!" else "Nice work!",
            style = typography.titleLarge,
            color = if (perfect) colors.accentAmber else colors.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${summary.correct} / ${summary.total}",
            style = typography.displayLarge,
            color = colors.textPrimary,
        )
        Text(
            "${summary.percent}% correct",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(spacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResultStat("TOTAL XP", "+$earnedXp", colors.accentAmber, Modifier.weight(1f))
            ResultStat("ACCURACY", "${summary.percent}%", colors.accentSage, Modifier.weight(1f))
            ResultStat("HEARTS", "$hearts/5", colors.accentDanger, Modifier.weight(1f))
        }

        Spacer(Modifier.height(spacing.md))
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

        Spacer(Modifier.height(spacing.lg))
        ChunkyButton(
            label = "Train again",
            onClick = onAgain,
            modifier = Modifier.fillMaxWidth().testTag("train_again"),
            leading = "↻",
        )
        Spacer(Modifier.height(spacing.xs))
        ChunkyButton(
            label = "Back to Home",
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth().testTag("back_home"),
            containerColor = colors.surface2,
            contentColor = colors.textPrimary,
            lipColor = colors.well,
        )
    }
}

@Composable
private fun ResultStat(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(EarTheme.colors.surface1)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = EarTheme.typography.monoBadge, color = EarTheme.colors.textMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = EarTheme.typography.titleMedium, color = accent, textAlign = TextAlign.Center)
    }
}
