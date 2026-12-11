package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

@Composable
internal actual fun rememberQrActions(): QrActions = remember { JvmQrActions() }

private class JvmQrActions : QrActions {
    /** Desktops have no share sheet: the image is saved to a temporary file, opened if possible, and the content is copied. */
    override suspend fun share(png: ByteArray, content: String) {
        val file = withContext(Dispatchers.IO) {
            File.createTempFile("jchu-qr", ".png").apply {
                deleteOnExit()
                writeBytes(png)
            }
        }
        copy(content)
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file)
            }
        }
    }

    override suspend fun copy(content: String) {
        runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(content), null) }
    }
}
