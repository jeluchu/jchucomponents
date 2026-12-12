package com.jeluchu.jchucomponents.navigation3

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * The full screen viewer of images and videos as a destination of the back stack. See [NavigateToMediaViewer].
 *
 * @param urls Images and videos to page through; the type of each is guessed from its extension.
 * @param initialIndex Item shown first.
 * @param title Fixed title of the viewer; none when `null`.
 */
@Serializable
data class JchuMediaViewerRoute(
    val urls: List<String>,
    val initialIndex: Int = 0,
    val title: String? = null,
) : NavKey
