package com.eartraining.ui.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.eartraining.R
import com.eartraining.domain.GameProgress
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.LevelOrb
import com.eartraining.ui.components.StatPill
import com.eartraining.ui.components.cardSurface
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.theme.EarTheme
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    progress: GameProgress,
    onDailyGoalChange: (Int) -> Unit,
    onReset: () -> Unit,
    onTestTone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var notation by rememberSaveable { mutableStateOf("Letters") }
    var reducedMotion by rememberSaveable { mutableStateOf(false) }
    var haptics by rememberSaveable { mutableStateOf(true) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.sm)
            .testTag("profile_screen"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AetherMascot(mood = MascotMood.Proud, modifier = Modifier.size(64.dp))
            LevelOrb(level = progress.level, fraction = progress.levelFraction, size = 52.dp)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                StatPill(R.drawable.ic_flame, "${progress.streak}", colors.accentAmber, "Streak ${progress.streak} days")
                StatPill(R.drawable.ic_gem, "${progress.xp}", colors.accentBlue, "${progress.xp} XP")
                StatPill(R.drawable.ic_target, "${progress.dailyGoal}", colors.accentSage, "Daily goal ${progress.dailyGoal} XP")
            }
        }

        Spacer(Modifier.height(spacing.md))
        SettingsSection("GOALS") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_target),
                    contentDescription = null,
                    tint = colors.accentAmber,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Daily goal", style = typography.titleMedium, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text("${progress.dailyGoal} XP", style = typography.monoBadge, color = colors.accentAmber)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_daily_goal"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(30, 50, 70, 90, 110).forEach { goal ->
                    val selected = progress.dailyGoal == goal
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) colors.accentAmber else colors.surface2)
                            .clickable { onDailyGoalChange(goal) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$goal",
                            style = typography.monoBadge,
                            color = if (selected) colors.onAccentAmber else colors.textSecondary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(spacing.sm))
        SettingsSection("AUDIO") {
            ChunkyButton(
                label = "Test tone",
                onClick = onTestTone,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth().testTag("profile_test_tone"),
            )
        }

        Spacer(Modifier.height(spacing.sm))
        SettingsSection("NOTATION") {
            ChoicePills(
                options = listOf("Letters", "Solfège"),
                selected = notation,
                onSelect = { notation = it },
            )
        }

        Spacer(Modifier.height(spacing.sm))
        SettingsSection("ACCESSIBILITY") {
            SettingToggle(
                title = "Motion",
                subtitle = "",
                checked = reducedMotion,
                onCheckedChange = { reducedMotion = it },
            )
            SettingToggle(
                title = "Haptics",
                subtitle = "",
                checked = haptics,
                onCheckedChange = { haptics = it },
            )
        }

        Spacer(Modifier.height(spacing.sm))
        SettingsSection("DATA") {
            ChunkyButton(
                label = "Reset",
                onClick = { confirmReset = true },
                containerColor = colors.surface2,
                contentColor = colors.accentDanger,
                height = 48.dp,
                modifier = Modifier.fillMaxWidth().testTag("profile_reset"),
            )
        }

        Spacer(Modifier.height(spacing.xl))
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("Clear XP, streak and history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onReset()
                    },
                    modifier = Modifier.testTag("profile_reset_confirm"),
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProfileMetric(label: String, value: String, modifier: Modifier = Modifier) {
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
        Text(value, style = typography.titleMedium, color = colors.textPrimary)
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardSurface(colors, RoundedCornerShape(20.dp))
            .padding(spacing.md),
    ) {
        Text(title, style = EarTheme.typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = typography.titleMedium, color = colors.textPrimary)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = typography.bodyMedium, color = colors.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccentBlue,
                checkedTrackColor = colors.accentBlue,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.surface3,
                uncheckedBorderColor = colors.hairline,
            ),
        )
    }
}

@Composable
private fun ChoicePills(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) colors.accentTeal else colors.surface2)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option,
                    style = typography.labelSmall,
                    color = if (isSelected) colors.onAccentTeal else colors.textSecondary,
                )
            }
        }
    }
}
