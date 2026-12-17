package com.eartraining

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.eartraining.ui.AppShell
import com.eartraining.ui.theme.EarTrainingTheme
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
class AppPersistenceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val audioEngine = TestAudioEngine()

    @Test
    fun completedSessionIsPersistedAndReloaded() {
        val store = InMemoryProgressStore()
        var relaunch by mutableStateOf(0)

        composeTestRule.setContent {
            EarTrainingTheme {
                key(relaunch) {
                    AppShell(
                        audioEngineFactory = { audioEngine },
                        progressStore = store,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("start_session").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        repeat(5) {
            val correct = audioEngine.played.last().interval
            composeTestRule.onNodeWithTag("answer_${correct.name}").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("next_question").performClick()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("back_home").performClick()
        composeTestRule.waitForIdle()

        val saved = store.snapshot
        assertEquals(1, saved.history.size)
        assertEquals(5, saved.earProfile.attempts)
        assertTrue(saved.progress.xp > 0)

        relaunch += 1
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("${saved.progress.xp} XP").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    }

    @Test
    fun assessmentWritesEvidenceAndShowsBreakdown() {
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

        composeTestRule.onNodeWithTag("checkpoint_breakdown").performScrollTo().assertIsDisplayed()
        assertEquals(5, store.snapshot.earProfile.attempts)
    }
}
