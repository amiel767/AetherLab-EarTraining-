package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.eartraining.domain.PracticeConfig
import com.eartraining.domain.SessionMode
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingState
import com.eartraining.ui.home.HomeScreen
import com.eartraining.ui.home.JourneyLevel
import com.eartraining.ui.navigation.AppTab
import com.eartraining.ui.navigation.ToggleBottomBar
import com.eartraining.ui.navigation.ToggleTabItem
import com.eartraining.ui.navigation.SettingsButton
import com.eartraining.ui.practice.PracticeScreen
import com.eartraining.ui.profile.ProfileScreen
import com.eartraining.ui.progress.ProgressScreen
import com.eartraining.ui.theme.EarTheme
import com.eartraining.ui.training.TrainingScreen

@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    audioEngineFactory: () -> AudioEngine = { AndroidAudioEngine() },
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var trainingOpen by remember { mutableStateOf(false) }
    var homeSheetOpen by remember { mutableStateOf(false) }
    var practiceSheetOpen by remember { mutableStateOf(false) }
    var trainingState by remember { mutableStateOf(TrainingState.new(7L)) }
    var sessionMode by remember { mutableStateOf(SessionMode.Lesson) }
    var sessionTitle by remember { mutableStateOf("Feel the distance.") }
    var practiceConfig by remember { mutableStateOf(PracticeConfig()) }
    var progress by remember { mutableStateOf(GameProgress()) }
    var history by remember { mutableStateOf(emptyList<SessionRecord>()) }
    var lastSession by remember { mutableStateOf<SessionSummary?>(null) }
    val audioEngine = remember { audioEngineFactory() }
    val spacing = EarTheme.spacing
    val colors = EarTheme.colors

    val navItems = AppTab.entries.map { tab ->
        ToggleTabItem(
            key = tab,
            label = stringResource(tab.labelRes),
            iconRes = tab.iconRes,
        )
    }

    fun openLesson(level: JourneyLevel) {
        sessionMode = SessionMode.Lesson
        sessionTitle = level.skill
        practiceConfig = PracticeConfig(title = level.skill)
        trainingState = TrainingState.new(
            seed = System.nanoTime(),
            count = level.exerciseCount,
        )
        trainingOpen = true
    }

    fun openPractice(config: PracticeConfig) {
        sessionMode = SessionMode.Practice
        sessionTitle = config.title
        practiceConfig = config
        trainingState = TrainingState.new(
            seed = System.nanoTime(),
            count = config.questionCount,
            direction = config.direction,
            timbre = config.timbre,
        )
        trainingOpen = true
    }

    fun finishSession(summary: SessionSummary) {
        history = history + SessionRecord(
            mode = sessionMode,
            title = sessionTitle,
            correct = summary.correct,
            total = summary.total,
            answers = trainingState.answers,
        )
        lastSession = summary
        progress = progress.afterSession(
            correct = summary.correct,
            total = summary.total,
            advanceLesson = sessionMode == SessionMode.Lesson,
        )
    }

    DisposableEffect(audioEngine) {
        onDispose { audioEngine.stop() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        listOf(colors.bgCanvas, colors.bgCanvasBottom),
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(colors.accentBlue.copy(alpha = 0.075f), androidx.compose.ui.graphics.Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.02f),
                        radius = size.height * 0.55f,
                    ),
                    radius = size.height * 0.55f,
                    center = Offset(size.width * 0.5f, size.height * 0.02f),
                )
            }
            .statusBarsPadding()
    ) {
        if (!trainingOpen && !homeSheetOpen && !practiceSheetOpen) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.minTouchTarget)
                    .padding(start = spacing.xxs),
                contentAlignment = Alignment.CenterStart,
            ) {
                SettingsButton(onClick = { selectedTab = AppTab.Profile })
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (trainingOpen) {
                TrainingScreen(
                    state = trainingState,
                    audioEngine = audioEngine,
                    onStateChange = { trainingState = it },
                    onFinished = ::finishSession,
                    onAgain = {
                        trainingState = TrainingState.new(
                            seed = System.nanoTime(),
                            count = if (sessionMode == SessionMode.Practice) practiceConfig.questionCount else trainingState.total,
                            direction = if (sessionMode == SessionMode.Practice) practiceConfig.direction else null,
                            timbre = if (sessionMode == SessionMode.Practice) practiceConfig.timbre else null,
                        )
                    },
                    onBackHome = {
                        trainingOpen = false
                        selectedTab = if (sessionMode == SessionMode.Lesson) AppTab.Home else AppTab.Practice
                    },
                    title = sessionTitle,
                    exitLabel = if (sessionMode == SessionMode.Lesson) "Back to map" else "Back to practice",
                    eyebrow = if (sessionMode == SessionMode.Lesson) "LESSON COMPLETE" else "PRACTICE COMPLETE",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                when (selectedTab) {
                    AppTab.Home -> HomeScreen(
                        lastSession = lastSession,
                        progress = progress,
                        onStartLevel = ::openLesson,
                        onSheetVisibilityChange = { homeSheetOpen = it },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppTab.Practice -> PracticeScreen(
                        audioEngine = audioEngine,
                        onStartSession = ::openPractice,
                        onSheetVisibilityChange = { practiceSheetOpen = it },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppTab.Progress -> ProgressScreen(
                        progress = progress,
                        history = history,
                        onTrainFocus = { selectedTab = AppTab.Practice },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppTab.Profile -> ProfileScreen(
                        progress = progress,
                        onDailyGoalChange = { progress = progress.copy(dailyGoal = it) },
                        onReset = {
                            progress = GameProgress()
                            history = emptyList()
                            lastSession = null
                            trainingState = TrainingState.new(System.nanoTime())
                            selectedTab = AppTab.Home
                        },
                        onTestTone = { audioEngine.playNote(69) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        if (!trainingOpen && !homeSheetOpen && !practiceSheetOpen) {
            ToggleBottomBar(
                items = navItems,
                selected = selectedTab,
                onSelected = { selectedTab = it },
                reducedMotion = EarTheme.reducedMotion,
            )
        }
    }
}
