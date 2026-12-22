package com.jeluchu.jchucomponents.charts

import kotlin.test.Test
import kotlin.test.assertEquals

class JchuChartMathTest {
    @Test
    fun niceMaxRoundsUpToTidyFigures() {
        assertEquals(4.0, JchuChartMath.niceMax(0.0))
        assertEquals(4.0, JchuChartMath.niceMax(3.0))
        assertEquals(5.0, JchuChartMath.niceMax(5.0))
        assertEquals(10.0, JchuChartMath.niceMax(7.0))
        assertEquals(250.0, JchuChartMath.niceMax(210.0))
        assertEquals(500.0, JchuChartMath.niceMax(300.0))
        assertEquals(1000.0, JchuChartMath.niceMax(810.0))
        assertEquals(4.0, JchuChartMath.niceMax(Double.NaN))
    }

    @Test
    fun averageStartsAtTheFirstActiveSlot() {
        assertEquals(0.0, JchuChartMath.averageFromFirstActive(listOf(0.0, 0.0)))
        assertEquals(0.0, JchuChartMath.averageFromFirstActive(emptyList()))
        assertEquals(50.0, JchuChartMath.averageFromFirstActive(listOf(0.0, 0.0, 100.0, 0.0)))
        assertEquals(60.0, JchuChartMath.averageFromFirstActive(listOf(30.0, 90.0)))
    }

    @Test
    fun slotIndexIsClampedToTheEnds() {
        assertEquals(0, JchuChartMath.slotIndexAt(-10f, 120f, 12))
        assertEquals(3, JchuChartMath.slotIndexAt(35f, 120f, 12))
        assertEquals(11, JchuChartMath.slotIndexAt(500f, 120f, 12))
        assertEquals(0, JchuChartMath.slotIndexAt(10f, 0f, 12))
    }

    @Test
    fun nearestPointSnapsToTheClosestOne() {
        assertEquals(0, JchuChartMath.nearestPointIndex(0f, 100f, 5))
        assertEquals(2, JchuChartMath.nearestPointIndex(52f, 100f, 5))
        assertEquals(4, JchuChartMath.nearestPointIndex(99f, 100f, 5))
        assertEquals(0, JchuChartMath.nearestPointIndex(40f, 100f, 1))
    }

    @Test
    fun fractionHandlesEmptyTotals() {
        assertEquals(0f, JchuChartMath.fraction(5.0, 0.0))
        assertEquals(.25f, JchuChartMath.fraction(25.0, 100.0))
        assertEquals(1f, JchuChartMath.fraction(300.0, 100.0))
    }

    @Test
    fun defaultFormatDropsUselessDecimals() {
        assertEquals("12", jchuDefaultValueFormat(12.0))
        assertEquals("12.5", jchuDefaultValueFormat(12.5))
    }
}
