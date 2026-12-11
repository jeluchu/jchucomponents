package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of [JchuWebScreen]. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param title Title of the top bar.
 * @param host Host under the title.
 * @param errorMessage Message of the error screen.
 * @param retry Retry button.
 */
@Immutable
data class JchuWebTypography(
    val title: TextStyle = TextStyle.Default,
    val host: TextStyle = TextStyle.Default,
    val errorMessage: TextStyle = TextStyle.Default,
    val retry: TextStyle = TextStyle.Default,
)
