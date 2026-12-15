package com.eartraining

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.eartraining.ui.circle.CircleOfFifthsScreen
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
class CircleOfFifthsCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun circleOfFifthsRenders() {
        composeTestRule.setContent {
            EarTrainingTheme {
                CircleOfFifthsScreen()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("circle_of_fifths_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_of_fifths_wheel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_key_C").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_key_G").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_key_F").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/circle_of_fifths.png")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun circleOfFifthsFitsAt360dp() {
        composeTestRule.setContent {
            EarTrainingTheme {
                CircleOfFifthsScreen()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("circle_of_fifths_wheel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("circle_key_Db").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/circle_of_fifths_360.png")
    }
}
