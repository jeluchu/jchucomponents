package com.jeluchu.jchucomponents.ui.composables.systembars

import androidx.compose.runtime.Composable

/**
 * Keeps the status and navigation bar icons readable over a full screen, and restores them on leaving it.
 * Only Android needs it; the other platforms leave their bars as they are.
 *
 * @param darkBackground What is behind the bars is dark, so their icons have to be light.
 */
@Composable
expect fun JchuSystemBarsStyle(darkBackground: Boolean)
