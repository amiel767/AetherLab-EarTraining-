package com.eartraining

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
class TabsCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tabsAndSettingsRender() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_button")
            .assertHasClickAction()
            .performClick()
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("Assessments").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Home").assertIsSelected()

        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/tabs_home.png")

        composeTestRule.onNodeWithTag("tab_Training").performClick()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Training").assertIsSelected()

        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/tabs_training.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun tabsFitAt360dp() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Assessments").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/tabs_360.png")
    }
}
