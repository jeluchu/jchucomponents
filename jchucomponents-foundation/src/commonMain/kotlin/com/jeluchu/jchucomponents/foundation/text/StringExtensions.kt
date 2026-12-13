package com.jeluchu.jchucomponents.foundation.text

/**
 * Splits this string into equally sized groups and joins them with [separator].
 *
 * The final group may contain fewer than [groupSize] characters.
 */
fun String.formatInGroups(
    groupSize: Int = 4,
    separator: String = "-"
): String {
    require(groupSize > 0) { "Group size must be greater than zero" }
    return chunked(groupSize).joinToString(separator)
}

/** Returns this string, or [default] when it is empty. */
fun String.getTranslateOrDefault(default: String): String = ifEmpty { default }

/** `true` when this string is not the literal `"0"` (a number-as-string flag used by several backends). */
fun String.isNotZero(): Boolean = this != "0"

/**
 * `true` when a store/availability code means "not available": empty, `"0"`, `"na"`/`"NA"`, `"nts"` or `"NFS"`.
 */
fun String.isBuyNotAvailability(): Boolean =
    isEmpty() || this == "0" || this == "na" || this == "NA" || this == "nts" || this == "NFS"

private val isoDateRegex = Regex("\\d{4}-\\d{2}-\\d{2}")

/**
 * The leading `yyyy-MM-dd` of an ISO-8601 date or date-time (`2026-12-11` or `2026-12-11T10:00:00Z`),
 * or `null` when the text does not start with one. The calendar is not validated, only the shape.
 */
fun String?.toIsoDateOrNull(): String? =
    this?.trim()
        ?.takeIf { it.length >= 10 }
        ?.substring(startIndex = 0, endIndex = 10)
        ?.takeIf(isoDateRegex::matches)
