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
import com.eartraining.R
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.PracticeConfig
import com.eartraining.domain.Timbre
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.CircleNotation
import com.eartraining.ui.components.ExerciseCircle
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.components.PressTile
import com.eartraining.ui.components.StatPill
import com.eartraining.ui.components.WorldGlyph
import com.eartraining.ui.components.cardSurface
import com.eartraining.ui.components.circleKeyName
import com.eartraining.ui.components.circleSignature
import com.eartraining.ui.theme.EarTheme

private enum class PracticeTool { Harmony, Keys }

@Composable
fun PracticeScreen(
    audioEngine: AudioEngine,
    onStartSession: (PracticeConfig) -> Unit,
    onSheetVisibilityChange: (Boolean) -> Unit = {},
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
                .padding(horizontal = spacing.lg, vertical = spacing.sm)
                .testTag("practice_screen"),
        ) {
            Text("WORKOUT", style = typography.monoBadge, color = colors.accentTeal)
            Spacer(Modifier.height(2.dp))
            Text("Pick a run.", style = typography.displayLarge, color = colors.textPrimary)

            Spacer(Modifier.height(spacing.md))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .cardSurface(colors, RoundedCornerShape(24.dp))
                    .padding(spacing.md),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WorldGlyph(R.drawable.ic_bolt, colors.accentAmber)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("RECOMMENDED", style = typography.monoBadge, color = colors.accentAmber)
                        Text("Interval distance", style = typography.titleLarge, color = colors.textPrimary)
                    }
                }
                Spacer(Modifier.height(spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatPill(R.drawable.ic_target, "5", colors.accentTeal, "5 questions")
                    StatPill(R.drawable.ic_waves, "Mixed", colors.accentBlue, "Mixed direction")
                    StatPill(R.drawable.ic_flame, "Any", colors.accentAmber, "Any timbre")
                }
                Spacer(Modifier.height(spacing.sm))
                ChunkyButton(
                    label = "Start",
                    onClick = { target = PracticeConfig() },
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    modifier = Modifier.fillMaxWidth().testTag("practice_recommended"),
                    leading = "▶",
                )
            }

            Spacer(Modifier.height(spacing.md))
            SectionLabel("BUILD A SESSION")
            Spacer(Modifier.height(spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                PracticeCard(
                    title = "Sprint",
                    subtitle = "10 q",
                    icon = R.drawable.ic_bolt,
                    tag = "sprint",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Interval sprint", questionCount = 10) },
                )
                PracticeCard(
                    title = "Up only",
                    subtitle = "5 q",
                    icon = R.drawable.ic_arrow_up,
                    tag = "ascending",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        target = PracticeConfig(
                            title = "Ascending intervals",
                            direction = IntervalDirection.Ascending,
                        )
                    },
                )
            }
            Spacer(Modifier.height(spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                PracticeCard(
                    title = "Together",
                    subtitle = "5 q",
                    icon = R.drawable.ic_waves,
                    tag = "harmonic",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        target = PracticeConfig(
                            title = "Harmonic intervals",
                            direction = IntervalDirection.Harmonic,
                        )
                    },
                )
                PracticeCard(
                    title = "Warm",
                    subtitle = "5 q",
                    icon = R.drawable.ic_flame,
                    tag = "warm",
                    modifier = Modifier.weight(1f),
                    onClick = { target = PracticeConfig(title = "Warm intervals", timbre = Timbre.Warm) },
                )
            }

            Spacer(Modifier.height(spacing.md))
            SectionLabel("TRAIN BY SKILL")
            Spacer(Modifier.height(spacing.xs))
            SkillRow("Intervals", R.drawable.ic_waves, true) { target = PracticeConfig() }
            SkillRow("Chords", R.drawable.ic_chord, false) {}
            SkillRow("Harmony", R.drawable.ic_radar, false) {}
            SkillRow("Rhythm", R.drawable.ic_chart, false) {}
            SkillRow("Context", R.drawable.ic_note, false) {}

            Spacer(Modifier.height(spacing.md))
            SectionLabel("EXPLORE")
            Spacer(Modifier.height(spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                ExploreCard(
                    title = "Circle",
                    subtitle = "12 keys",
                    icon = R.drawable.ic_radar,
                    selected = activeTool == PracticeTool.Harmony,
                    tag = "harmony",
                    modifier = Modifier.weight(1f),
                ) { activeTool = if (activeTool == PracticeTool.Harmony) null else PracticeTool.Harmony }
                ExploreCard(
                    title = "Piano",
                    subtitle = "Free play",
                    icon = R.drawable.ic_piano,
                    selected = activeTool == PracticeTool.Keys,
                    tag = "keys",
                    modifier = Modifier.weight(1f),
                ) { activeTool = if (activeTool == PracticeTool.Keys) null else PracticeTool.Keys }
            }

            when (activeTool) {
                PracticeTool.Harmony -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.xs)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface1)
                        .padding(spacing.md)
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
                        modifier = Modifier.size(190.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${circleKeyName(selectedKey)} major",
                            style = typography.titleMedium,
                            color = colors.textPrimary,
                        )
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

                PracticeTool.Keys -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.xs)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface1)
                        .padding(spacing.md)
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

            Spacer(Modifier.height(spacing.xl))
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
private fun SectionLabel(text: String) {
    Text(text, style = EarTheme.typography.monoBadge, color = EarTheme.colors.textMuted)
}

