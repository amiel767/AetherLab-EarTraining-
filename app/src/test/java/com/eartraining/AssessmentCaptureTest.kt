package com.eartraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class AssessmentCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val audioEngine = TestAudioEngine()

    @Test
    fun checkpointShowsPerIntervalBreakdown() {
        val store = InMemoryProgressStore(demoSnapshot(completedLessons = 4))
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = store,
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("level_4").performClick()
        composeTestRule.onNodeWithTag("level_sheet_start").performClick()
        composeTestRule.waitForIdle()
        repeat(5) {
            val correct = audioEngine.played.last().interval
            composeTestRule.onNodeWithTag("answer_${correct.name}").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("next_question").performClick()
            composeTestRule.waitForIdle()
        }

        composeTestRule.onNodeWithText("UNIT CHECKPOINT").assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkpoint_breakdown").performScrollTo().assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_checkpoint.png")
    }
}
