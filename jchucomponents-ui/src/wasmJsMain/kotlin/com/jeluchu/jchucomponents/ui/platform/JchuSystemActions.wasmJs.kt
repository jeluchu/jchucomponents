@file:OptIn(ExperimentalWasmJsInterop::class)

package com.jeluchu.jchucomponents.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.io.encoding.Base64

@Composable
actual fun rememberJchuSystemActions(): JchuSystemActions = remember { JchuSystemActions() }

fun JchuSystemActions(): JchuSystemActions = WebSystemActions

/** A page cannot open settings or a store of its own, and only some browsers share. */
private object WebSystemActions : JchuSystemActions {
    override fun openUrl(url: String): Boolean = runCatching { openWindow(url) }.isSuccess

    override fun sendEmail(address: String, subject: String, body: String): Boolean =
        openUrl(mailAddress(address, subject, body))

    override fun dial(phoneNumber: String): Boolean = openUrl("tel:${encodeQuery(phoneNumber)}")

    override fun shareText(text: String, title: String?): Boolean = runCatching { shareInBrowser(text) }.getOrDefault(false)

    override fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        text: String?,
        title: String?
    ): Boolean = false

    override fun saveFile(bytes: ByteArray, fileName: String, mimeType: String): Boolean =
        runCatching { downloadInBrowser(Base64.encode(bytes), safeFileName(fileName), mimeType) }.isSuccess

    override fun copyToClipboard(text: String): Boolean = runCatching { copyInBrowser(text) }.getOrDefault(false)

    override fun openAppSettings(): Boolean = false

    override fun openNotificationSettings(): Boolean = false

    override fun openStorePage(appStoreId: String?): Boolean = false
}

private fun openWindow(url: String): Unit = js("{ window.open(url, '_blank', 'noopener'); }")

private fun shareInBrowser(text: String): Boolean =
    js("{ if (!navigator.share) return false; navigator.share({ text: text }).catch(() => {}); return true; }")

private fun downloadInBrowser(base64: String, name: String, type: String): Unit =
    js(
        """{
        const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
        const url = URL.createObjectURL(new Blob([bytes], { type: type }));
        const link = document.createElement('a');
        link.href = url;
        link.download = name;
        link.click();
        setTimeout(() => URL.revokeObjectURL(url), 60000);
    }"""
    )

private fun copyInBrowser(text: String): Boolean =
    js("{ if (!navigator.clipboard) return false; navigator.clipboard.writeText(text).catch(() => {}); return true; }")