@Composable
private fun PracticeCard(
    title: String,
    subtitle: String,
    icon: Int,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    PressTile(
        onClick = onClick,
        modifier = modifier.testTag("practice_card_$tag"),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(EarTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WorldGlyph(icon, colors.accentBlue)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = typography.titleMedium, color = colors.textPrimary)
                Text(subtitle, style = typography.monoBadge, color = colors.textMuted)
            }
        }
    }
}

@Composable
private fun SkillRow(
    title: String,
    icon: Int,
    ready: Boolean,
    onClick: () -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface1)
            .clickable(enabled = ready, onClick = onClick)
            .padding(horizontal = EarTheme.spacing.md, vertical = 12.dp)
            .testTag("practice_skill_${title.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = if (ready) colors.accentTeal else colors.textMuted,
            modifier = Modifier.width(18.dp).height(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            modifier = Modifier.weight(1f),
            style = typography.titleMedium,
            color = if (ready) colors.textPrimary else colors.textMuted,
        )
        Icon(
            painterResource(if (ready) R.drawable.ic_arrow_right else R.drawable.ic_lock),
            contentDescription = if (ready) "Ready" else "Locked",
            tint = if (ready) colors.accentAmber else colors.textMuted,
            modifier = Modifier.width(16.dp).height(16.dp),
        )
    }
}

@Composable
private fun ExploreCard(
    title: String,
    subtitle: String,
    icon: Int,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    PressTile(
        onClick = onClick,
        modifier = modifier.testTag("practice_explore_$tag"),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(EarTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WorldGlyph(icon, if (selected) colors.accentAmber else colors.accentTeal)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = typography.titleMedium, color = if (selected) colors.accentAmber else colors.textPrimary)
                Text(subtitle, style = typography.monoBadge, color = colors.textMuted)
            }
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
                .background(Color.Black.copy(alpha = 0.62f))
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
                .background(colors.surface2)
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
            Text("CONFIGURE SESSION", style = typography.monoBadge, color = colors.accentAmber)
            Spacer(Modifier.height(4.dp))
            Text(draft.title, style = typography.displayLarge, color = colors.textPrimary)

            Spacer(Modifier.height(spacing.sm))
            Text("Questions", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(
                options = listOf(5 to "5", 10 to "10"),
                selected = draft.questionCount,
            ) { draft = draft.copy(questionCount = it) }

            Spacer(Modifier.height(spacing.xs))
            Text("Direction", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(
                options = listOf(
                    null to "Mixed",
                    IntervalDirection.Ascending to "Up",
                    IntervalDirection.Descending to "Down",
                    IntervalDirection.Harmonic to "Harmonic",
                ),
                selected = draft.direction,
            ) { draft = draft.copy(direction = it) }

            Spacer(Modifier.height(spacing.xs))
            Text("Timbre", style = typography.monoBadge, color = colors.textMuted)
            ChoiceRow(
                options = listOf(null to "Any", Timbre.Warm to "Warm", Timbre.Pure to "Pure"),
                selected = draft.timbre,
            ) { draft = draft.copy(timbre = it) }

            Spacer(Modifier.height(spacing.md))
            ChunkyButton(
                label = "Start session",
                onClick = { onStart(draft) },
                containerColor = colors.accentAmber,
                contentColor = colors.onAccentAmber,
                modifier = Modifier.fillMaxWidth().testTag("practice_start"),
                leading = "▶",
            )
            Spacer(Modifier.height(spacing.xs))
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
    val typography = EarTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) colors.accentTeal else colors.surface1)
                    .clickable { onSelect(value) }
                    .testTag("practice_choice_$label"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = typography.labelSmall,
                    color = if (isSelected) colors.onAccentTeal else colors.textSecondary,
                )
            }
        }
    }
}
