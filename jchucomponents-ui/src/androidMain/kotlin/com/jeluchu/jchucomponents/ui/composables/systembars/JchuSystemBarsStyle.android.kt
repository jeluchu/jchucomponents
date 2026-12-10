package com.jeluchu.jchucomponents.ui.composables.systembars

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun JchuSystemBarsStyle(darkBackground: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, darkBackground) {
        val window = view.context.findActivity()?.window ?: return@DisposableEffect onDispose {}
        val bars = WindowCompat.getInsetsController(window, view)
        val lightStatusBars = bars.isAppearanceLightStatusBars
        val lightNavigationBars = bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = !darkBackground
        bars.isAppearanceLightNavigationBars = !darkBackground
        onDispose {
            bars.isAppearanceLightStatusBars = lightStatusBars
            bars.isAppearanceLightNavigationBars = lightNavigationBars
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
