package com.jeluchu.jchucomponents.foundation.uuid

import kotlin.uuid.Uuid

/**
 * Generates a random (version 4) UUID as a lowercase string with hyphens, the same on every platform.
 */
fun generateUUID(): String = Uuid.random().toString()
