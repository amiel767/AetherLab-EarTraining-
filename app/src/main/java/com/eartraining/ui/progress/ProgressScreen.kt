package com.eartraining.ui.progress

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eartraining.R
import com.eartraining.domain.GameProgress
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionRecord
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.AccuracyRing
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.components.EarRadar
import com.eartraining.ui.components.IntervalGlyph
import com.eartraining.ui.components.LevelOrb
import com.eartraining.ui.components.StatPill
import com.eartraining.ui.components.WorldGlyph
import com.eartraining.ui.components.cardSurface
import com.eartraining.ui.theme.EarTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ProgressSection(val label: String, val icon: Int) {
    Overview("Overview", R.drawable.ic_chart),
    Skills("Skills", R.drawable.ic_radar),
    History("History", R.drawable.ic_clock),
}

private data class IntervalMastery(
    val interval: Interval,
    val correct: Int,
    val total: Int,
) {
    val accuracy: Int get() = if (total == 0) 0 else (correct * 100) / total
}

@Composable
fun ProgressScreen(
    progress: GameProgress,
    history: List<SessionRecord>,
    onTrainFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var section by rememberSaveable { mutableStateOf(ProgressSection.Overview) }

    val answers = remember(history) { history.flatMap { it.answers } }
    val correct = answers.count { it.isCorrect }
    val accuracy = if (answers.isEmpty()) 0 else (correct * 100) / answers.size
    val mastery = remember(history) {
        Interval.entries.map { interval ->
            val scoped = answers.filter { it.correctInterval == interval }
            IntervalMastery(interval, scoped.count { it.isCorrect }, scoped.size)
        }
    }
    val weakest = mastery.filter { it.total > 0 }.minByOrNull { it.accuracy }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("progress_screen"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LevelOrb(level = progress.level, fraction = progress.levelFraction, size = 54.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("PROGRESS", style = typography.monoBadge, color = colors.accentTeal)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    StatPill(R.drawable.ic_flame, "${progress.streak}", colors.accentAmber, "Streak ${progress.streak} days")
                    StatPill(R.drawable.ic_gem, "${progress.xp}", colors.accentBlue, "${progress.xp} XP")
                    StatPill(R.drawable.ic_chart, "${history.size}", colors.accentSage, "${history.size} sessions")
                }
            }
            DailyGoalRing(progress)
        }

        Spacer(Modifier.height(spacing.md))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(colors.surface1)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ProgressSection.entries.forEach { item ->
                val selected = item == section
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.surface3 else colors.surface1)
                        .clickable { section = item }
                        .semantics { contentDescription = item.label }
                        .testTag("progress_tab_${item.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(item.icon),
                        contentDescription = null,
                        tint = if (selected) colors.accentAmber else colors.textSecondary,
                        modifier = Modifier.width(20.dp).height(20.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(spacing.md))
        when (section) {
            ProgressSection.Overview -> OverviewSection(
                history = history,
                accuracy = accuracy,
                weakest = weakest,
                mastery = mastery,
                onTrainFocus = onTrainFocus,
            )
            ProgressSection.Skills -> SkillsSection(mastery)
            ProgressSection.History -> HistorySection(history, onTrainFocus)
        }
        Spacer(Modifier.height(spacing.xl))
    }
}

@Composable
private fun MetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface1)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(label, style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = typography.titleLarge, color = accent)
    }
}

