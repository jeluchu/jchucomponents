package com.jeluchu.jchucomponents.foundation.extensions.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * True when at least [age] has passed since this moment, in epoch milliseconds. Meant for the last time something was
 * fetched, where 0 (never) is always old:
 *
 * ```
 * if (lastFetchTime.isOlderThan(7.days)) refresh()
 * ```
 */
fun Long.isOlderThan(age: Duration, now: Long = currentTimeMillis()): Boolean = now - this >= age.inWholeMilliseconds

/** True when [now] is in a later day than this moment, both in epoch milliseconds and seen from [timeZone]. */
fun Long.isBeforeToday(
    now: Long = currentTimeMillis(),
    timeZone: TimeZone = TimeZone.currentSystemDefault()
): Boolean = now.toDate(timeZone) > toDate(timeZone)

private fun Long.toDate(timeZone: TimeZone) = Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone).date
