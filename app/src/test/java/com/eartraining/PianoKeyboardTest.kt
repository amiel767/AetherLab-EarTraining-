package com.eartraining

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import com.eartraining.ui.components.PianoKeyboard
import com.eartraining.ui.theme.EarTrainingTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi", sdk = [36])
class PianoKeyboardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun whiteKeyPlaysItsMidiNote() {
        var played = -1
        composeTestRule.setContent {
            EarTrainingTheme {
                PianoKeyboard(startMidi = 60, octaves = 2, onKey = { played = it })
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("build/tmp/piano_force_draw.png")
        composeTestRule.onNodeWithTag("piano_keyboard").performTouchInput {
            click(Offset(width * 0.08f, height * 0.45f))
        }
        assertEquals("expected C4, got $played", 60, played)
    }

    @Test
    fun blackKeyPlaysItsMidiNote() {
        var played = -1
        composeTestRule.setContent {
            EarTrainingTheme {
                PianoKeyboard(startMidi = 60, octaves = 2, onKey = { played = it })
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage("build/tmp/piano_force_draw.png")
        composeTestRule.onNodeWithTag("piano_keyboard").performTouchInput {
            click(Offset(width * 0.11f, height * 0.45f))
        }
        assertEquals("expected C#4, got $played", 61, played)
    }
}
