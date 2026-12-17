package com.eartraining.ui.training

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.R
import com.eartraining.audio.AudioEngine
import com.eartraining.audio.ToneSynth
import com.eartraining.domain.Interval
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.Pitch
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingAnswer
import com.eartraining.domain.TrainingState
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.AnimatedFlameBadge
import com.eartraining.ui.components.AnimatedHeartBadge
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleNotation
import com.eartraining.ui.components.ExerciseCircle
import com.eartraining.ui.components.HudStatPill
import com.eartraining.ui.components.MascotBodyForm
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.WaveformStrip
import com.eartraining.ui.theme.EarTheme
import kotlinx.coroutines.delay

private enum class ExerciseVisual { Circle, Piano }

/**
 * Redesigned TrainingScreen (v3):
 * - Clean top HUD (Exit, mint gradient progress bar, animated heart pill)
 * - Direction chip + animated combo streak badge
 * - Reactive AetherMascot with crisp tonal speech bubble
 * - Recessed listening stage with waveform + tactile 3D Play/Stop button
 * - 2x2 tactile 3D answer tiles (m3/M3/P5/P8)
 * - Duolingo-style anchored bottom feedback tray + optional post-answer Circle/Piano reveal
 *
 * Keeps ExerciseCircle and PianoKeyboard untouched.
 */
