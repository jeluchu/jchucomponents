package com.jeluchu.catalog.compose

import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.gallery.JchuGalleryItem
import com.jeluchu.jchucomponents.gallery.JchuGalleryScreen
import com.jeluchu.jchucomponents.gallery.JchuImageViewerScreen
import com.jeluchu.jchucomponents.gallery.JchuViewerOptions

private const val CLIP = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"

private const val FREE_ITEMS = 6

private val demoItems: List<JchuGalleryItem> =
    listOf(
        JchuGalleryItem(url = CLIP, thumbnailUrl = "https://picsum.photos/id/360/400", title = "Flower"),
    ) +
        listOf(10, 15, 29, 43, 57, 69, 76, 88, 106, 120, 133).map { id ->
            JchuGalleryItem(
                url = "https://picsum.photos/id/$id/1600/1100",
                thumbnailUrl = "https://picsum.photos/id/$id/400",
                title = "Photo $id",
            )
        }

@Composable
fun GalleryDemo(onOpen: () -> Unit, onOpenImage: () -> Unit) {
    Text("Gallery", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the gallery") }
    Button(onClick = onOpenImage) { Text("Open one premium image") }
}

/** The last photos are premium: they stay in the grid with a padlock. */
@Composable
fun GalleryDemoScreen(subscribed: Boolean, onPaywall: (Any) -> Unit, onBack: () -> Unit) =
    JchuGalleryScreen(
        items = demoItems,
        onBack = onBack,
        itemState = { item ->
            JchuFeatureState.premium(subscribed || demoItems.indexOf(item) < FREE_ITEMS)
        },
        onLockedItemClick = { onPaywall(it.title.orEmpty()) },
    )

/** A single image where saving is premium and sharing is free. */
@Composable
fun ImageDemoScreen(subscribed: Boolean, onPaywall: (Any) -> Unit, onBack: () -> Unit) =
    JchuImageViewerScreen(
        url = "https://picsum.photos/id/29/1600/1100",
        title = "Save is premium",
        options = JchuViewerOptions(
            save = JchuFeatureState.premium(subscribed),
            onLockedClick = { feature, _ -> onPaywall(feature) },
        ),
        onBack = onBack,
    )
