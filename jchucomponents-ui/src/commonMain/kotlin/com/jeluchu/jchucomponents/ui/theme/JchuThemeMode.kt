package com.jeluchu.jchucomponents.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Light, dark or whatever the device uses. Apps save its [name] or its [key], so the entries must keep them.
 *
 * @property key Short text to save, the same that the iOS apps used in `UserDefaults`.
 */
enum class JchuThemeMode(
    val key: String
) {
    FOLLOW_SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    /** Whether to draw dark, given what the device uses. */
    fun isDark(systemIsDark: Boolean): Boolean =
        when (this) {
            FOLLOW_SYSTEM -> systemIsDark
            LIGHT -> false
            DARK -> true
        }

    companion object {
        /** Reads a saved [name] or [key], in any case. Anything else is [FOLLOW_SYSTEM]. */
        fun fromName(name: String?): JchuThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: FOLLOW_SYSTEM
    }
}

/** The mode in use and how to change it, for the screens that let people choose it. */
@Immutable
data class JchuThemeModeController(
    val selectedTheme: JchuThemeMode = JchuThemeMode.FOLLOW_SYSTEM,
    val onThemeSelected: (JchuThemeMode) -> Unit = {}
)

/** Provided by the theme of the app. */
val LocalJchuThemeModeController = staticCompositionLocalOf { JchuThemeModeController() }
