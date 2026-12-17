package com.eartraining.ui.practice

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.R
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.PracticeConfig
import com.eartraining.domain.Timbre
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleNotation
import com.eartraining.ui.components.ExerciseCircle
import com.eartraining.ui.components.MascotBodyForm
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.circleKeyName
import com.eartraining.ui.components.circleSignature
import com.eartraining.ui.theme.EarTheme

private enum class PracticeTool { Harmony, Keys }

/**
 * Redesigned PracticeScreen (v3):
 * - Clean Free Practice / Pick a run header
 * - Focus area card with AetherMascot(Curious) + tactile amber CTA
 * - 2x2 quick modes with crisp monochrome vector icons
 * - Explore section hosting the untouched CircleOfFifths and PianoKeyboard
 */
@Composable
fun PracticeScreen(
    audioEngine: AudioEngine,
    onStartSession: (PracticeConfig) -> Unit,
    onSheetVisibilityChange: (Boolean) -> Unit = {},
    focusTitle: String = "Minor 3rd (m3)",
    focusDetail: String = "48% · Often mixed up with M3",
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var target by remember { mutableStateOf<PracticeConfig?>(null) }
    var activeTool by remember { mutableStateOf<PracticeTool?>(null) }
    var selectedKey by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(target) {
        onSheetVisibilityChange(target != null)
    }
    DisposableEffect(Unit) {
        onDispose { onSheetVisibilityChange(false) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.md, vertical = spacing.xs)
                .testTag("practice_screen"),
        ) {
            Text(
                text = "FREE PRACTICE",
                style = typography.monoBadge.copy(fontSize = 11.sp),
                color = colors.accentBlue,
            )
            Text(
                text = "Pick a run",
                style = typography.displayLarge,
                color = colors.textPrimary,
            )

            Spacer(Modifier.height(spacing.md))

            // Focus area card
            TonalCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AetherMascot(
                        mood = MascotMood.Curious,
                        bodyForm = MascotBodyForm.CatCurious,
                        reducedMotion = EarTheme.reducedMotion,
                        modifier = Modifier.size(64.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.accentDanger.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "FOCUS AREA",
                                style = typography.monoBadge.copy(fontSize = 9.sp),
                                color = colors.accentDanger,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(focusTitle, style = typography.titleLarge, color = colors.textPrimary)
                        Text(
                            text = focusDetail,
                            style = typography.bodyMedium.copy(fontSize = 12.sp),
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                ChunkyButton(
                    label = "Start focused run",
                    onClick = { target = PracticeConfig(title = "Focused run") },
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    lipColor = colors.accentAmberLip,
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_recommended"),
                    leadingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_play),
                            contentDescription = null,
                            tint = colors.onAccentAmber,
                            modifier = Modifier.size(14.dp),
                        )
                    },
                )
            }

            Spacer(Modifier.height(spacing.lg))
            Text(
                text = "QUICK MODES",
                style = typography.monoBadge.copy(fontSize = 10.sp),
                color = colors.textMuted,
            )
            Spacer(Modifier.height(spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickModeTile(
                    title = "Sprint",
                    subtitle = "10 questions",
                    iconRes = R.drawable.ic_bolt,
                    accent = colors.accentAmber,
                    tag = "sprint",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Interval sprint", questionCount = 10) },
                )
                QuickModeTile(
                    title = "Ascending",
                    subtitle = "5 questions",
                    iconRes = R.drawable.ic_arrow_up,
                    accent = colors.accentBlue,
                    tag = "ascending",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Ascending intervals", direction = IntervalDirection.Ascending) },
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickModeTile(
                    title = "Harmonic",
                    subtitle = "Notes together",
                    iconRes = R.drawable.ic_waves,
                    accent = colors.accentViolet,
                    tag = "harmonic",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Harmonic intervals", direction = IntervalDirection.Harmonic) },
                )
                QuickModeTile(
                    title = "Warm",
                    subtitle = "Rich overtones",
                    iconRes = R.drawable.ic_flame,
                    accent = colors.accentDanger,
                    tag = "warm",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Warm intervals", timbre = Timbre.Warm) },
                )
            }

            Spacer(Modifier.height(spacing.lg))
            Text(
                text = "EXPLORE",
                style = typography.monoBadge.copy(fontSize = 10.sp),
                color = colors.textMuted,
            )
            Spacer(Modifier.height(spacing.xs))
            ExploreRow(
                title = "Circle of Fifths",
                subtitle = "12 keys & relative minors",
                iconRes = R.drawable.ic_circle_fifths,
                accent = colors.accentBlue,
                selected = activeTool == PracticeTool.Harmony,
                tag = "harmony",
                onClick = {
                    activeTool = if (activeTool == PracticeTool.Harmony) null else PracticeTool.Harmony
                },
            )
            Spacer(Modifier.height(10.dp))
            ExploreRow(
                title = "Piano",
                subtitle = "Free play keyboard",
                iconRes = R.drawable.ic_piano,
                accent = colors.accentViolet,
                selected = activeTool == PracticeTool.Keys,
                tag = "keys",
                onClick = {
                    activeTool = if (activeTool == PracticeTool.Keys) null else PracticeTool.Keys
                },
            )

            when (activeTool) {
                PracticeTool.Harmony -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.sm)
                        .testTag("practice_harmony"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExerciseCircle(
                        rootMidi = 60 + selectedKey,
                        targetMidi = 60 + selectedKey,
                        notation = CircleNotation.Letters,
                        onPitchSelected = {
                            selectedKey = it
                            audioEngine.playNote(60 + it)
                        },
                        modifier = Modifier.size(188.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "${circleKeyName(selectedKey)} major",
                            style = typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = circleSignature(selectedKey),
                            style = typography.monoBadge,
                            color = colors.accentAmber,
                        )
                        Spacer(Modifier.height(10.dp))
                        ChunkyButton(
                            label = "Play",
                            onClick = { audioEngine.playNote(60 + selectedKey) },
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                PracticeTool.Keys -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.sm)
                        .testTag("practice_keys"),
                ) {
                    PianoKeyboard(
                        startMidi = 60,
                        octaves = 2,
                        rootMidi = 60,
                        targetMidi = 67,
                        onKey = { audioEngine.playNote(it) },
                        height = 148.dp,
                    )
                }

                null -> Unit
            }

            Spacer(Modifier.height(112.dp))
        }

        target?.let { config ->
            PracticeConfigSheet(
                initial = config,
                onDismiss = { target = null },
                onStart = {
                    target = null
                    onStartSession(it)
                },
            )
        }
    }
}

