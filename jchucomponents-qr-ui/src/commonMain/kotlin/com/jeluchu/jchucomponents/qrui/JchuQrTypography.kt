package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of [JchuQrScreen]. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param title Title of the top bar.
 * @param message Message under the code.
 * @param content Content of the code.
 * @param button Share and copy buttons.
 * @param error Shown when the content does not fit in a code.
 */
@Immutable
data class JchuQrTypography(
    val title: TextStyle = TextStyle.Default,
    val message: TextStyle = TextStyle.Default,
    val content: TextStyle = TextStyle.Default,
    val button: TextStyle = TextStyle.Default,
    val error: TextStyle = TextStyle.Default,
)
