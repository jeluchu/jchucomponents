package com.jeluchu.jchucomponents.foundation.uuid

import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UuidGeneratorTest {
    @Test
    fun generatesLowercaseVersion4OnEveryPlatform() {
        val pattern = Regex("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")

        repeat(20) {
            val uuid = generateUUID()
            assertTrue(pattern.matches(uuid), uuid)
        }
        assertNotEquals(generateUUID(), generateUUID())
    }
}
