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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.eartraining.ui.components.ComboRail
import com.eartraining.ui.components.MascotBodyForm
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.IconChip
import com.eartraining.ui.components.IntervalGlyph
import com.eartraining.ui.components.ProgressSegments
import com.eartraining.ui.components.StarBurst
import com.eartraining.ui.components.StarRow
import com.eartraining.ui.components.StatPill
import com.eartraining.ui.components.WaveformStrip
import com.eartraining.ui.components.cardSurface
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
    isAssessment: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var isPlaying by remember { mutableStateOf(false) }
    var exerciseVisual by remember { mutableStateOf(ExerciseVisual.Circle) }
    var circleNotation by remember { mutableStateOf(CircleNotation.Nashville) }
    var questionStartedAt by remember(state.index, state.questions) {
        mutableStateOf(System.currentTimeMillis())
    }
    val current = state.current
    val wrong = state.answers.count { !it.isCorrect }
    val hearts = (5 - wrong).coerceAtLeast(0)
    val combo = state.answers.reversed().takeWhile { it.isCorrect }.size
    val haptic = LocalHapticFeedback.current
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
            isAssessment = isAssessment,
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surface1)
                    .clickable(onClick = onBackHome)
                    .testTag("training_exit"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_close),
                    contentDescription = "Exit",
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            StatPill(
                R.drawable.ic_target,
                "${state.index + 1}/${state.total}",
                colors.accentBlue,
                "Question ${state.index + 1} of ${state.total}",
            )
            Spacer(Modifier.weight(1f))
            StatPill(R.drawable.ic_heart, "$hearts", colors.accentDanger, "$hearts hearts")
            StatPill(R.drawable.ic_bolt, "${state.correct * 10}", colors.accentAmber, "${state.correct * 10} XP")
        }
        Spacer(Modifier.height(8.dp))
        ProgressSegments(answered = state.answers.size, total = state.total)
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = typography.titleLarge, color = colors.textPrimary)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    IconChip(
                        icon = when (exercise.direction) {
                            com.eartraining.domain.IntervalDirection.Ascending -> R.drawable.ic_arrow_up
                            com.eartraining.domain.IntervalDirection.Descending -> R.drawable.ic_arrow_down
                            com.eartraining.domain.IntervalDirection.Harmonic -> R.drawable.ic_waves
                        },
                        tint = colors.accentTeal,
                        description = exercise.direction.label,
                    )
                    IconChip(
                        icon = if (exercise.timbre == com.eartraining.domain.Timbre.Warm) R.drawable.ic_flame else R.drawable.ic_waves,
                        tint = colors.accentAmber,
                        description = exercise.timbre.label,
                    )
                }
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
                    WaveformStrip(
                        peaks = peaks,
                        modifier = Modifier.fillMaxWidth().height(72.dp),
                        color = if (isPlaying) colors.accentTeal else colors.textMuted,
                    )
                }
                StarBurst(
                    trigger = state.answer?.isCorrect,
                    color = colors.accentSage,
                    modifier = Modifier.size(64.dp),
                )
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
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val latency = (System.currentTimeMillis() - questionStartedAt).coerceAtLeast(0)
                            onStateChange(state.select(interval, latency))
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (!answered) {
            Spacer(Modifier.height(2.dp))
        }

        ComboRail(combo = combo, modifier = Modifier.fillMaxWidth().testTag("combo_rail"))
        Spacer(Modifier.height(10.dp))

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
                        .testTag("training_music_map"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                                    .height(156.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ExerciseCircle(
                                    rootMidi = exercise.rootMidi,
                                    targetMidi = targetMidi,
                                    notation = circleNotation,
                                    onPitchSelected = { audioEngine.playNote(60 + it) },
                                    modifier = Modifier.size(152.dp),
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
                Spacer(Modifier.height(8.dp))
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

    val shape = RoundedCornerShape(16.dp)
    val lipColor = bg.copy(alpha = 0.62f)
    Box(
        modifier = modifier
            .height(60.dp)
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = colors.bgCanvasBottom,
                spotColor = colors.bgCanvasBottom,
            )
            .clip(shape)
            .background(lipColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 3.dp)
                .clip(shape)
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
        IntervalGlyph(
            semitones = interval.semitones,
            color = fg.copy(alpha = 0.85f),
            modifier = Modifier.width(40.dp).height(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            interval.displayName,
            modifier = Modifier.weight(1f),
            style = typography.labelLarge.copy(fontSize = 15.sp, lineHeight = 17.sp),
            color = fg,
            maxLines = 2,
        )
            if (revealed && isCorrect) {
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(answer: TrainingAnswer) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val accent = if (answer.isCorrect) colors.accentSage else colors.accentDanger
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(if (answer.isCorrect) R.drawable.ic_check else R.drawable.ic_close),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (answer.isCorrect) "Perfect!" else "Almost",
                style = typography.titleMedium,
                color = accent
            )
            Text(
                "${answer.correctInterval.displayName} · ${answer.correctInterval.semitones}",
                style = typography.monoBadge,
                color = colors.textSecondary
            )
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
    exitLabel: String,
    eyebrow: String,
    isAssessment: Boolean,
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
        AetherMascot(
            mood = MascotMood.Proud,
            bodyForm = if (perfect) MascotBodyForm.Rocker else MascotBodyForm.SoulFluid,
            modifier = Modifier.size(132.dp),
        )
        StarRow(
            stars = when {
                summary.percent == 100 -> 3
                summary.percent >= 60 -> 2
                else -> 1
            },
        )
        Spacer(Modifier.height(4.dp))
        Text(eyebrow, style = typography.monoBadge, color = colors.accentAmber)
        Text(
            when {
                isAssessment -> "Checkpoint"
                perfect -> "Perfect!"
                else -> "Nice!"
            },
            style = typography.titleLarge,
            color = if (perfect) colors.accentAmber else colors.textPrimary,
        )
        Text("${summary.correct} / ${summary.total}", style = typography.displayLarge, color = colors.textPrimary)
        Text("${summary.percent}% correct", style = typography.bodyMedium, color = colors.textSecondary)

        Spacer(Modifier.height(spacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResultStat(R.drawable.ic_bolt, "+$earnedXp", colors.accentAmber, Modifier.weight(1f))
            ResultStat(R.drawable.ic_target, "${summary.percent}%", colors.accentSage, Modifier.weight(1f))
            ResultStat(R.drawable.ic_heart, "$hearts/5", colors.accentDanger, Modifier.weight(1f))
        }

        if (isAssessment) {
            Spacer(Modifier.height(spacing.md))
            AssessmentBreakdown(state.answers)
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
private fun AssessmentBreakdown(answers: List<TrainingAnswer>) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(colors, RoundedCornerShape(20.dp))
            .padding(spacing.md)
            .testTag("checkpoint_breakdown"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("BY INTERVAL", style = typography.monoBadge, color = colors.accentAmber)
            Spacer(Modifier.weight(1f))
            Text("${answers.count { it.isCorrect }}/${answers.size}", style = typography.monoBadge, color = colors.textMuted)
        }
        Spacer(Modifier.height(spacing.xs))
        Interval.entries.forEach { interval ->
            val scoped = answers.filter { it.correctInterval == interval }
            if (scoped.isEmpty()) return@forEach
            val correct = scoped.count { it.isCorrect }
            val fraction = correct.toFloat() / scoped.size
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IntervalGlyph(
                    semitones = interval.semitones,
                    color = colors.accentBlue,
                    modifier = Modifier.width(36.dp).height(14.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(interval.shortName, style = typography.monoBadge, color = colors.textSecondary)
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface3),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (fraction >= 0.8f) colors.accentSage else colors.accentAmber),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("$correct/${scoped.size}", style = typography.monoBadge, color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun ResultStat(icon: Int, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Row(
        modifier = modifier
            .cardSurface(EarTheme.colors, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(value, style = EarTheme.typography.titleMedium, color = accent, textAlign = TextAlign.Center)
    }
}
