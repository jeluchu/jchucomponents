package com.jeluchu.jchucomponents.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI

@Composable
actual fun rememberJchuSystemActions(): JchuSystemActions = remember { JchuSystemActions() }

fun JchuSystemActions(): JchuSystemActions = DesktopSystemActions

/** A desktop has no share sheet, app settings or store page to open. */
private object DesktopSystemActions : JchuSystemActions {
    override fun openUrl(url: String): Boolean = runCatching { Desktop.getDesktop().browse(URI(url)) }.isSuccess

    override fun sendEmail(address: String, subject: String, body: String): Boolean =
        runCatching { Desktop.getDesktop().mail(URI(mailAddress(address, subject, body))) }.isSuccess

    override fun dial(phoneNumber: String): Boolean = false

    override fun shareText(text: String, title: String?): Boolean = false

    override fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        text: String?,
        title: String?
    ): Boolean = false

    override fun saveFile(bytes: ByteArray, fileName: String, mimeType: String): Boolean =
        runCatching {
            val dialog = FileDialog(null as Frame?, "", FileDialog.SAVE)
            dialog.file = safeFileName(fileName)
            dialog.isVisible = true
            dialog.files.firstOrNull()?.writeBytes(bytes)
        }.isSuccess

    override fun copyToClipboard(text: String): Boolean =
        runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null) }.isSuccess

    override fun openAppSettings(): Boolean = false

    override fun openNotificationSettings(): Boolean = false

    override fun openStorePage(appStoreId: String?): Boolean = false
}
