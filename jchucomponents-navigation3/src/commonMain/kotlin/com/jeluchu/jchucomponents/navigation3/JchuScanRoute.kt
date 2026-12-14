package com.jeluchu.jchucomponents.navigation3

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** What the scanner looks for. */
@Serializable
enum class JchuScanType {
    Qr,

    /** Barcodes of shop products and other one-dimensional codes. */
    Barcode,
    All,
}

/**
 * The camera scanner as a destination of the back stack. See [NavigateToScan].
 *
 * @param requestKey Tells apart who asked, to give the result back to it.
 * @param type Codes to look for.
 * @param title Fixed title of the screen; the default one when `null`.
 * @param message Text under the title.
 */
@Serializable
data class JchuScanRoute(
    val requestKey: String = "",
    val type: JchuScanType = JchuScanType.Qr,
    val title: String? = null,
    val message: String? = null,
) : NavKey
