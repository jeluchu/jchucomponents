package com.jeluchu.jchucomponents.ui.graphics

import androidx.compose.ui.graphics.ImageBitmap

/** Encodes this bitmap as PNG, for sharing or saving. Null when the platform could not encode it. */
expect fun ImageBitmap.toPngBytesOrNull(): ByteArray?

/** Encodes this bitmap as JPEG with [quality] from 0 to 100 (no transparency). Null when the platform could not encode it. */
expect fun ImageBitmap.toJpegBytesOrNull(quality: Int = 90): ByteArray?
