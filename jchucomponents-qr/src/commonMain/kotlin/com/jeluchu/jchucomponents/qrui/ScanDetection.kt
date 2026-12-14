package com.jeluchu.jchucomponents.qrui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** A code seen in a frame; [center] is in pixels of the preview. */
internal data class ScanDetection(val result: JchuScanResult, val center: Offset)

/** Picks what to report among the codes of each camera frame, without repeating the same one non-stop. */
internal class ScanFilter(
    private val timeSource: TimeSource = TimeSource.Monotonic,
    private val cooldown: Duration = 2.seconds,
) {
    private var last: JchuScanResult? = null
    private var lastSeen: TimeMark? = null

    fun accept(detections: List<ScanDetection>, formats: Set<JchuScanFormat>, area: Rect?): JchuScanResult? {
        val result = detections
            .firstOrNull { it.result.format in formats && (area == null || area.contains(it.center)) }
            ?.result ?: return null
        val seen = lastSeen
        val repeated = result == last && seen != null && seen.elapsedNow() < cooldown
        last = result
        lastSeen = timeSource.markNow()
        return result.takeUnless { repeated }
    }

    fun reset() {
        last = null
        lastSeen = null
    }
}

/** iOS reads UPC-A codes as EAN-13 with a leading zero; this gives them back as Android does. */
internal fun upcAOrSelf(result: JchuScanResult, formats: Set<JchuScanFormat>): JchuScanResult =
    if (result.format == JchuScanFormat.Ean13 && JchuScanFormat.UpcA in formats &&
        result.value.length == EAN_13_LENGTH && result.value.startsWith('0')
    ) {
        JchuScanResult(result.value.drop(1), JchuScanFormat.UpcA)
    } else {
        result
    }

private const val EAN_13_LENGTH = 13
