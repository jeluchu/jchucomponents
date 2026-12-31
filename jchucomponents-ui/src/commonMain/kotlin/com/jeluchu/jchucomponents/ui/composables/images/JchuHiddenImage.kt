package com.jeluchu.jchucomponents.ui.composables.images

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision

/**
 * An image that cannot be made out while [isHidden], for locked or sensitive content.
 *
 * It is blurred where the device can. Below Android 12 `Modifier.blur` does nothing and would show the image as it is, so
 * there it is loaded with a handful of pixels instead.
 *
 * @param contentDescription Remember not to give away what is hidden.
 */
@Composable
fun JchuHiddenImage(
    model: Any?,
    isHidden: Boolean,
    modifier: Modifier = Modifier,
    blurRadius: Dp = 30.dp,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null
) {
    if (!isHidden || isBlurSupported) {
        JchuNetworkImage(
            model = model,
            modifier = if (isHidden) modifier.blur(blurRadius) else modifier,
            contentScale = contentScale,
            contentDescription = contentDescription
        )
    } else {
        Box(modifier.clipToBounds()) {
            AsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = ImageRequest.Builder(LocalPlatformContext.current).data(model).pixelated().build(),
                filterQuality = FilterQuality.None,
                contentScale = contentScale,
                contentDescription = contentDescription
            )
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.18f)))
        }
    }
}

/** With its own place in the memory cache: otherwise Coil could reuse the whole image if it was shown before. */
internal fun ImageRequest.Builder.pixelated(): ImageRequest.Builder =
    size(PIXELS)
        .precision(Precision.EXACT)
        .memoryCacheKeyExtra("jchu-pixelated", "true")
        .withoutAnimation()

/** The decoders of animated images could ignore the size. */
internal expect fun ImageRequest.Builder.withoutAnimation(): ImageRequest.Builder

internal expect val isBlurSupported: Boolean

internal const val PIXELS = 14
