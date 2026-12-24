package com.palmerintech.firetube.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Slider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** A TV remote's D-pad on a slider with [dpadLeavesSlider]. */
@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SliderFocusTest {

    @get:Rule val compose = createComposeRule()

    private var value by mutableFloatStateOf(50f)
    private val slider = FocusRequester()
    private lateinit var inputMode: InputModeManager

    /** A slider between two things to focus, with the slider focused. */
    private fun show() {
        compose.setContent {
            inputMode = LocalInputModeManager.current
            Column {
                Box(Modifier.size(48.dp).testTag(ABOVE).focusable())
                Slider(
                    value, { value = it }, valueRange = 0f..100f, steps = 9,
                    modifier = Modifier.fillMaxWidth().testTag(SLIDER).focusRequester(slider).dpadLeavesSlider(),
                )
                Box(Modifier.size(48.dp).testTag(BELOW).focusable())
            }
        }
        compose.runOnIdle {
            inputMode.requestInputMode(InputMode.Keyboard)
            slider.requestFocus()
        }
        compose.onNodeWithTag(SLIDER).assertIsFocused()
    }

    private fun press(key: Key) {
        compose.onRoot().performKeyInput { pressKey(key) }
        compose.waitForIdle()
    }

    @Test
    fun downMovesPastTheSlider() {
        show()
        press(Key.DirectionDown)
        compose.onNodeWithTag(BELOW).assertIsFocused()
        assertEquals(50f, value, 0.001f)
    }

    @Test
    fun upMovesBackAboveIt() {
        show()
        press(Key.DirectionUp)
        compose.onNodeWithTag(ABOVE).assertIsFocused()
        assertEquals(50f, value, 0.001f)
    }

    @Test
    fun leftAndRightStillChangeTheValue() {
        show()
        press(Key.DirectionRight)
        val raised = value
        assertTrue("Right left it at $raised", raised > 50f)
        press(Key.DirectionLeft)
        assertTrue("Left left it at $value", value < raised)
        compose.onNodeWithTag(SLIDER).assertIsFocused()
    }

    private companion object {
        const val ABOVE = "above"
        const val SLIDER = "slider"
        const val BELOW = "below"
    }
}
