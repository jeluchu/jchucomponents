package com.jeluchu.jchucomponents.ui.extensions.color

import androidx.compose.ui.graphics.Color

/**
 * Parses `RRGGBB` or `AARRGGBB` (with or without a leading `#`, surrounding spaces ignored) into a [Color].
 * A six-digit value is opaque. Returns `null` when the text is not a valid hex color.
 */
fun String.toComposeColorOrNull(): Color? {
    val hex = trim().removePrefix("#")
    if (hex.length != 6 && hex.length != 8) return null
    val argb = hex.toLongOrNull(radix = 16) ?: return null
    return Color((if (hex.length == 6) argb or 0xFF000000L else argb).toInt())
}

/** Like [toComposeColorOrNull], but returns [default] when the text is not a valid hex color. */
fun String.toComposeColor(default: Color = Color.Unspecified): Color = toComposeColorOrNull() ?: default
