package com.jeluchu.jchucomponents.gallery

import kotlinx.serialization.Serializable

/** What a [JchuGalleryItem] points to. */
@Serializable
enum class JchuGalleryItemType { Image, Video }

/**
 * An image or a video of a [JchuGalleryScreen].
 *
 * @param url Full size image or playable video.
 * @param thumbnailUrl Smaller image for the grid. Videos need one to look good, as they are not decoded there.
 * @param title Shown in the viewer's top bar and used as the content description.
 * @param type Guessed from the extension of [url]; set it when the URL has none.
 */
@Serializable
data class JchuGalleryItem(
    val url: String,
    val thumbnailUrl: String? = null,
    val title: String? = null,
    val type: JchuGalleryItemType = galleryItemTypeOf(url),
)

private val videoExtensions = setOf("mp4", "m4v", "mov", "webm", "mkv", "m3u8", "mpd")
private val knownExtensions = videoExtensions + setOf("jpg", "jpeg", "png", "gif", "webp", "avif", "heic", "bmp")

/** Lower case extension of the file in [url], ignoring query and fragment, or null when unknown. */
internal fun mediaExtensionOf(url: String): String? =
    url.substringBefore('#')
        .substringBefore('?')
        .substringAfterLast('/')
        .substringAfterLast('.', missingDelimiterValue = "")
        .lowercase()
        .takeIf { it in knownExtensions }

internal fun galleryItemTypeOf(url: String): JchuGalleryItemType =
    if (mediaExtensionOf(url) in videoExtensions) JchuGalleryItemType.Video else JchuGalleryItemType.Image
