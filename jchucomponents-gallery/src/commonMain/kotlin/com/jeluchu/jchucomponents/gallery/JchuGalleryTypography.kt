package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of the grid of [JchuGalleryScreen]. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param title Title of the top bar.
 * @param empty Default message without items.
 */
@Immutable
data class JchuGalleryTypography(
    val title: TextStyle = TextStyle.Default,
    val empty: TextStyle = TextStyle.Default,
)
