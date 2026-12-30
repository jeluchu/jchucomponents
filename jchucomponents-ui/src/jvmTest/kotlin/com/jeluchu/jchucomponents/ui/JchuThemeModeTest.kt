package com.jeluchu.jchucomponents.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.theme.JchuThemeMode
import com.jeluchu.jchucomponents.ui.theme.lerpColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JchuThemeModeTest {
    @Test
    fun readsWhatTheAppsAlreadySaved() {
        listOf("FOLLOW_SYSTEM", "follow_system", "system", "", null, "other").forEach {
            assertEquals(JchuThemeMode.FOLLOW_SYSTEM, JchuThemeMode.fromName(it), "$it")
        }
        listOf("LIGHT", "light", "Light").forEach { assertEquals(JchuThemeMode.LIGHT, JchuThemeMode.fromName(it)) }
        listOf("DARK", "dark", "Dark").forEach { assertEquals(JchuThemeMode.DARK, JchuThemeMode.fromName(it)) }
    }

    @Test
    fun whatIsSavedComesBack() {
        JchuThemeMode.entries.forEach {
            assertEquals(it, JchuThemeMode.fromName(it.name))
            assertEquals(it, JchuThemeMode.fromName(it.key))
        }
    }

    @Test
    fun onlyFollowsTheSystemWhenAskedTo() {
        assertTrue(JchuThemeMode.FOLLOW_SYSTEM.isDark(systemIsDark = true))
        assertFalse(JchuThemeMode.FOLLOW_SYSTEM.isDark(systemIsDark = false))
        assertFalse(JchuThemeMode.LIGHT.isDark(systemIsDark = true))
        assertTrue(JchuThemeMode.DARK.isDark(systemIsDark = false))
    }

    /** Reads the colors by reflection, so one added to Material and forgotten in the lerp fails here. */
    @Test
    fun theEndsOfTheLerpAreTheWholeSchemes() {
        val light = lightColorScheme()
        val dark = darkColorScheme(primaryFixed = Color.Red, onSecondaryFixedVariant = Color.Green, onTertiaryFixed = Color.Blue)

        assertEquals(light.colors(), lerpColorScheme(light, dark, 0f).colors())
        assertEquals(dark.colors(), lerpColorScheme(light, dark, 1f).colors())
    }

    private fun ColorScheme.colors(): Map<String, Any?> =
        ColorScheme::class.java.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 && it.returnType == Long::class.java }
            .associate { it.name to it.invoke(this) }
            .also { check(it.size >= 48) { "Only ${it.size} colors read" } }
}
