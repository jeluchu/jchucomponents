package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Immutable

/** Kinds of code the scanner can read on both Android and iOS. */
enum class JchuScanFormat {
    QrCode,
    Aztec,
    DataMatrix,
    Pdf417,
    Ean8,
    Ean13,
    UpcA,
    UpcE,
    Code39,
    Code93,
    Code128,
    Itf,
    ;

    companion object {
        /** QR codes only. */
        val Qr: Set<JchuScanFormat> = setOf(QrCode)

        /** Barcodes of shop products. */
        val Products: Set<JchuScanFormat> = setOf(Ean8, Ean13, UpcA, UpcE)

        /** Every one-dimensional barcode. */
        val Barcodes: Set<JchuScanFormat> = Products + setOf(Code39, Code93, Code128, Itf)

        /** Everything. */
        val All: Set<JchuScanFormat> = entries.toSet()
    }
}

/** A code read by the camera. */
@Immutable
data class JchuScanResult(val value: String, val format: JchuScanFormat)
