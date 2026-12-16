package com.eartraining

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.theme.EarTheme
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
class PianoKeyboardCaptureTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun keyBedAtRestAndPressed() {
        composeTestRule.setContent {
            EarTrainingTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EarTheme.colors.bgCanvasBottom)
                        .padding(16.dp),
                ) {
                    PianoKeyboard(
                        startMidi = 60,
                        octaves = 2,
                        rootMidi = 60,
                        targetMidi = 67,
                        height = 200.dp,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/piano_keyboard_3d.png")

        composeTestRule.onNodeWithTag("piano_keyboard").performTouchInput {
            down(Offset(width * 0.047f, height * 0.85f))
        }
        composeTestRule.mainClock.advanceTimeBy(120)
        composeTestRule.onRoot().captureRoboImage("src/test/screenshots/piano_keyboard_3d_pressed.png")
        composeTestRule.onNodeWithTag("piano_keyboard").performTouchInput { up() }
    }
}
