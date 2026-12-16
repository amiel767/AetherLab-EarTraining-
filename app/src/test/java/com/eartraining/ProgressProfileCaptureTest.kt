package com.eartraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.eartraining.data.ProgressSnapshot
import com.eartraining.domain.SessionSummary
import com.eartraining.ui.AppShell
import com.eartraining.ui.theme.EarTrainingTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi", sdk = [36])
class ProgressProfileCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val audioEngine = TestAudioEngine()

    @Test
    fun progressSectionsAndFocusLink() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(
                        ProgressSnapshot(
                            progress = demoSnapshot().progress,
                            history = demoHistory(),
                            lastSession = SessionSummary(3, 5),
                            earProfile = demoEarProfile(),
                        )
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_v0.png")

        composeTestRule.onNodeWithTag("progress_tab_skills").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_skills.png")

        composeTestRule.onNodeWithTag("progress_tab_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Interval distance").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_history.png")
    }

    @Test
    fun emptyHistoryOffersStart() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_tab_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("progress_empty").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/progress_history_empty.png")

        composeTestRule.onNodeWithTag("progress_start").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_screen").assertIsDisplayed()
    }

    @Test
    fun profileSettingsAndReset() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Profile").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/profile_v0.png")

        composeTestRule.onNodeWithTag("profile_test_tone").performClick()
        assertTrue(audioEngine.notes.contains(69))

        composeTestRule.onNodeWithTag("profile_reset").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("profile_reset_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    }
}
