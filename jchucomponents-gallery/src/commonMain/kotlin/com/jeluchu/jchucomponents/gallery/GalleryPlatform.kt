package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Composable

/** Takes the file of an item out of the app: share sheet or the device's photo library. */
internal interface GalleryExporter {
    /** False when the platform cannot save without asking the app for something it does not have. */
    val canSave: Boolean

    /** [text] goes along with the file when given. */
    suspend fun share(item: JchuGalleryItem, text: String?)

    suspend fun save(item: JchuGalleryItem)
}

@Composable
internal expect fun rememberGalleryExporter(): GalleryExporter

/** System back while the viewer is open inside the gallery. */
@Composable
internal expect fun GalleryBackHandler(onBack: () -> Unit)