@Composable
private fun TonalCard(content: @Composable () -> Unit) {
    val colors = EarTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) Color(0xFF0A0E16) else Color(0xFFC4CFE0)),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) colors.surface1 else colors.surface2)
                .padding(16.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun QuickModeTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = EarTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("practice_card_$tag"),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) Color(0xFF0A0E16) else Color(0xFFC4CFE0)),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) colors.surface1 else colors.surface2)
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = EarTheme.typography.titleMedium, color = colors.textPrimary)
            Text(subtitle, style = EarTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = colors.textMuted)
        }
    }
}

@Composable
private fun ExploreRow(
    title: String,
    subtitle: String,
    iconRes: Int,
    accent: Color,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = EarTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("practice_explore_$tag"),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) Color(0xFF0A0E16) else Color(0xFFC4CFE0)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(if (colors.isDark) colors.surface1 else colors.surface2)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (selected) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = EarTheme.typography.titleMedium.copy(fontSize = 14.sp), color = colors.textPrimary)
                Text(subtitle, style = EarTheme.typography.bodyMedium.copy(fontSize = 11.sp), color = colors.textMuted)
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun PracticeConfigSheet(
    initial: PracticeConfig,
    onDismiss: () -> Unit,
    onStart: (PracticeConfig) -> Unit,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var draft by remember(initial) { mutableStateOf(initial) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B12).copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(colors.surface1)
                .padding(horizontal = spacing.lg, vertical = spacing.md)
                .testTag("practice_config"),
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
            Text(draft.title, style = typography.titleLarge, color = colors.textPrimary)
            Spacer(Modifier.height(spacing.sm))
            Text("QUESTIONS", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(listOf(5 to "5", 10 to "10"), draft.questionCount) { draft = draft.copy(questionCount = it) }
            Spacer(Modifier.height(spacing.xs))
            Text("DIRECTION", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(
                listOf(
                    null to "Mixed",
                    IntervalDirection.Ascending to "Up",
                    IntervalDirection.Descending to "Down",
                    IntervalDirection.Harmonic to "Harmonic",
                ),
                draft.direction,
            ) { draft = draft.copy(direction = it) }
            Spacer(Modifier.height(spacing.xs))
            Text("TIMBRE", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(listOf(null to "Any", Timbre.Warm to "Warm", Timbre.Pure to "Pure"), draft.timbre) {
                draft = draft.copy(timbre = it)
            }
            Spacer(Modifier.height(spacing.md))
            ChunkyButton(
                label = "Start session",
                onClick = { onStart(draft) },
                containerColor = colors.accentAmber,
                contentColor = colors.onAccentAmber,
                lipColor = colors.accentAmberLip,
                modifier = Modifier.fillMaxWidth().testTag("practice_start"),
            )
        }
    }
}

@Composable
private fun <T> ChoiceRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val colors = EarTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) colors.accentBlue else colors.surface2)
                    .clickable { onSelect(value) }
                    .testTag("practice_choice_$label"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = EarTheme.typography.labelSmall,
                    color = if (isSelected) colors.onAccentBlue else colors.textSecondary,
                )
            }
        }
    }
}
