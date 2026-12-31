package com.jeluchu.jchucomponents.ui.composables.images

import android.os.Build
import coil3.decode.BitmapFactoryDecoder
import coil3.request.ImageRequest

internal actual fun ImageRequest.Builder.withoutAnimation(): ImageRequest.Builder =
    decoderFactory(BitmapFactoryDecoder.Factory())

internal actual val isBlurSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
