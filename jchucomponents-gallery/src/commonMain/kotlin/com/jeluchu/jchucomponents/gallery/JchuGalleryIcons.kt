package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.gallery.resources.Res
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_download_solid
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_image_error_solid
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_lock_solid
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_play_solid
import com.jeluchu.jchucomponents.gallery.resources.ic_deco_share_android_solid
import org.jetbrains.compose.resources.vectorResource

/**
 * Icons of the gallery screens. They are tinted, so only their shape matters.
 *
 * Start from [JchuGalleryDefaults.icons] and replace what the app needs:
 * `JchuGalleryDefaults.icons().copy(back = myArrow)`.
 */
@Immutable
data class JchuGalleryIcons(
    val back: ImageVector,
    val share: ImageVector,
    val save: ImageVector,
    val play: ImageVector,
    val error: ImageVector,
    val lock: ImageVector,
)

/** Default values of the gallery screens. */
object JchuGalleryDefaults {
    /** The icons of the library; replace any of them with the app's own with `copy`. */
    @Composable
    fun icons(): JchuGalleryIcons =
        JchuGalleryIcons(
            back = vectorResource(Res.drawable.ic_deco_arrow_left),
            share = vectorResource(Res.drawable.ic_deco_share_android_solid),
            save = vectorResource(Res.drawable.ic_deco_download_solid),
            play = vectorResource(Res.drawable.ic_deco_play_solid),
            error = vectorResource(Res.drawable.ic_deco_image_error_solid),
            lock = vectorResource(Res.drawable.ic_deco_lock_solid),
        )
}
