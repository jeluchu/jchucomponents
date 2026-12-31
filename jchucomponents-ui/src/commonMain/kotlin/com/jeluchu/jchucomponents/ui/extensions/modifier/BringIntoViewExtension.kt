package com.jeluchu.jchucomponents.ui.extensions.modifier

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Scrolls this whole container into view, with [margin] around it, when a field inside takes the focus and the keyboard
 * opens. Put it on the card or column that holds the field with its label and its error, not on the field itself.
 */
@Composable
fun Modifier.bringIntoViewOnFocus(margin: Dp = 24.dp): Modifier {
    val density = LocalDensity.current
    val requester = remember { BringIntoViewRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0
    LaunchedEffect(hasFocus, isKeyboardOpen) {
        if (hasFocus && isKeyboardOpen) {
            delay(KEYBOARD_SETTLE_MILLIS)
            val space = with(density) { margin.toPx() }
            requester.bringIntoView(Rect(0f, -space, size.width.toFloat(), size.height + space))
        }
    }
    return this
        .onSizeChanged { size = it }
        .onFocusChanged { hasFocus = it.hasFocus }
        .bringIntoViewRequester(requester)
}

/** The keyboard and the content that shrinks with it have to stop before measuring where to scroll. */
private const val KEYBOARD_SETTLE_MILLIS = 250L
