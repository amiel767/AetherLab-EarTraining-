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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.eartraining.domain.GameProgress
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionRecord
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.DailyGoalRing
import com.eartraining.ui.theme.EarTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ProgressSection(val label: String) {
    Overview("Overview"),
    Skills("Skills"),
    History("History"),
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
        ) {
            Column(Modifier.weight(1f)) {
                Text("PROGRESS", style = typography.monoBadge, color = colors.accentTeal)
                Spacer(Modifier.height(2.dp))
                Text("Your ear, in numbers.", style = typography.displayLarge, color = colors.textPrimary)
                Text(
                    if (history.isEmpty()) "Start a session to open your Ear Profile."
                    else "$correct / ${answers.size} answers correct across ${history.size} sessions.",
                    style = typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            DailyGoalRing(progress)
        }

        Spacer(Modifier.height(spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            MetricCard("STREAK", "${progress.streak}d", colors.accentAmber, Modifier.weight(1f))
            MetricCard("TOTAL XP", "${progress.xp}", colors.accentBlue, Modifier.weight(1f))
            MetricCard("SESSIONS", "${history.size}", colors.accentSage, Modifier.weight(1f))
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
                        .testTag("progress_tab_${item.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        item.label,
                        style = typography.labelSmall,
                        color = if (selected) colors.accentAmber else colors.textSecondary,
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
    onTrainFocus: () -> Unit,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface1)
            .padding(spacing.md),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$accuracy%", style = typography.displayLarge, color = colors.accentSage)
            Spacer(Modifier.width(8.dp))
            Text("overall accuracy", style = typography.bodyMedium, color = colors.textSecondary)
        }
        Spacer(Modifier.height(8.dp))
        AccuracyBar(accuracy / 100f, colors.accentSage)
        Spacer(Modifier.height(spacing.md))
        Text("RECENT FORM", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Text(
                "No sessions yet. Your first result will appear here.",
                style = typography.bodyMedium,
                color = colors.textSecondary,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().height(76.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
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
                            .height((12 + record.percent * 0.56f).dp)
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
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface1)
            .padding(spacing.md),
    ) {
        Text("NEXT FOCUS", style = typography.monoBadge, color = colors.accentAmber)
        Spacer(Modifier.height(4.dp))
        Text(
            weakest?.let { "${it.interval.displayName} · ${it.accuracy}%" } ?: "No weak spot yet",
            style = typography.titleLarge,
            color = colors.textPrimary,
        )
        Text(
            weakest?.let { "You have ${it.total - it.correct} misses on this interval." }
                ?: "Complete a session to get a recommendation.",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.sm))
        ChunkyButton(
            label = if (weakest == null) "Open Practice" else "Train this weakness",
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
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface1)
            .padding(spacing.md),
    ) {
        Text("EAR PROFILE · INTERVALS", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.sm))
        mastery.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface1)
                .padding(spacing.lg)
                .testTag("progress_empty"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("No sessions yet", style = typography.titleLarge, color = colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                "Train a lesson or a free session to build your history.",
                style = typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.sm))
            ChunkyButton(
                label = "Start a session",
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
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface1)
                    .padding(horizontal = spacing.md, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(record.title, style = typography.titleMedium, color = colors.textPrimary)
                    Text(
                        "${record.mode.label} · ${format.format(Date(record.atMillis))}",
                        style = typography.monoBadge,
                        color = colors.textMuted,
                    )
                }
                Text(
                    "${record.correct}/${record.total}",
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