@Composable
private fun OverviewSection(
    history: List<SessionRecord>,
    accuracy: Int,
    weakest: IntervalMastery?,
    mastery: List<IntervalMastery>,
    onTrainFocus: () -> Unit,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(colors, RoundedCornerShape(24.dp))
            .padding(spacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EarRadar(
                values = mastery.map { if (it.total == 0) 0f else it.accuracy / 100f },
                labels = mastery.map { it.interval.shortName },
                modifier = Modifier.size(176.dp),
            )
            Spacer(Modifier.width(spacing.sm))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                AccuracyRing(percent = accuracy, size = 96.dp)
                Spacer(Modifier.height(6.dp))
                StatPill(
                    R.drawable.ic_check,
                    "${history.sumOf { it.correct }}/${history.sumOf { it.total }}",
                    colors.accentSage,
                    "Correct answers",
                )
            }
        }
        Spacer(Modifier.height(spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            if (history.isEmpty()) {
                repeat(7) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.surface3),
                    )
                }
            } else {
                history.takeLast(7).forEach { record ->
                    val barColor = when {
                        record.percent >= 80 -> colors.accentSage
                        record.percent >= 50 -> colors.accentAmber
                        else -> colors.accentDanger
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .height((10 + record.percent * 0.48f).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor),
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(spacing.sm))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(colors, RoundedCornerShape(24.dp))
            .padding(spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WorldGlyph(R.drawable.ic_target, colors.accentAmber)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("NEXT FOCUS", style = typography.monoBadge, color = colors.accentAmber)
                Text(
                    weakest?.let { "${it.interval.displayName} · ${it.accuracy}%" } ?: "—",
                    style = typography.titleLarge,
                    color = colors.textPrimary,
                )
            }
            if (weakest != null) {
                IntervalGlyph(
                    semitones = weakest.interval.semitones,
                    color = colors.accentAmber,
                    modifier = Modifier.width(64.dp).height(20.dp),
                )
            }
        }
        Spacer(Modifier.height(spacing.sm))
        ChunkyButton(
            label = if (weakest == null) "Practice" else "Train",
            onClick = onTrainFocus,
            containerColor = colors.accentTeal,
            contentColor = colors.onAccentTeal,
            modifier = Modifier.fillMaxWidth().testTag("progress_train_focus"),
        )
    }
}

@Composable
private fun SkillsSection(mastery: List<IntervalMastery>) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(colors, RoundedCornerShape(24.dp))
            .padding(spacing.md),
    ) {
        EarRadar(
            values = mastery.map { if (it.total == 0) 0f else it.accuracy / 100f },
            labels = mastery.map { it.interval.shortName },
            modifier = Modifier.fillMaxWidth().height(190.dp),
        )
        Spacer(Modifier.height(spacing.xs))
        mastery.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IntervalGlyph(
                    semitones = item.interval.semitones,
                    color = colors.accentBlue,
                    modifier = Modifier.width(44.dp).height(16.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.interval.displayName, style = typography.titleMedium, color = colors.textPrimary)
                    Spacer(Modifier.height(5.dp))
                    AccuracyBar(item.accuracy / 100f, colors.accentBlue)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (item.total == 0) "—" else "${item.accuracy}%",
                    style = typography.monoBadge,
                    color = if (item.total == 0) colors.textMuted else colors.textPrimary,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${item.correct}/${item.total}",
                    style = typography.monoBadge,
                    color = colors.textMuted,
                )
            }
        }
    }
}

@Composable
private fun HistorySection(history: List<SessionRecord>, onTrainFocus: () -> Unit) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    if (history.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .cardSurface(colors, RoundedCornerShape(24.dp))
                .padding(spacing.lg)
                .testTag("progress_empty"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WorldGlyph(R.drawable.ic_clock, colors.accentAmber)
            Spacer(Modifier.height(6.dp))
            Text("No runs", style = typography.titleLarge, color = colors.textPrimary)
            Spacer(Modifier.height(spacing.sm))
            ChunkyButton(
                label = "Start",
                onClick = onTrainFocus,
                containerColor = colors.accentAmber,
                contentColor = colors.onAccentAmber,
                modifier = Modifier.fillMaxWidth().testTag("progress_start"),
            )
        }
        return
    }

    val format = remember { SimpleDateFormat("MMM d · HH:mm", Locale.US) }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        history.asReversed().forEach { record ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .cardSurface(colors, RoundedCornerShape(18.dp))
                    .padding(horizontal = spacing.md, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painterResource(if (record.percent >= 80) R.drawable.ic_trophy else R.drawable.ic_chart),
                    contentDescription = null,
                    tint = if (record.percent >= 80) colors.accentSage else colors.accentAmber,
                    modifier = Modifier.width(18.dp).height(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(record.title, style = typography.titleMedium, color = colors.textPrimary)
                    Text(
                        format.format(Date(record.atMillis)),
                        style = typography.monoBadge,
                        color = colors.textMuted,
                    )
                }
                Text(
                    "${record.percent}%",
                    style = typography.titleMedium,
                    color = if (record.percent >= 80) colors.accentSage else colors.accentAmber,
                )
            }
        }
    }
}

@Composable
private fun AccuracyBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(EarTheme.colors.surface3),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}
