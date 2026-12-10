package com.jeluchu.jchucomponents.web

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebUrlsTest {
    @Test
    fun onlyHttpAndHttpsAreLoaded() {
        assertTrue(isWebUrl("HTTPS://example.com"))
        assertFalse(isWebUrl("file:///etc/hosts"))
        assertFalse(isWebUrl("javascript:alert(1)"))
        assertFalse(isWebUrl("example.com"))
    }

    @Test
    fun onlyKnownSchemesLeaveTheApp() {
        assertTrue(isExternalUrl("mailto:someone@example.com"))
        assertFalse(isExternalUrl("intent://scan/#Intent;end"))
    }

    @Test
    fun hostIgnoresPathPortAndCredentials() {
        assertEquals("example.com", hostOf("https://user@www.example.com:8080/a?b=1"))
        assertEquals("", hostOf("about:blank"))
    }
}
