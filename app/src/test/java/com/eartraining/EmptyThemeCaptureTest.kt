package com.eartraining

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.eartraining.ui.EmptyThemeScreen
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
class EmptyThemeCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyScreenUsesAetherCanvas() {
        composeTestRule.setContent {
            EarTrainingTheme {
                EmptyThemeScreen()
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("build/screenshots/empty_theme.png")
    }
}
