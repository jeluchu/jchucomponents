package com.jeluchu.jchucomponents.qrui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class QrMatrixTest {
    @Test
    fun shortTextGivesTheSmallestSquare() {
        val matrix = assertNotNull(qrMatrixOf("hola"))
        assertEquals(21, matrix.width)
        assertEquals(21, matrix.height)
    }

    @Test
    fun textBeyondAsciiIsEncoded() {
        assertNotNull(qrMatrixOf("Peñón ✓"))
    }

    @Test
    fun emptyOrOversizedContentGivesNothing() {
        assertNull(qrMatrixOf(""))
        assertNull(qrMatrixOf("a".repeat(5000)))
    }
}
