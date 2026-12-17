package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eartraining.audio.AndroidAudioEngine
import com.eartraining.audio.AudioEngine
import com.eartraining.data.AndroidProgressStore
import com.eartraining.data.ProgressSnapshot
import com.eartraining.data.ProgressStore
import com.eartraining.domain.EarProfile
import com.eartraining.domain.EvidenceEvent
import com.eartraining.domain.GameProgress
import com.eartraining.domain.PracticeConfig
import com.eartraining.domain.SessionMode
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingState
import com.eartraining.ui.home.HomeScreen
import com.eartraining.ui.home.JourneyLevel
import com.eartraining.ui.home.JourneyLevelKind
import com.eartraining.ui.navigation.AppTab
import com.eartraining.ui.navigation.ToggleBottomBar
import com.eartraining.ui.navigation.ToggleTabItem
import com.eartraining.ui.navigation.SettingsButton
import com.eartraining.ui.practice.PracticeScreen
import com.eartraining.ui.profile.ProfileScreen
import com.eartraining.ui.progress.ProgressScreen
import com.eartraining.ui.theme.EarTheme
import com.eartraining.ui.theme.EarTrainingTheme
import com.eartraining.ui.training.TrainingScreen

@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    audioEngineFactory: () -> AudioEngine = { AndroidAudioEngine() },
    progressStore: ProgressStore? = null,
) {
    var darkTheme by rememberSaveable { mutableStateOf(true) }
    var reducedMotion by rememberSaveable { mutableStateOf(false) }
    var notation by rememberSaveable { mutableStateOf("Letters") }
    var hapticsEnabled by rememberSaveable { mutableStateOf(true) }

    EarTrainingTheme(darkTheme = darkTheme, reducedMotion = reducedMotion) {
        AppShellContent(
            modifier = modifier,
            audioEngineFactory = audioEngineFactory,
            progressStore = progressStore,
            darkTheme = darkTheme,
            onDarkThemeChange = { darkTheme = it },
            reducedMotion = reducedMotion,
            onReducedMotionChange = { reducedMotion = it },
            notation = notation,
            onNotationChange = { notation = it },
            hapticsEnabled = hapticsEnabled,
            onHapticsChange = { hapticsEnabled = it },
        )
    }
}

@Composable
private fun AppShellContent(
    modifier: Modifier = Modifier,
    audioEngineFactory: () -> AudioEngine = { AndroidAudioEngine() },
    progressStore: ProgressStore? = null,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    notation: String,
    onNotationChange: (String) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val store = progressStore ?: remember {
        AndroidProgressStore(context.applicationContext)
    }
    val initial = remember(store) { store.load() }
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Home) }
    var trainingOpen by remember { mutableStateOf(false) }
    var homeSheetOpen by remember { mutableStateOf(false) }
    var practiceSheetOpen by remember { mutableStateOf(false) }
    var trainingState by remember { mutableStateOf(TrainingState.new(7L)) }
    var sessionMode by remember { mutableStateOf(SessionMode.Lesson) }
    var sessionTitle by remember { mutableStateOf("Feel the distance.") }
    var practiceConfig by remember { mutableStateOf(PracticeConfig()) }
    var progress by remember { mutableStateOf(initial.progress) }
    var history by remember { mutableStateOf(initial.history) }
    var lastSession by remember { mutableStateOf(initial.lastSession) }
    var earProfile by remember { mutableStateOf(initial.earProfile) }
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

    fun persist() {
        store.save(
            ProgressSnapshot(
                progress = progress,
                history = history,
                lastSession = lastSession,
                earProfile = earProfile,
            )
        )
    }

    fun openLesson(level: JourneyLevel) {
        sessionMode = if (level.kind == JourneyLevelKind.Boss) {
            SessionMode.Assessment
        } else {
            SessionMode.Lesson
        }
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
            advanceLesson = sessionMode != SessionMode.Practice,
        )
        persist()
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
                    onStateChange = { next ->
                        val gainedAnswer = next.answers.size > trainingState.answers.size
                        trainingState = next
                        if (gainedAnswer) {
                            val answer = next.answers.last()
                            val question = next.questions[next.answers.lastIndex]
                            earProfile = earProfile.record(
                                EvidenceEvent(
                                    skill = question.exercise.interval.name,
                                    selected = answer.selected.name,
                                    correct = answer.isCorrect,
                                    direction = question.exercise.direction.name,
                                    timbre = question.exercise.timbre.name,
                                    latencyMs = answer.latencyMs,
                                )
                            )
                            persist()
                        }
                    },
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
                        selectedTab = if (sessionMode == SessionMode.Practice) AppTab.Practice else AppTab.Home
                    },
                    title = sessionTitle,
                    exitLabel = if (sessionMode == SessionMode.Practice) "Back to practice" else "Back to map",
                    eyebrow = when (sessionMode) {
                        SessionMode.Practice -> "PRACTICE COMPLETE"
                        SessionMode.Assessment -> "UNIT CHECKPOINT"
                        SessionMode.Lesson -> "LESSON COMPLETE"
                    },
                    isAssessment = sessionMode == SessionMode.Assessment,
                    hapticsEnabled = hapticsEnabled,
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
                        earProfile = earProfile,
                        onTrainFocus = { selectedTab = AppTab.Practice },
                        modifier = Modifier.fillMaxSize(),
                    )

                    AppTab.Profile -> ProfileScreen(
                        progress = progress,
                        onDailyGoalChange = {
                            progress = progress.copy(dailyGoal = it)
                            persist()
                        },
                        onReset = {
                            progress = GameProgress()
                            history = emptyList()
                            lastSession = null
                            earProfile = EarProfile()
                            trainingState = TrainingState.new(System.nanoTime())
                            store.clear()
                            selectedTab = AppTab.Home
                        },
                        onTestTone = { audioEngine.playNote(69) },
                        darkTheme = darkTheme,
                        onDarkThemeChange = onDarkThemeChange,
                        notation = notation,
                        onNotationChange = onNotationChange,
                        reducedMotion = reducedMotion,
                        onReducedMotionChange = onReducedMotionChange,
                        hapticsEnabled = hapticsEnabled,
                        onHapticsChange = onHapticsChange,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            if (!trainingOpen && !homeSheetOpen && !practiceSheetOpen) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    colors.bgCanvas,
                                ),
                            )
                        ),
                )
            }
        }

        if (!trainingOpen && !homeSheetOpen && !practiceSheetOpen) {
            ToggleBottomBar(
                items = navItems,
                selected = selectedTab,
                onSelected = { selectedTab = it },
                reducedMotion = reducedMotion,
            )
        }
    }
}
