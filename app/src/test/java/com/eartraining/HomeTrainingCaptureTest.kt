package com.eartraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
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
    fun homeMapOpensLevelSheetAndTraining() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("journey_map").assertIsDisplayed()
        composeTestRule.onNodeWithTag("journey_progress").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_session").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_v0.png")

        composeTestRule.onNodeWithTag("level_2").performClick()
        composeTestRule.onNodeWithTag("level_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("5 exercises").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_level_sheet.png")
        composeTestRule.onNodeWithTag("level_sheet_start").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("training_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Feel the distance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("combo_rail").assertIsDisplayed()
        assertTrue(audioEngine.played.isNotEmpty())
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_question.png")

        val correct = audioEngine.played.last().interval
        composeTestRule.onNodeWithTag("answer_${correct.name}").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Perfect!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("exercise_circle").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_feedback.png")

        composeTestRule.onNodeWithTag("music_view_toggle").performClick()
        composeTestRule.mainClock.advanceTimeBy(300)
        composeTestRule.onNodeWithTag("piano_keyboard").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_feedback_piano.png")
        composeTestRule.onNodeWithTag("music_view_toggle").performClick()
        composeTestRule.mainClock.advanceTimeBy(300)
        composeTestRule.onNodeWithTag("exercise_circle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_notation_toggle").performClick()
        composeTestRule.onNodeWithTag("exercise_circle").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/training_feedback_letters.png")

        composeTestRule.onNodeWithTag("next_question").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Feel the distance").assertIsDisplayed()
        assertEquals(2, audioEngine.played.size)
    }

    @Test
    fun homeScrollsThroughChapters() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen").performScrollToIndex(2)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Chord Garden").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_chapter_2.png")

        composeTestRule.onNodeWithTag("home_screen").performScrollToIndex(3)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Scale Forest").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/home_chapter_3.png")
    }

    @Test
    fun fiveCorrectAnswersShowResultAndHomeSummary() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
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

    @Test
    fun practiceStartsSessionAndExploresTools() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { audioEngine },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Practice").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/practice_v0.png")

        composeTestRule.onNodeWithTag("practice_recommended").performClick()
        composeTestRule.onNodeWithTag("practice_config").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/practice_config.png")
        composeTestRule.onNodeWithTag("practice_start").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("training_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Interval distance").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/practice_training.png")
        composeTestRule.onNodeWithTag("training_exit").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("practice_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("practice_explore_harmony").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("practice_harmony").performScrollTo().assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/practice_harmony.png")

        composeTestRule.onNodeWithTag("practice_explore_keys").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("practice_keys").performScrollTo().assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/practice_keys.png")
    }
}
