package com.jeluchu.jchucomponents.qrui

import com.jeluchu.jchucomponents.qrui.resources.ic_deco_lock_solid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.qrui.resources.Res
import com.jeluchu.jchucomponents.qrui.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.qrui.resources.ic_deco_copy
import com.jeluchu.jchucomponents.qrui.resources.ic_deco_share_android_solid
import org.jetbrains.compose.resources.vectorResource

/** Icons of [JchuQrScreen]. They are tinted, so only their shape matters. */
@Immutable
data class JchuQrIcons(
    val back: ImageVector,
    val share: ImageVector,
    val copy: ImageVector,
    val lock: ImageVector,
)

/** Default values of the QR screen. */
object JchuQrDefaults {
    /** The icons of the library; replace any of them with the app's own with `copy`. */
    @Composable
    fun icons(): JchuQrIcons =
        JchuQrIcons(
            back = vectorResource(Res.drawable.ic_deco_arrow_left),
            share = vectorResource(Res.drawable.ic_deco_share_android_solid),
            copy = vectorResource(Res.drawable.ic_deco_copy),
            lock = vectorResource(Res.drawable.ic_deco_lock_solid),
        )
}
