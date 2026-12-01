package com.jeluchu.jchucomponents.ui.graphics

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

actual fun ImageBitmap.toPngBytesOrNull(): ByteArray? =
    runCatching { Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes }.getOrNull()

actual fun ImageBitmap.toJpegBytesOrNull(quality: Int): ByteArray? =
    runCatching {
        Image.makeFromBitmap(asSkiaBitmap()).encodeToData(EncodedImageFormat.JPEG, quality.coerceIn(0, 100))?.bytes
    }.getOrNull()
