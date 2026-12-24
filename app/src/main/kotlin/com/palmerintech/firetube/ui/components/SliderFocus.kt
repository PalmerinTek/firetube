package com.palmerintech.firetube.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Makes Up/Down on a TV remote move past a slider. Material's slider takes them to change its value,
 * so focus can never leave it; Left/Right still adjust it.
 */
fun Modifier.dpadLeavesSlider(): Modifier = composed {
    val focusManager = LocalFocusManager.current
    onPreviewKeyEvent { event ->
        val direction = when (event.key) {
            Key.DirectionUp -> FocusDirection.Up
            Key.DirectionDown -> FocusDirection.Down
            else -> return@onPreviewKeyEvent false
        }
        // Both halves are taken even when there's nowhere to go, so the value never changes by accident.
        if (event.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
        true
    }
}
