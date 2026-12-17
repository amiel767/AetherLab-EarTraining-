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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.domain.GameProgress
import com.eartraining.ui.components.AetherMascot
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.MascotMood
import com.eartraining.ui.theme.EarTheme

/**
 * Redesigned ProfileScreen (v3):
 * Accepts optional state callbacks so Theme, Notation, Reduced Motion, and Haptics
 * can be persisted directly inside AppShell / ProgressStore.
 */
@Composable
fun ProfileScreen(
    progress: GameProgress,
    onDailyGoalChange: (Int) -> Unit,
    onReset: () -> Unit,
    onTestTone: () -> Unit,
    darkTheme: Boolean = EarTheme.colors.isDark,
    onDarkThemeChange: (Boolean) -> Unit = {},
    notation: String = "Letters",
    onNotationChange: (String) -> Unit = {},
    reducedMotion: Boolean = EarTheme.reducedMotion,
    onReducedMotionChange: (Boolean) -> Unit = {},
    hapticsEnabled: Boolean = true,
    onHapticsChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.md, vertical = spacing.xs)
            .testTag("profile_screen"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = spacing.md),
        ) {
            AetherMascot(
                mood = MascotMood.Proud,
                reducedMotion = reducedMotion,
                modifier = Modifier.size(68.dp),
            )
            Column {
                Text(
                    text = "Aether Player",
                    style = typography.titleLarge.copy(fontSize = 24.sp),
                    color = colors.textPrimary,
                )
                Text(
                    text = "Level ${progress.level} · ${progress.xp} XP",
                    style = typography.monoBadge,
                    color = colors.accentAmber,
                )
            }
        }

        // Daily goal
        ProfileTonalCard("DAILY GOAL") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_daily_goal"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(30, 50, 70, 100).forEach { goal ->
                    val selected = progress.dailyGoal == goal
                    val shape = RoundedCornerShape(12.dp)
                    Box(modifier = Modifier.weight(1f)) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(top = 3.dp)
                                    .clip(shape)
                                    .background(colors.accentAmberLip),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (selected) 3.dp else 0.dp)
                                .height(40.dp)
                                .clip(shape)
                                .background(if (selected) colors.accentAmber else colors.surface2)
                                .clickable { onDailyGoalChange(goal) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$goal",
                                style = typography.monoBadge,
                                color = if (selected) colors.onAccentAmber else colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Theme toggle
        ProfileTonalCard("THEME") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeOptionPill(
                    label = "Dark Studio",
                    selected = darkTheme,
                    onClick = { onDarkThemeChange(true) },
                    modifier = Modifier.weight(1f),
                )
                ThemeOptionPill(
                    label = "Paper Light",
                    selected = !darkTheme,
                    onClick = { onDarkThemeChange(false) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Preferences
        ProfileTonalCard("PREFERENCES") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Notation", style = typography.titleMedium.copy(fontSize = 14.sp), color = colors.textPrimary)
                    Text(notation, style = typography.bodyMedium.copy(fontSize = 11.sp), color = colors.textMuted)
                }
                ChunkyButton(
                    label = "Switch",
                    onClick = { onNotationChange(if (notation == "Letters") "Solfège" else "Letters") },
                    containerColor = colors.surface3,
                    contentColor = colors.textPrimary,
                    lipColor = colors.hairline,
                    height = 48.dp,
                    modifier = Modifier.width(104.dp),
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colors.hairline,
            )
            ToggleRow("Reduced motion", reducedMotion, colors.accentSage, onReducedMotionChange)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colors.hairline,
            )
            ToggleRow("Haptics", hapticsEnabled, colors.accentBlue, onHapticsChange)
        }

        Spacer(Modifier.height(12.dp))

        // Audio & Data actions
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ChunkyButton(
                label = "Test tone",
                onClick = onTestTone,
                containerColor = colors.surface2,
                contentColor = colors.textPrimary,
                lipColor = colors.hairline,
                height = 48.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_test_tone"),
            )
            ChunkyButton(
                label = "Reset",
                onClick = { confirmReset = true },
                containerColor = colors.surface2,
                contentColor = colors.accentDanger,
                lipColor = colors.hairline,
                height = 48.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_reset"),
            )
        }
        Spacer(Modifier.height(112.dp))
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
private fun ProfileTonalCard(title: String, content: @Composable () -> Unit) {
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
            Text(
                text = title,
                style = EarTheme.typography.monoBadge.copy(fontSize = 10.sp),
                color = colors.textMuted,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ThemeOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.accentBlue else colors.surface2)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = EarTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = if (selected) colors.onAccentBlue else colors.textSecondary,
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    checkedTrackColor: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = EarTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = EarTheme.typography.titleMedium.copy(fontSize = 14.sp), color = colors.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFF4F7FC),
                checkedTrackColor = checkedTrackColor,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.surface3,
                uncheckedBorderColor = colors.hairline,
            ),
        )
    }
}
