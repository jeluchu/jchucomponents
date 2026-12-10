package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jeluchu.jchucomponents.gallery.JchuGalleryItem
import com.jeluchu.jchucomponents.gallery.JchuGalleryScreen
import com.jeluchu.jchucomponents.gallery.JchuImageViewerScreen
import com.jeluchu.jchucomponents.gallery.JchuViewerOptions

private const val CLIP = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"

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

@Composable
fun GalleryDemoScreen(onBack: () -> Unit) = JchuGalleryScreen(items = demoItems, onBack = onBack)

/** A single image whose save and share are locked, as in an app with a subscription. */
@Composable
fun ImageDemoScreen(onBack: () -> Unit) {
    var tries by remember { mutableIntStateOf(0) }
    JchuImageViewerScreen(
        url = "https://picsum.photos/id/29/1600/1100",
        title = if (tries == 0) "Premium photo" else "Locked, tapped $tries",
        options = JchuViewerOptions(locked = true, onLockedClick = { tries++ }),
        onBack = onBack,
    )
}
