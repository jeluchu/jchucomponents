package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.qr.resources.Res
import com.jeluchu.jchucomponents.qr.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_barcode
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_qr
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_torch
import org.jetbrains.compose.resources.vectorResource

/** The icons of [JchuScannerScreen]. */
@Immutable
data class JchuScannerIcons(
    val back: ImageVector,
    val torchOn: ImageVector,
    val torchOff: ImageVector,
    val qr: ImageVector,
    val barcode: ImageVector,
)

object JchuScannerDefaults {
    @Composable
    fun icons(): JchuScannerIcons = JchuScannerIcons(
        back = vectorResource(Res.drawable.ic_deco_arrow_left),
        torchOn = vectorResource(Res.drawable.jchu_scanner_torch),
        torchOff = vectorResource(Res.drawable.jchu_scanner_torch),
        qr = vectorResource(Res.drawable.jchu_scanner_qr),
        barcode = vectorResource(Res.drawable.jchu_scanner_barcode),
    )
}
