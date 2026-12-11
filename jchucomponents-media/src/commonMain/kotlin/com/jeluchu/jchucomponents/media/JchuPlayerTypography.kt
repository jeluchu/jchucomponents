package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Fonts of the texts of the players. Each style is merged over the one of the app's `MaterialTheme`, so only what is
 * set changes: `TextStyle(fontFamily = myFont)` keeps size and weight. Colors are not taken from here.
 *
 * @param title Title of what is playing.
 * @param subtitle Artist, in the audio bar.
 * @param time Elapsed time and duration.
 * @param speed Speed button.
 * @param error Playback error.
 */
@Immutable
data class JchuPlayerTypography(
    val title: TextStyle = TextStyle.Default,
    val subtitle: TextStyle = TextStyle.Default,
    val time: TextStyle = TextStyle.Default,
    val speed: TextStyle = TextStyle.Default,
    val error: TextStyle = TextStyle.Default,
)
