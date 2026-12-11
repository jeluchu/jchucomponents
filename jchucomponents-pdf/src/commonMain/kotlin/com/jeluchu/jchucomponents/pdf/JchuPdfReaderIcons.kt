package com.jeluchu.jchucomponents.pdf

import com.jeluchu.jchucomponents.pdf.resources.ic_deco_lock_solid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.pdf.resources.Res
import com.jeluchu.jchucomponents.pdf.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.pdf.resources.ic_deco_arrow_right
import com.jeluchu.jchucomponents.pdf.resources.ic_deco_arrow_rotate_left
import com.jeluchu.jchucomponents.pdf.resources.ic_deco_arrow_rotate_right
import com.jeluchu.jchucomponents.pdf.resources.ic_deco_share_android_solid
import org.jetbrains.compose.resources.vectorResource

/** Icons of [JchuPdfReaderScreen]. They are tinted, so only their shape matters. */
@Immutable
data class JchuPdfReaderIcons(
    val back: ImageVector,
    val share: ImageVector,
    val previousPage: ImageVector,
    val nextPage: ImageVector,
    val rotateLeft: ImageVector,
    val rotateRight: ImageVector,
    val lock: ImageVector,
)

/**
 * Replaces the icons of the PDF reader. Provide it above the navigation host:
 * `CompositionLocalProvider(LocalJchuPdfReaderIcons provides icons) { ... }`.
 * When it is `null` the reader uses [JchuPdfReaderDefaults.icons].
 */
val LocalJchuPdfReaderIcons = staticCompositionLocalOf<JchuPdfReaderIcons?> { null }

/** Default values of the PDF reader. */
object JchuPdfReaderDefaults {
    /** The icons of the library; replace any of them with the app's own with `copy`. */
    @Composable
    fun icons(): JchuPdfReaderIcons =
        JchuPdfReaderIcons(
            back = vectorResource(Res.drawable.ic_deco_arrow_left),
            share = vectorResource(Res.drawable.ic_deco_share_android_solid),
            previousPage = vectorResource(Res.drawable.ic_deco_arrow_left),
            nextPage = vectorResource(Res.drawable.ic_deco_arrow_right),
            rotateLeft = vectorResource(Res.drawable.ic_deco_arrow_rotate_left),
            rotateRight = vectorResource(Res.drawable.ic_deco_arrow_rotate_right),
            lock = vectorResource(Res.drawable.ic_deco_lock_solid),
        )
}
