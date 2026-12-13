package com.jeluchu.jchucomponents.foundation.extensions

import com.jeluchu.jchucomponents.foundation.text.toIsoDateOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IsoDateTextTest {
    @Test
    fun keepsTheLeadingDateOfDatesAndDateTimes() {
        assertEquals("2026-12-11", "2026-12-11".toIsoDateOrNull())
        assertEquals("2026-12-11", " 2026-12-11T10:00:00Z ".toIsoDateOrNull())
    }

    @Test
    fun returnsNullWhenThereIsNoLeadingDate() {
        assertNull(null.toIsoDateOrNull())
        assertNull("11/12/2026".toIsoDateOrNull())
        assertNull("2026-12".toIsoDateOrNull())
        assertNull("".toIsoDateOrNull())
    }
}
