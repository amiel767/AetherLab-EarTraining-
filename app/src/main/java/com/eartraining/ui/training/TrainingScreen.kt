package com.eartraining.ui.training

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.eartraining.ui.components.CircleNotation
import com.eartraining.ui.components.ExerciseCircle
import com.eartraining.ui.components.ComboBurst
import com.eartraining.ui.components.MascotBodyForm
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.ProgressSegments
import com.eartraining.ui.components.WaveformStrip
import com.eartraining.ui.components.nashvilleDegree
import com.eartraining.ui.theme.EarTheme

private enum class ExerciseVisual { Circle, Piano }

@Composable
fun TrainingScreen(
    state: TrainingState,
    audioEngine: AudioEngine,
    onStateChange: (TrainingState) -> Unit,
    onFinished: (SessionSummary) -> Unit,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    title: String = "Feel the distance.",
    exitLabel: String = "Back to Home",
    eyebrow: String = "LESSON COMPLETE",
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var isPlaying by remember { mutableStateOf(false) }
    var exerciseVisual by remember { mutableStateOf(ExerciseVisual.Circle) }
    var circleNotation by remember { mutableStateOf(CircleNotation.Nashville) }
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
            exitLabel = exitLabel,
            eyebrow = eyebrow,
            modifier = modifier,
        )
        return
    }

    val question = current ?: return
    val exercise = question.exercise
    val peaks = remember(exercise) { ToneSynth.waveform(exercise, bars = 64) }
    val pianoStart = exercise.rootMidi - (exercise.rootMidi % 12)
    val targetMidi = exercise.rootMidi + exercise.interval.semitones
    val answered = state.answer != null

    val mascotMood = when {
        state.answer?.isCorrect == true -> MascotMood.Proud
        state.answer?.isCorrect == false -> MascotMood.Curious
        isPlaying -> MascotMood.Listening
        else -> MascotMood.Happy
    }
    val mascotForm = when {
        combo >= 2 && state.answer?.isCorrect == true -> MascotBodyForm.Rocker
        isPlaying -> MascotBodyForm.SoulFluid
        state.answer?.isCorrect == false -> MascotBodyForm.CatCurious
        else -> MascotBodyForm.BlobAura
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("training_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Exit",
                modifier = Modifier
                    .clickable(onClick = onBackHome)
                    .padding(end = 12.dp)
                    .testTag("training_exit"),
                style = typography.monoBadge,
                color = colors.textMuted,
            )
            Text(
                "INTERVAL RUN  ${state.index + 1}/${state.total}",
                style = typography.monoBadge,
                color = colors.textMuted,
            )
            Spacer(Modifier.weight(1f))
            Text("♥ $hearts", style = typography.monoBadge, color = colors.accentDanger)
            Spacer(Modifier.width(12.dp))
            Text("+${state.correct * 10} XP", style = typography.monoBadge, color = colors.accentAmber)
        }
        Spacer(Modifier.height(8.dp))
        ProgressSegments(answered = state.answers.size, total = state.total)
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = typography.titleLarge, color = colors.textPrimary)
                Text(
                    "${exercise.direction.label} · ${exercise.timbre.label}",
                    style = typography.monoBadge,
                    color = colors.textSecondary,
                )
            }
            ComboBurst(combo)
        }

        Spacer(Modifier.height(14.dp))

        // Ear-First Listening Stage with live morphing mascot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.well)
                .padding(14.dp)
                .testTag("listening_well"),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AetherMascot(
                    mood = mascotMood,
                    bodyForm = mascotForm,
                    isAudioActive = isPlaying,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isPlaying) "LISTENING..." else "TAP TO REPLAY",
                        style = typography.monoBadge,
                        color = if (isPlaying) colors.accentTeal else colors.textMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    WaveformStrip(
                        peaks = peaks,
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        color = if (isPlaying) colors.accentTeal else colors.textMuted,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(colors.accentAmber)
                        .clickable(role = Role.Button) {
                            if (isPlaying) {
                                audioEngine.stop()
                                isPlaying = false
                            } else {
                                playCurrent()
                            }
                        }
                        .testTag("play_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (isPlaying) R.drawable.ic_stop else R.drawable.ic_play),
                        contentDescription = if (isPlaying) "Stop" else "Replay",
                        tint = colors.onAccentAmber,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Clean tactile interval choices (no QCM A/B/C/D letters)
        Interval.entries.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { interval ->
                    AcousticAnswerPill(
                        interval = interval,
                        answer = state.answer,
                        enabled = !answered,
                        onClick = { onStateChange(state.select(interval)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (!answered) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface1)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("training_hint"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.accentTeal)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Listen to the whole interval before naming it.",
                    style = typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }

        // Visual Reveal ONLY AFTER answering (ear-first pedagogy)
        AnimatedVisibility(
            visible = answered,
            enter = fadeIn() + expandVertically()
        ) {
            Column {
                state.answer?.let { answer ->
                    FeedbackBanner(answer)
                    Spacer(Modifier.height(10.dp))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface1)
                        .padding(10.dp)
                        .testTag("training_music_map"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "HARMONY VIEW",
                            style = typography.monoBadge.copy(fontSize = 7.sp),
                            color = colors.textMuted,
                        )
                        Spacer(Modifier.weight(1f))
                        if (exerciseVisual == ExerciseVisual.Circle) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.surface2)
                                    .clickable {
                                        circleNotation = if (circleNotation == CircleNotation.Nashville) {
                                            CircleNotation.Letters
                                        } else {
                                            CircleNotation.Nashville
                                        }
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .semantics {
                                        contentDescription = if (circleNotation == CircleNotation.Nashville) {
                                            "Show letter names"
                                        } else {
                                            "Show Nashville numbers"
                                        }
                                    }
                                    .testTag("circle_notation_toggle"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (circleNotation == CircleNotation.Nashville) "I" else "A",
                                    style = typography.monoBadge.copy(
                                        fontSize = 8.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    ),
                                    color = colors.accentTeal,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surface2)
                                .clickable {
                                    exerciseVisual = if (exerciseVisual == ExerciseVisual.Circle) {
                                        ExerciseVisual.Piano
                                    } else {
                                        ExerciseVisual.Circle
                                    }
                                }
                                .semantics {
                                    contentDescription = if (exerciseVisual == ExerciseVisual.Circle) {
                                        "Show piano"
                                    } else {
                                        "Show circle of fifths"
                                    }
                                }
                                .testTag("music_view_toggle"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (exerciseVisual == ExerciseVisual.Circle) {
                                        R.drawable.ic_piano
                                    } else {
                                        R.drawable.ic_circle_fifths
                                    }
                                ),
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Crossfade(
                        targetState = exerciseVisual,
                        label = "exerciseVisual",
                    ) { visual ->
                        when (visual) {
                            ExerciseVisual.Circle -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ExerciseCircle(
                                    rootMidi = exercise.rootMidi,
                                    targetMidi = targetMidi,
                                    notation = circleNotation,
                                    onPitchSelected = { audioEngine.playNote(60 + it) },
                                    modifier = Modifier.size(200.dp),
                                )
                            }
                            ExerciseVisual.Piano -> PianoKeyboard(
                                startMidi = pianoStart,
                                octaves = 2,
                                rootMidi = exercise.rootMidi,
                                targetMidi = targetMidi,
                                onKey = { audioEngine.playNote(it) },
                                height = 140.dp,
                                showLabels = true,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${Pitch.name(exercise.rootMidi)} → ${Pitch.name(targetMidi)}",
                            style = typography.labelLarge,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "I → ${nashvilleDegree(Pitch.pitchClass(targetMidi), Pitch.pitchClass(exercise.rootMidi))}",
                            style = typography.monoBadge.copy(fontSize = 9.sp),
                            color = colors.accentAmber,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                ChunkyButton(
                    label = if (state.isLastQuestion) "Finish lesson" else "Next",
                    onClick = { onStateChange(state.next()) },
                    containerColor = colors.accentTeal,
                    contentColor = colors.onAccentTeal,
                    modifier = Modifier.fillMaxWidth().testTag("next_question"),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun AcousticAnswerPill(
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

    val bg = when {
        revealed && isCorrect -> colors.accentSage
        revealed && isSelected -> colors.accentDanger
        else -> colors.surface2
    }
    val fg = when {
        revealed && isCorrect -> colors.onAccentSage
        revealed && isSelected -> colors.onAccentDanger
        else -> colors.textPrimary
    }

    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp)
            .testTag("answer_${interval.name}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(interval.displayName, style = typography.labelLarge, color = fg)
            Text(
                interval.shortName,
                style = typography.monoBadge,
                color = fg.copy(alpha = 0.72f),
            )
        }
        if (revealed && isCorrect) {
            Text("✓", style = typography.titleMedium, color = fg)
        }
    }
}

@Composable
private fun FeedbackBanner(answer: TrainingAnswer) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val accent = if (answer.isCorrect) colors.accentSage else colors.accentDanger
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(14.dp),
    ) {
        Text(
            if (answer.isCorrect) "Perfect!" else "Listen closer",
            style = typography.titleMedium,
            color = accent
        )
        Text(
            "${answer.correctInterval.displayName} (${answer.correctInterval.semitones} semitones)",
            style = typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun TrainingResult(
    state: TrainingState,
    hearts: Int,
    earnedXp: Int,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    exitLabel: String,
    eyebrow: String,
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
            bodyForm = if (perfect) MascotBodyForm.Rocker else MascotBodyForm.SoulFluid,
            modifier = Modifier.size(132.dp),
        )
        Text(
            if (perfect) "Perfect lesson!" else "Nice work!",
            style = typography.titleLarge,
            color = if (perfect) colors.accentAmber else colors.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text("${summary.correct} / ${summary.total}", style = typography.displayLarge, color = colors.textPrimary)
        Text("${summary.percent}% correct", style = typography.bodyMedium, color = colors.textSecondary)

        Spacer(Modifier.height(spacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResultStat("TOTAL XP", "+$earnedXp", colors.accentAmber, Modifier.weight(1f))
            ResultStat("ACCURACY", "${summary.percent}%", colors.accentSage, Modifier.weight(1f))
            ResultStat("HEARTS", "$hearts/5", colors.accentDanger, Modifier.weight(1f))
        }

        Spacer(Modifier.height(spacing.lg))
        ChunkyButton(
            label = "Train again",
            onClick = onAgain,
            containerColor = colors.accentAmber,
            contentColor = colors.onAccentAmber,
            modifier = Modifier.fillMaxWidth().testTag("train_again"),
            leading = "↻",
        )
        Spacer(Modifier.height(spacing.xs))
        ChunkyButton(
            label = exitLabel,
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth().testTag("back_home"),
            containerColor = colors.surface2,
            contentColor = colors.textPrimary,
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
