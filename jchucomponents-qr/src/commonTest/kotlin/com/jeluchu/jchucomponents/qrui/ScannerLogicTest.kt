package com.jeluchu.jchucomponents.qrui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class ScannerLogicTest {
    private val code = JchuScanResult("https://jeluchu.com", JchuScanFormat.QrCode)
    private val area = Rect(100f, 100f, 300f, 300f)

    private fun seen(center: Offset = Offset(200f, 200f)) = listOf(ScanDetection(code, center))

    @Test
    fun acceptsOnlyWantedFormatsInsideTheArea() {
        val filter = ScanFilter()
        assertNull(filter.accept(seen(Offset(50f, 200f)), JchuScanFormat.Qr, area))
        assertNull(filter.accept(seen(), JchuScanFormat.Products, area))
        assertEquals(code, filter.accept(seen(), JchuScanFormat.Qr, area))
    }

    @Test
    fun acceptsAnywhereWithoutArea() {
        assertEquals(code, ScanFilter().accept(seen(Offset(0f, 0f)), JchuScanFormat.Qr, null))
    }

    @Test
    fun doesNotRepeatACodeThatStaysInView() {
        val time = TestTimeSource()
        val filter = ScanFilter(time)
        assertEquals(code, filter.accept(seen(), JchuScanFormat.Qr, area))
        repeat(5) {
            time += 1.seconds
            assertNull(filter.accept(seen(), JchuScanFormat.Qr, area))
        }
        time += 3.seconds
        assertEquals(code, filter.accept(seen(), JchuScanFormat.Qr, area))
    }

    @Test
    fun givesUpcABack() {
        val ean = JchuScanResult("0036000291452", JchuScanFormat.Ean13)
        assertEquals(JchuScanResult("036000291452", JchuScanFormat.UpcA), upcAOrSelf(ean, JchuScanFormat.Products))
        assertEquals(ean, upcAOrSelf(ean, setOf(JchuScanFormat.Ean13)))
    }

    @Test
    fun areaIsCenteredAndShrinksOnShortScreens() {
        assertEquals(Rect(140f, 260f, 860f, 980f), scanAreaRect(Size(1000f, 2000f), JchuScanArea(verticalBias = 0.31f), 900f))
        val landscape = scanAreaRect(Size(2000f, 1000f), JchuScanArea.Square, 900f)
        assertEquals(600f, landscape.height)
        assertEquals(600f, landscape.width)
    }

    @Test
    fun barcodesGetAWideArea() {
        assertEquals(JchuScanArea.Barcode, JchuScanArea.of(JchuScanFormat.Products))
        assertEquals(JchuScanArea.Square, JchuScanArea.of(JchuScanFormat.All))
    }

    @Test
    fun torchStaysOffWithoutFlash() {
        val state = JchuScannerState()
        state.toggleTorch()
        assertEquals(false, state.isTorchOn)
        state.hasTorch = true
        state.toggleTorch()
        assertEquals(true, state.isTorchOn)
    }
}
