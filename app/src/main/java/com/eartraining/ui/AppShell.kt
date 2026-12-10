package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eartraining.audio.AndroidAudioEngine
import com.eartraining.audio.AudioEngine
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingState
import com.eartraining.ui.components.ChunkyButton
import com.eartraining.ui.components.ProgressSegments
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
            iconRes = tab.iconRes,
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
                    progress = progress,
                    onTrain = {
                        trainingState = TrainingState.new(System.nanoTime())
                        selectedTab = AppTab.Training
                    },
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
    progress: GameProgress,
    onTrain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val typography = EarTheme.typography
    val body = when (tab) {
        AppTab.Assessments -> "Checkpoints open after three lessons. Keep training to unlock your first run."
        AppTab.Library -> "Your interval references and sound packs will live here."
        AppTab.Profile -> "Your streak, XP and ear profile will live here. Every session feeds it."
        else -> "This space opens after the first interval sessions."
    }
    val cardTitle = when (tab) {
        AppTab.Assessments -> "Checkpoint run"
        AppTab.Library -> "Reference shelf"
        AppTab.Profile -> "Ear profile"
        else -> "New space"
    }
    val progressLabel = when (tab) {
        AppTab.Assessments -> "${progress.completedLessons.coerceAtMost(3)} / 3 lessons"
        AppTab.Profile -> "Level ${progress.level} · ${progress.xp} XP"
        else -> "Coming with the next content drop"
    }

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
            text = "A new space is taking shape.",
            style = typography.bodyMedium,
            color = colors.textSecondary,
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface1)
                    .padding(24.dp)
                    .testTag("placeholder_${tab.name}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(colors.surface3),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = null,
                        tint = colors.accentTeal,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("COMING SOON", style = typography.monoBadge, color = colors.accentAmber)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = cardTitle,
                    style = typography.titleLarge,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = body,
                    style = typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                if (tab == AppTab.Assessments) {
                    ProgressSegments(
                        answered = progress.completedLessons.coerceAtMost(3),
                        total = 3,
                        current = false,
                        description = "${progress.completedLessons.coerceAtMost(3)} of 3 lessons",
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = progressLabel,
                    style = typography.monoBadge,
                    color = colors.textMuted,
                )
                Spacer(Modifier.height(18.dp))
                ChunkyButton(
                    label = "Train a lesson",
                    onClick = onTrain,
                    containerColor = colors.accentAmber,
                    contentColor = colors.onAccentAmber,
                    leading = "▶",
                    modifier = Modifier.fillMaxWidth().testTag("placeholder_train"),
                )
            }
        }
    }
}
