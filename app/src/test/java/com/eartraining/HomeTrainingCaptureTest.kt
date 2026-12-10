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
import org.junit.Assert.assertEquals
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
class HomeTrainingCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val audioEngine = TestAudioEngine()

    @Test
    fun homeStartsTrainingAndShowsFeedback() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(audioEngineFactory = { audioEngine })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hear the distance.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_session").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_v0.png")

        composeTestRule.onNodeWithTag("home_tab_HARMONY").performClick()
        composeTestRule.onNodeWithTag("home_tools").performScrollTo()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_tools.png")

        composeTestRule.onNodeWithTag("home_tab_KEYS").performClick()
        composeTestRule.onNodeWithTag("home_piano").performScrollTo()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_piano.png")

        composeTestRule.onNodeWithTag("home_tab_JOURNEY").performClick()
        composeTestRule.onNodeWithTag("start_session").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("training_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Feel the distance.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
        assertTrue(audioEngine.played.isNotEmpty())
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_question.png")

        val correct = audioEngine.played.last().interval
        composeTestRule.onNodeWithTag("answer_${correct.name}").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Perfect!").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_feedback.png")

        composeTestRule.onNodeWithTag("next_question").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Feel the distance.").assertIsDisplayed()
        assertEquals(2, audioEngine.played.size)
    }

    @Test
    fun fiveCorrectAnswersShowResultAndHomeSummary() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(audioEngineFactory = { audioEngine })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("start_session").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        repeat(5) {
            val correct = audioEngine.played.last().interval
            composeTestRule.onNodeWithTag("answer_${correct.name}").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Perfect!").assertIsDisplayed()
            composeTestRule.onNodeWithTag("next_question").performClick()
            composeTestRule.waitForIdle()
        }

        composeTestRule.onNodeWithTag("training_result").assertIsDisplayed()
        composeTestRule.onNodeWithText("5 / 5").assertIsDisplayed()
        composeTestRule.onNodeWithText("100% correct").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_result.png")

        composeTestRule.onNodeWithTag("back_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("last_session").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_after_session.png")
    }
}
