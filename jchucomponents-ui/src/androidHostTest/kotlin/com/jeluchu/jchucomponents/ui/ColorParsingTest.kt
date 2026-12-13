package com.jeluchu.jchucomponents.ui

import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.extensions.color.toComposeColor
import com.jeluchu.jchucomponents.ui.extensions.color.toComposeColorOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ColorParsingTest {
    @Test
    fun sixDigitsAreOpaqueWithOrWithoutHash() {
        assertEquals(Color(0xFF336699), "#336699".toComposeColorOrNull())
        assertEquals(Color(0xFF336699), " 336699 ".toComposeColorOrNull())
    }

    @Test
    fun eightDigitsCarryTheAlpha() {
        assertEquals(Color(0x80336699), "#80336699".toComposeColorOrNull())
    }

    @Test
    fun invalidTextFallsBack() {
        assertNull("blue".toComposeColorOrNull())
        assertNull("#123".toComposeColorOrNull())
        assertEquals(Color.Red, "nope".toComposeColor(default = Color.Red))
    }
}
