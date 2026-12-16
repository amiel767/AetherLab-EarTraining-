package com.eartraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
class BottomBarCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun fourTabsRenderAndNavigate() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { TestAudioEngine() },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bottom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Home").assertIsSelected().assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Practice").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Progress").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Profile").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Home").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_home.png")

        composeTestRule.onNodeWithTag("tab_Practice").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Practice").assertIsSelected()
        composeTestRule.onNodeWithTag("practice_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_practice.png")

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Progress").assertIsSelected()
        composeTestRule.onNodeWithTag("progress_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_progress.png")

        composeTestRule.onNodeWithTag("tab_Profile").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Profile").assertIsSelected()
        composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_profile.png")

        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun fourTabsFitAt360dp() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(
                    audioEngineFactory = { TestAudioEngine() },
                    progressStore = InMemoryProgressStore(demoSnapshot()),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Home").assertIsSelected()
        composeTestRule.onNodeWithTag("tab_Practice").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Progress").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Profile").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_360.png")

        composeTestRule.onNodeWithTag("tab_Progress").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Progress").assertIsSelected()
        composeTestRule.onNodeWithTag("progress_screen").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_360_progress.png")
    }
}
