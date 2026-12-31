package com.jeluchu.jchucomponents.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIPasteboard
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberJchuSystemActions(): JchuSystemActions = remember { JchuSystemActions() }

/** Use it on the main thread. */
fun JchuSystemActions(): JchuSystemActions = IosSystemActions

@OptIn(ExperimentalForeignApi::class)
private object IosSystemActions : JchuSystemActions {
    override fun openUrl(url: String): Boolean {
        val target = NSURL.URLWithString(url) ?: return false
        UIApplication.sharedApplication.openURL(target, options = emptyMap<Any?, Any>(), completionHandler = null)
        return true
    }

    override fun sendEmail(address: String, subject: String, body: String): Boolean =
        openUrl(mailAddress(address, subject, body))

    override fun dial(phoneNumber: String): Boolean =
        openUrl("tel:" + phoneNumber.filter { it.isDigit() || it in "+*#" }.replace("#", "%23"))

    override fun shareText(text: String, title: String?): Boolean = share(listOf(text))

    override fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        text: String?,
        title: String?
    ): Boolean {
        val file = temporaryFile(bytes, fileName) ?: return false
        return share(listOfNotNull(file, text))
    }

    override fun saveFile(bytes: ByteArray, fileName: String, mimeType: String): Boolean {
        val presenter = topViewController() ?: return false
        val file = temporaryFile(bytes, fileName) ?: return false
        val picker = UIDocumentPickerViewController(forExportingURLs = listOf(file), asCopy = true)
        presenter.presentViewController(picker, animated = true, completion = null)
        return true
    }

    override fun copyToClipboard(text: String): Boolean {
        UIPasteboard.generalPasteboard.string = text
        return true
    }

    override fun openAppSettings(): Boolean = openUrl(UIApplicationOpenSettingsURLString)

    override fun openNotificationSettings(): Boolean = openUrl(UIApplicationOpenNotificationSettingsURLString)

    override fun openStorePage(appStoreId: String?): Boolean =
        appStoreId != null && openUrl("https://apps.apple.com/app/id$appStoreId?action=write-review")

    private fun temporaryFile(bytes: ByteArray, fileName: String): NSURL? {
        if (bytes.isEmpty()) return null
        val file = NSURL.fileURLWithPath(NSTemporaryDirectory() + safeFileName(fileName))
        val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.convert()) }
        return file.takeIf { data.writeToURL(it, atomically = true) }
    }

    private fun share(items: List<Any>): Boolean {
        val presenter = topViewController() ?: return false
        val sheet = UIActivityViewController(activityItems = items, applicationActivities = null)
        // The iPad shows it as a popover, which crashes without a place to point at.
        val popover = (sheet as UIViewController).popoverPresentationController
        popover?.sourceView = presenter.view
        popover?.sourceRect = CGRectMake(0.0, 0.0, 1.0, 1.0)
        presenter.presentViewController(sheet, animated = true, completion = null)
        return true
    }

    private fun topViewController(): UIViewController? {
        val scenes = UIApplication.sharedApplication.connectedScenes.filterIsInstance<UIWindowScene>()
        val scene = scenes.firstOrNull { it.activationState == UISceneActivationStateForegroundActive } ?: scenes.firstOrNull()
        var controller = scene?.keyWindow?.rootViewController ?: return null
        while (true) controller = controller.presentedViewController ?: return controller
    }
}
