package com.jeluchu.jchucomponents.foundation.extensions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NumberFormatExtensionsTest {
    @Test
    fun thousandsFormatGroupsWithDots() {
        assertEquals("1.234.567", 1_234_567.thousandsFormat())
        assertEquals("999", 999.thousandsFormat())
        assertEquals("1.000", 1_000.thousandsFormat())
        assertEquals("0", 0.thousandsFormat())
        assertEquals("-1.000", (-1_000).thousandsFormat())
        assertEquals("-2.147.483.648", Int.MIN_VALUE.thousandsFormat())
    }

    @Test
    fun milliSecondsToTimerShowsHoursOnlyWhenNeeded() {
        assertEquals("0:00", 0.milliSecondsToTimer())
        assertEquals("1:05", 65_000.milliSecondsToTimer())
        assertEquals("1:01:05", 3_665_000.milliSecondsToTimer())
    }

    @Test
    fun roundUpToNearestTenTreatsNullAsZero() {
        assertEquals(20, 14.roundUpToNearestTen())
        assertEquals(10, (null as Int?).roundUpToNearestTen())
    }

    @Test
    fun bytesToMegDropsTheRemainder() {
        assertEquals("5", (5L * 1024 * 1024 + 1).bytesToMeg())
        assertEquals("0", 1_024L.bytesToMeg())
    }

    @Test
    fun orEmptyFallsBackToTheDefault() {
        assertEquals(0, (null as Int?).orEmpty())
        assertEquals(7L, (null as Long?).orEmpty(7L))
        assertEquals(3, 3.orEmpty())
        assertEquals(0.0, (null as Double?).orEmpty())
        assertEquals(0f, (null as Float?).orEmpty())
        assertTrue(5.isNotEmpty())
        assertFalse(0.isNotEmpty())
    }

    @Test
    fun signChecksCoverAllNumberTypes() {
        assertTrue(1.isPositive())
        assertFalse(0.isPositive())
        assertTrue(0.isPositiveOrZero())
        assertTrue((-1.5).isNegative())
        assertTrue(0L.isNegativeOrZero())
        assertFalse(2f.isNegative())
    }

    @Test
    fun toDecimalStringRoundsAndFills() {
        assertEquals("3.14", 3.14159.toDecimalString())
        assertEquals("2.00", 2.0.toDecimalString())
        assertEquals("0.13", 0.125.toDecimalString())
        assertEquals("-0.13", (-0.125).toDecimalString())
        assertEquals("10.0", 9.96.toDecimalString(1))
        assertEquals("3", 2.5.toDecimalString(0))
        assertEquals("0.05", 0.05f.toDecimalString())
        assertEquals("19,99", 19.99.toDecimalString(separator = ','))
    }

    @Test
    fun toDecimalStringCopesWithTheEdges() {
        assertEquals("0.00", (-0.001).toDecimalString())
        assertEquals("NaN", Double.NaN.toDecimalString())
        assertEquals("123456789012.35", 123_456_789_012.345678.toDecimalString())
        assertEquals("9007199254740991.000000000", 9_007_199_254_740_991.0.toDecimalString(9))
        assertEquals(1e300.toString(), 1e300.toDecimalString())
        assertFailsWith<IllegalArgumentException> { 1.0.toDecimalString(-1) }
    }
}
