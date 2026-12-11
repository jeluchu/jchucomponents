package com.jeluchu.jchucomponents.pdf

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of the PDF reader. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param pageIndicator Page number.
 * @param errorMessage Message of the error screen.
 * @param retry Retry button.
 * @param dialogTitle Title of the share error dialog.
 * @param dialogButton Button of that dialog.
 */
@Immutable
data class JchuPdfReaderTypography(
    val pageIndicator: TextStyle = TextStyle.Default,
    val errorMessage: TextStyle = TextStyle.Default,
    val retry: TextStyle = TextStyle.Default,
    val dialogTitle: TextStyle = TextStyle.Default,
    val dialogButton: TextStyle = TextStyle.Default,
)
