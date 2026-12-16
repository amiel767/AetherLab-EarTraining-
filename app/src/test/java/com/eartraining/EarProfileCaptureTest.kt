package com.eartraining

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.eartraining.data.ProgressSnapshot
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.AppShell
import com.eartraining.ui.theme.EarTrainingTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi", sdk = [36])
class EarProfileCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun skillsShowStableAndFragileStates() {
        val store = InMemoryProgressStore(
            ProgressSnapshot(
                progress = demoSnapshot().progress,
                history = demoHistory(),
                lastSession = SessionSummary(3, 5),
                earProfile = demoEarProfile(),
            )
        )
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { TestAudioEngine() },
                    progressStore = store,
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_tab_skills").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("STABLE").assertCountEquals(2)
        composeTestRule.onAllNodesWithText("FRAGILE").assertCountEquals(2)
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_skills_states.png")
    }

    @Test
    fun firstRunShowsZeroAndNoHistory() {
        val store = InMemoryProgressStore()
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { TestAudioEngine() },
                    progressStore = store,
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_first_run.png")

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_tab_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_empty").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_first_run.png")
    }
}
