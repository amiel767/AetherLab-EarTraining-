package com.eartraining

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
class BottomBarCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun bottomBarAndSettingsRender() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(audioEngineFactory = { TestAudioEngine() })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_button")
            .assertHasClickAction()
            .performClick()
        composeTestRule.onNodeWithTag("bottom_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_capsule").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Home").assertIsSelected().assertIsDisplayed()
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Assessments").assertIsDisplayed()

        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_home.png")

        composeTestRule.onNodeWithTag("tab_Training").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Training").assertIsSelected()
        composeTestRule.onNodeWithText("Training").assertIsDisplayed()

        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_training.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun bottomBarFitsAt360dp() {
        composeTestRule.setContent {
            EarTrainingTheme {
                AppShell(audioEngineFactory = { TestAudioEngine() })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_Home").assertIsSelected()
        composeTestRule.onNodeWithTag("tab_Assessments").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_Profile").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_360.png")

        composeTestRule.onNodeWithTag("tab_Assessments").performClick()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_Assessments").assertIsSelected()
        composeTestRule.onAllNodesWithText("Assessments").assertCountEquals(2)
        composeTestRule.onNodeWithTag("placeholder_Assessments").assertIsDisplayed()
        composeTestRule.onNodeWithTag("placeholder_train").assertHasClickAction()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/bottom_360_assessments.png")
    }
}
