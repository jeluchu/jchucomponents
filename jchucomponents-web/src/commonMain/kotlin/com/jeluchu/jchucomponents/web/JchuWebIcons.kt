package com.jeluchu.jchucomponents.web

import com.jeluchu.jchucomponents.web.resources.ic_deco_lock_solid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.web.resources.Res
import com.jeluchu.jchucomponents.web.resources.ic_deco_arrow_clockwise_solid
import com.jeluchu.jchucomponents.web.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.web.resources.ic_deco_link_off_solid
import com.jeluchu.jchucomponents.web.resources.ic_deco_open_solid
import com.jeluchu.jchucomponents.web.resources.ic_deco_share_android_solid
import org.jetbrains.compose.resources.vectorResource

/** Icons of [JchuWebScreen]. They are tinted, so only their shape matters. */
@Immutable
data class JchuWebIcons(
    val back: ImageVector,
    val reload: ImageVector,
    val share: ImageVector,
    val openInBrowser: ImageVector,
    val error: ImageVector,
    val lock: ImageVector,
)

/** Default values of the web screen. */
object JchuWebDefaults {
    /** The icons of the library; replace any of them with the app's own with `copy`. */
    @Composable
    fun icons(): JchuWebIcons =
        JchuWebIcons(
            back = vectorResource(Res.drawable.ic_deco_arrow_left),
            reload = vectorResource(Res.drawable.ic_deco_arrow_clockwise_solid),
            share = vectorResource(Res.drawable.ic_deco_share_android_solid),
            openInBrowser = vectorResource(Res.drawable.ic_deco_open_solid),
            error = vectorResource(Res.drawable.ic_deco_link_off_solid),
            lock = vectorResource(Res.drawable.ic_deco_lock_solid),
        )
}
