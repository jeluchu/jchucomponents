package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of the full screen viewer. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param title Title of the item.
 * @param counter Position among the items.
 * @param notice Messages of saving and sharing.
 */
@Immutable
data class JchuViewerTypography(
    val title: TextStyle = TextStyle.Default,
    val counter: TextStyle = TextStyle.Default,
    val notice: TextStyle = TextStyle.Default,
)
