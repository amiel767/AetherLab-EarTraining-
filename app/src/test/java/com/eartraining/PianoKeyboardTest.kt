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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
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

    private var previousRecordMode: String? = null

    @Before
    fun forceDraw() {
        previousRecordMode = System.getProperty("roborazzi.test.record")
        System.setProperty("roborazzi.test.record", "true")
    }

    @After
    fun restoreRecordMode() {
        if (previousRecordMode == null) {
            System.clearProperty("roborazzi.test.record")
        } else {
            System.setProperty("roborazzi.test.record", previousRecordMode!!)
        }
    }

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
            click(Offset(width * 0.04f, height * 0.78f))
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
            click(Offset(width * 0.13f, height * 0.25f))
        }
        assertEquals("expected C#4, got $played", 61, played)
    }
}
