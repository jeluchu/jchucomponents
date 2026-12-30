package com.jeluchu.jchucomponents.ui

import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.layouts.JchuWindowHeightClass
import com.jeluchu.jchucomponents.ui.composables.layouts.JchuWindowLayout
import com.jeluchu.jchucomponents.ui.composables.layouts.JchuWindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JchuWindowLayoutTest {
    @Test
    fun phonePortraitIsCompactAndSinglePane() {
        val layout = JchuWindowLayout(width = 390.dp, height = 844.dp)
        assertEquals(JchuWindowWidthClass.Compact, layout.widthClass)
        assertEquals(JchuWindowHeightClass.Medium, layout.heightClass)
        assertFalse(layout.isLandscape)
        assertFalse(layout.isWide)
        assertFalse(layout.useTwoPane)
    }

    @Test
    fun phoneLandscapeHasCompactHeightAndUsesTwoPanes() {
        val layout = JchuWindowLayout(width = 844.dp, height = 390.dp)
        assertTrue(layout.isCompactHeight)
        assertTrue(layout.isLandscape)
        assertTrue(layout.useTwoPane)
    }

    @Test
    fun smallLandscapeWindowUsesTwoPanesWithoutBeingWide() {
        val layout = JchuWindowLayout(width = 568.dp, height = 320.dp)
        assertFalse(layout.isWide)
        assertTrue(layout.useTwoPane)
    }

    @Test
    fun widthClassChangesAtTheMaterialBreakpoints() {
        assertEquals(JchuWindowWidthClass.Compact, JchuWindowLayout(599.dp, 900.dp).widthClass)
        assertEquals(JchuWindowWidthClass.Medium, JchuWindowLayout(600.dp, 900.dp).widthClass)
        assertEquals(JchuWindowWidthClass.Medium, JchuWindowLayout(839.dp, 900.dp).widthClass)
        assertEquals(JchuWindowWidthClass.Expanded, JchuWindowLayout(840.dp, 900.dp).widthClass)
    }

    @Test
    fun heightClassChangesAtTheMaterialBreakpoints() {
        assertEquals(JchuWindowHeightClass.Compact, JchuWindowLayout(400.dp, 479.dp).heightClass)
        assertEquals(JchuWindowHeightClass.Medium, JchuWindowLayout(400.dp, 480.dp).heightClass)
        assertEquals(JchuWindowHeightClass.Medium, JchuWindowLayout(400.dp, 899.dp).heightClass)
        assertEquals(JchuWindowHeightClass.Expanded, JchuWindowLayout(400.dp, 900.dp).heightClass)
    }
}