@Composable
fun TrainingScreen(
    state: TrainingState,
    audioEngine: AudioEngine,
    onStateChange: (TrainingState) -> Unit,
    onFinished: (SessionSummary) -> Unit,
    onAgain: () -> Unit,
    onBackHome: () -> Unit,
    title: String = "Interval World",
    exitLabel: String = "Back to map",
    eyebrow: String = "LESSON COMPLETE",
    isAssessment: Boolean = false,
    hapticsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography

    var isPlaying by remember { mutableStateOf(false) }
    var exerciseVisual by remember { mutableStateOf(ExerciseVisual.Circle) }
    var showVisualHint by remember(state.index) { mutableStateOf(false) }
    var heartLostShake by remember { mutableStateOf(false) }
    var questionStartedAt by remember(state.index, state.questions) {
        mutableStateOf(System.currentTimeMillis())
    }
    var finishedReported by remember(state.questions) { mutableStateOf(false) }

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
    LaunchedEffect(heartLostShake) {
        if (heartLostShake) {
            delay(460)
            heartLostShake = false
        }
    }
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }
    LaunchedEffect(state.isFinished, state.questions) {
        if (state.isFinished && !finishedReported) {
            finishedReported = true
            onFinished(SessionSummary(state.correct, state.total))
        }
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
    val peaks = remember(exercise) { ToneSynth.waveform(exercise, bars = 48) }
    val pianoStart = exercise.rootMidi - (exercise.rootMidi % 12)
    val targetMidi = exercise.rootMidi + exercise.interval.semitones
    val answered = state.answer != null
    val progressFraction = if (state.total == 0) 0f else (state.index + if (answered) 1 else 0).toFloat() / state.total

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
    val bubbleText = when {
        state.answer?.isCorrect == true -> "Great ear."
        state.answer?.isCorrect == false -> "That was a ${exercise.interval.displayName}."
        isPlaying -> "Listening..."
        else -> "Which interval do you hear?"
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().testTag("training_screen")) {
        val viewportHeight = maxHeight
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = viewportHeight)
                .verticalScroll(scrollState)
                .padding(horizontal = spacing.md, vertical = spacing.xs),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.fillMaxWidth()) {
            // Top bar: Exit + Mint Gradient Progress + Animated Heart
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface1)
                        .clickable(onClick = onBackHome)
                        .testTag("training_exit"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = "Exit",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface3)
                        .padding(2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction.coerceIn(0.03f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(colors.accentSage, Color(0xFF8DF2CA))
                                )
                            ),
                    )
                }
                HudStatPill {
                    AnimatedHeartBadge(size = 17.dp, lostShake = heartLostShake)
                    Text(
                        text = "$hearts",
                        style = typography.monoBadge,
                        color = colors.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = typography.titleMedium.copy(fontSize = 15.sp),
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(12.dp))

            // Direction chip + Combo streak badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface2)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painter = painterResource(
                            when (exercise.direction) {
                                IntervalDirection.Ascending -> R.drawable.ic_arrow_up
                                IntervalDirection.Descending -> R.drawable.ic_arrow_down
                                IntervalDirection.Harmonic -> R.drawable.ic_waves
                            }
                        ),
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = exercise.direction.label,
                        style = typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }
                if (combo >= 2) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.accentAmber.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("combo_badge"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AnimatedFlameBadge(size = 15.dp)
                        Text(
                            text = "Streak x$combo",
                            style = typography.labelSmall,
                            color = colors.accentAmber,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Mascot + Speech Bubble
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AetherMascot(
                    mood = mascotMood,
                    bodyForm = mascotForm,
                    isAudioActive = isPlaying,
                    reducedMotion = EarTheme.reducedMotion,
                    modifier = Modifier.size(82.dp),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface1)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = bubbleText,
                        style = typography.titleMedium.copy(fontSize = 15.sp),
                        color = colors.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Recessed Listening Well
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.well)
                    .padding(14.dp)
                    .testTag("listening_well"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WaveformStrip(
                    peaks = peaks,
                    color = if (isPlaying) colors.accentBlue else colors.textMuted,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                )
                ChunkyButton(
                    label = "",
                    onClick = {
                        if (isPlaying) {
                            audioEngine.stop()
                            isPlaying = false
                        } else {
                            playCurrent()
                        }
                    },
                    containerColor = colors.accentBlue,
                    contentColor = colors.onAccentBlue,
                    lipColor = colors.accentBlueLip,
                    height = 56.dp,
                    modifier = Modifier
                        .width(60.dp)
                        .testTag("play_button"),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(if (isPlaying) R.drawable.ic_stop else R.drawable.ic_play),
                            contentDescription = if (isPlaying) "Stop" else "Play",
                            tint = colors.onAccentBlue,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                )
            }

            Spacer(Modifier.height(18.dp))
            }

            Column(Modifier.fillMaxWidth()) {
            // 2x2 Tactile 3D Answer Grid
            Interval.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { interval ->
                        AnswerTile3D(
                            interval = interval,
                            answer = state.answer,
                            enabled = !answered,
                            onClick = {
                                if (hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                val latency = (System.currentTimeMillis() - questionStartedAt).coerceAtLeast(0)
                                val next = state.select(interval, latency)
                                if (next.answer?.isCorrect == false) heartLostShake = true
                                onStateChange(next)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Optional post-answer Circle / Piano visual reveal
            if (answered) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${Pitch.name(exercise.rootMidi)} → ${Pitch.name(targetMidi)}",
                        style = typography.monoMetric,
                        color = colors.textSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surface2)
                                .clickable {
                                    showVisualHint = true
                                    exerciseVisual = ExerciseVisual.Circle
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_circle_fifths),
                                contentDescription = "Show circle of fifths",
                                tint = if (showVisualHint && exerciseVisual == ExerciseVisual.Circle) colors.accentBlue else colors.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surface2)
                                .clickable {
                                    showVisualHint = true
                                    exerciseVisual = ExerciseVisual.Piano
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_piano),
                                contentDescription = "Show piano",
                                tint = if (showVisualHint && exerciseVisual == ExerciseVisual.Piano) colors.accentBlue else colors.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                if (showVisualHint) {
                    Spacer(Modifier.height(10.dp))
                    Crossfade(targetState = exerciseVisual, label = "visualReveal") { visual ->
                        when (visual) {
                            ExerciseVisual.Circle -> Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(154.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ExerciseCircle(
                                    rootMidi = exercise.rootMidi,
                                    targetMidi = targetMidi,
                                    notation = CircleNotation.Nashville,
                                    onPitchSelected = { audioEngine.playNote(60 + it) },
                                    modifier = Modifier.size(150.dp),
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
                }
            }

            Spacer(Modifier.height(160.dp))
            }
        }

        // Anchored Duolingo-style Bottom Feedback Tray
        AnimatedVisibility(
            visible = answered,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            state.answer?.let { answer ->
                val ok = answer.isCorrect
                val accent = if (ok) colors.accentSage else colors.accentDanger
                val bg = if (ok) colors.feedbackSuccessBg else colors.feedbackErrorBg
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(bg)
                        .padding(horizontal = spacing.md, vertical = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painterResource(if (ok) R.drawable.ic_check else R.drawable.ic_close),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = if (ok) "Perfect!" else "Almost",
                                    style = typography.titleMedium,
                                    color = accent,
                                )
                                Text(
                                    text = "${answer.correctInterval.displayName} (${answer.correctInterval.shortName}) · +${if (ok) 10 else 0} XP",
                                    style = typography.monoBadge,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.textPrimary.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = exercise.direction.label,
                                style = typography.monoBadge.copy(fontSize = 10.sp),
                                color = colors.textSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ChunkyButton(
                        label = if (state.isLastQuestion) "See results" else "Continue",
                        onClick = { onStateChange(state.next()) },
                        containerColor = if (ok) colors.accentSage else colors.accentDanger,
                        contentColor = if (ok) colors.onAccentSage else colors.onAccentDanger,
                        lipColor = if (ok) colors.accentSageLip else colors.accentDangerLip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next_question"),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswerTile3D(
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

    val face = when {
        revealed && isCorrect -> colors.accentSage
        revealed && isSelected -> colors.accentDanger
        else -> colors.surface2
    }
    val lip = when {
        revealed && isCorrect -> colors.accentSageLip
        revealed && isSelected -> colors.accentDangerLip
        else -> colors.hairline
    }
    val fg = when {
        revealed && isCorrect -> colors.onAccentSage
        revealed && isSelected -> colors.onAccentDanger
        else -> colors.textPrimary
    }

    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(74.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag("answer_${interval.name}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(lip),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(face),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = interval.shortName,
                style = typography.monoBadge,
                color = fg.copy(alpha = 0.78f),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = interval.displayName,
                style = typography.labelLarge,
                color = fg,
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
    val stars = when {
        summary.percent == 100 -> 3
        summary.percent >= 50 -> 2
        else -> 1
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.xl)
            .testTag("training_result"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AetherMascot(
            mood = MascotMood.Proud,
            bodyForm = if (summary.percent == 100) MascotBodyForm.Rocker else MascotBodyForm.SoulFluid,
            reducedMotion = EarTheme.reducedMotion,
            modifier = Modifier.size(124.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { i ->
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = colors.accentAmber.copy(alpha = if (i < stars) 1f else 0.22f),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(eyebrow, style = typography.monoBadge, color = colors.textMuted)
        Text(
            text = if (summary.percent == 100) "Perfect" else "Nice work",
            style = typography.displayLarge,
            color = colors.accentAmber,
        )
        Text(
            text = "${summary.correct}/${summary.total} correct (${summary.percent}%)",
            style = typography.monoMetric,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ResultTile("+$earnedXp", "XP", colors.accentAmber, Modifier.weight(1f))
            ResultTile("${summary.percent}%", "Score", colors.accentSage, Modifier.weight(1f))
            ResultTile("$hearts/5", "Hearts", colors.accentDanger, Modifier.weight(1f))
        }
        if (isAssessment) {
            Spacer(Modifier.height(spacing.lg))
            AssessmentBreakdown(state.answers)
        }
        Spacer(Modifier.height(spacing.lg))
        ChunkyButton(
            label = exitLabel,
            onClick = onBackHome,
            containerColor = colors.accentAmber,
            contentColor = colors.onAccentAmber,
            lipColor = colors.accentAmberLip,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("back_home"),
        )
        Spacer(Modifier.height(10.dp))
        ChunkyButton(
            label = "Train again",
            onClick = onAgain,
            containerColor = colors.surface2,
            contentColor = colors.textPrimary,
            lipColor = colors.hairline,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("train_again"),
        )
    }
}

@Composable
private fun AssessmentBreakdown(answers: List<TrainingAnswer>) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface1)
            .padding(16.dp)
            .testTag("checkpoint_breakdown"),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("BY INTERVAL", style = typography.monoBadge, color = colors.accentAmber)
            Spacer(Modifier.weight(1f))
            Text(
                "${answers.count { it.isCorrect }}/${answers.size}",
                style = typography.monoBadge,
                color = colors.textMuted,
            )
        }
        Spacer(Modifier.height(8.dp))
        Interval.entries.forEach { interval ->
            val scoped = answers.filter { it.correctInterval == interval }
            if (scoped.isEmpty()) return@forEach
            val correct = scoped.count { it.isCorrect }
            val fraction = correct.toFloat() / scoped.size
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    interval.shortName,
                    style = typography.monoBadge,
                    color = colors.textSecondary,
                    modifier = Modifier.width(34.dp),
                )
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
private fun ResultTile(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    val colors = EarTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface1)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = EarTheme.typography.monoMetric.copy(fontSize = 18.sp), color = color)
        Text(label, style = EarTheme.typography.labelSmall, color = colors.textMuted)
    }
}
