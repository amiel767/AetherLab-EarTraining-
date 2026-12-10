package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eartraining.audio.AndroidAudioEngine
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingState
import com.eartraining.ui.home.HomeScreen
import com.eartraining.ui.navigation.LiquidBubbleBottomBar
import com.eartraining.ui.navigation.LiquidNavItem
import com.eartraining.ui.navigation.AppTab
import com.eartraining.ui.navigation.SettingsButton
import com.eartraining.ui.theme.EarTheme
import com.eartraining.ui.training.TrainingScreen

@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {},
    audioEngineFactory: () -> AudioEngine = { AndroidAudioEngine() },
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var trainingState by remember { mutableStateOf(TrainingState.new(7L)) }
    var lastCorrect by rememberSaveable { mutableStateOf(-1) }
    var lastTotal by rememberSaveable { mutableStateOf(0) }
    var progress by remember { mutableStateOf(GameProgress()) }
    val audioEngine = remember { audioEngineFactory() }
    val spacing = EarTheme.spacing
    val lastSession = if (lastCorrect >= 0) SessionSummary(lastCorrect, lastTotal) else null
    val navItems = AppTab.entries.map { tab ->
        LiquidNavItem(
            tab = tab,
            label = stringResource(tab.labelRes),
            glyph = when (tab) {
                AppTab.Home -> "⌂"
                AppTab.Training -> "♩"
                AppTab.Assessments -> "✓"
                AppTab.Library -> "▤"
                AppTab.Profile -> "◉"
            },
        )
    }

    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EarTheme.colors.bgCanvas)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.minTouchTarget)
                .padding(start = spacing.xxs),
            contentAlignment = Alignment.CenterStart,
        ) {
            SettingsButton(onClick = onSettingsClick)
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                AppTab.Home -> HomeScreen(
                    lastSession = lastSession,
                    progress = progress,
                    audioEngine = audioEngine,
                    onStartSession = {
                        trainingState = TrainingState.new(System.nanoTime())
                        selectedTab = AppTab.Training
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                AppTab.Training -> TrainingScreen(
                    state = trainingState,
                    audioEngine = audioEngine,
                    onStateChange = { trainingState = it },
                    onFinished = {
                        lastCorrect = it.correct
                        lastTotal = it.total
                        progress = progress.afterSession(it.correct, it.total)
                    },
                    onAgain = { trainingState = TrainingState.new(System.nanoTime()) },
                    onBackHome = { selectedTab = AppTab.Home },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> PlaceholderScreen(
                    tab = selectedTab,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        LiquidBubbleBottomBar(
            items = navItems,
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            reducedMotion = EarTheme.reducedMotion,
        )
    }
}

@Composable
private fun PlaceholderScreen(
    tab: AppTab,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    Column(
        modifier = modifier.padding(horizontal = spacing.lg, vertical = spacing.md)
    ) {
        Text("NEXT", style = typography.monoBadge, color = colors.textMuted)
        Spacer(Modifier.height(spacing.xs))
        Text(
            text = stringResource(tab.labelRes),
            style = typography.displayLarge,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.xs))
        Text(
            text = "This space opens after the first interval sessions.",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}
