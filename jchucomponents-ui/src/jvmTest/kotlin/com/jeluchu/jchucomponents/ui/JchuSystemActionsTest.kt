package com.jeluchu.jchucomponents.ui.platform

import kotlin.test.Test
import kotlin.test.assertEquals

class JchuSystemActionsTest {
    @Test
    fun mailAddressEncodesItsFields() {
        assertEquals("mailto:a@b.com", mailAddress("a@b.com", "", ""))
        assertEquals(
            "mailto:a@b.com?subject=Hola%20%C3%B1&body=1%2B1%20%26%20m%C3%A1s%0Afin",
            mailAddress("a@b.com", "Hola ñ", "1+1 & más\nfin")
        )
    }

    @Test
    fun fileNamesCannotLeaveTheirFolder() {
        assertEquals("_.._secret.png", safeFileName("../../secret.png"))
        assertEquals("Año 2026-01.png", safeFileName("Año 2026-01.png"))
        assertEquals("file", safeFileName(""))
    }
}
