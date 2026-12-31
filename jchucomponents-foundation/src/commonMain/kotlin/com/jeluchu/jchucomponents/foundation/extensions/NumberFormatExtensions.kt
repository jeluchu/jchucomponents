package com.jeluchu.jchucomponents.foundation.extensions

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** Whole mebibytes in this number of bytes, as text. */
fun Long.bytesToMeg(): String = (this / (1024L * 1024L)).toString()

/** Formats a duration in milliseconds as `h:mm:ss` (hours only when there are some) or `m:ss`. */
fun Int.milliSecondsToTimer(): String {
    val hours = this / (1000 * 60 * 60)
    val minutes = this % (1000 * 60 * 60) / (1000 * 60)
    val seconds = this % (1000 * 60 * 60) % (1000 * 60) / 1000
    val secondsText = if (seconds < 10) "0$seconds" else "$seconds"
    val hoursText = if (hours > 0) "$hours:" else ""
    val minutesText = if (hours > 0 && minutes < 10) "0$minutes" else "$minutes"
    return "$hoursText$minutesText:$secondsText"
}

/** Rounds this value to the nearest multiple of ten; `null` counts as `0`. */
fun Int?.roundUpToNearestTen(): Int = ((((this ?: 0) + 5) / 10.0).roundToInt() * 10)

/** Groups the digits by thousands with `.`: `1234567` becomes `1.234.567`. */
fun Int.thousandsFormat(): String {
    val grouped = abs(toLong()).toString().reversed().chunked(3).joinToString(".").reversed()
    return if (this < 0) "-$grouped" else grouped
}

/**
 * This number with exactly [decimals] decimals, rounding halves away from zero: `3.14159` becomes `3.14`. It is the
 * `"%.2f".format(value)` of the JVM for every platform, and always with the same [separator] whatever the language.
 */
fun Double.toDecimalString(decimals: Int = 2, separator: Char = '.'): String {
    require(decimals in 0..MAX_DECIMALS) { "decimals must be between 0 and $MAX_DECIMALS" }
    if (!isFinite()) return toString()
    var factor = 1L
    repeat(decimals) { factor *= 10 }
    val value = abs(this)
    var whole = floor(value)
    // Apart from the whole part, the decimals keep their precision in large numbers.
    var fraction = floor((value - whole) * factor + 0.5).toLong()
    if (fraction >= factor) {
        whole++
        fraction = 0
    }
    // From here on a Double has no decimals, and a Long could not hold it.
    if (whole >= Long.MAX_VALUE.toDouble()) return toString()
    val sign = if (this < 0 && (whole > 0 || fraction > 0)) "-" else ""
    val wholeText = "$sign${whole.toLong()}"
    return if (decimals == 0) wholeText else wholeText + separator + fraction.toString().padStart(decimals, '0')
}

/** As [Double.toDecimalString]. */
fun Float.toDecimalString(decimals: Int = 2, separator: Char = '.'): String =
    toDouble().toDecimalString(decimals, separator)

private const val MAX_DECIMALS = 9
