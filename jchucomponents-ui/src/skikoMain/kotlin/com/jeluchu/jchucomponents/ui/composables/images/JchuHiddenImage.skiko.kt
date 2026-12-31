package com.jeluchu.jchucomponents.ui.composables.images

import coil3.request.ImageRequest

internal actual fun ImageRequest.Builder.withoutAnimation(): ImageRequest.Builder = this

internal actual val isBlurSupported: Boolean = true
