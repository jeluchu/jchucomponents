package com.jeluchu.jchucomponents.foundation.extensions

import com.jeluchu.jchucomponents.foundation.extensions.time.isBeforeToday
import com.jeluchu.jchucomponents.foundation.extensions.time.isOlderThan
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

class ExpirationExtensionsTest {
    private val now = 1_800_000_000_000L

    @Test
    fun sevenDaysAreSevenDays() {
        val sixDaysAgo = now - 6.days.inWholeMilliseconds
        val sevenDaysAgo = now - 7.days.inWholeMilliseconds

        assertFalse(sixDaysAgo.isOlderThan(7.days, now))
        assertFalse((sevenDaysAgo + 1).isOlderThan(7.days, now))
        assertTrue(sevenDaysAgo.isOlderThan(7.days, now))
    }

    @Test
    fun whatWasNeverFetchedIsOld() {
        assertTrue(0L.isOlderThan(20.days))
    }

    @Test
    fun beforeTodayLooksAtTheDayAndNotAtTheHours() {
        val midnight = 1_767_225_600_000L // 2026-01-01T00:00:00Z

        assertTrue((midnight - 1).isBeforeToday(midnight, TimeZone.UTC))
        assertFalse(midnight.isBeforeToday(midnight + 23.hours.inWholeMilliseconds, TimeZone.UTC))
        assertFalse((midnight + 1.milliseconds.inWholeMilliseconds).isBeforeToday(midnight, TimeZone.UTC))
    }
}
