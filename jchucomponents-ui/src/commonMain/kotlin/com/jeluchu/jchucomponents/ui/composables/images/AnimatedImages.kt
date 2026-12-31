package com.jeluchu.jchucomponents.ui.composables.images

import coil3.ComponentRegistry

/**
 * Plays animated GIF and WebP images on iOS, desktop and web, where Coil only shows their first frame.
 *
 * ```
 * ImageLoader.Builder(context).components { addAnimatedImages() }.build()
 * ```
 *
 * Call it inside the same `components` block as the rest of the components, because a second block replaces the first.
 *
 * On Android it adds nothing: Coil already has its own decoder, which works by adding the `io.coil-kt.coil3:coil-gif`
 * dependency to the app.
 */
expect fun ComponentRegistry.Builder.addAnimatedImages(): ComponentRegistry.Builder
