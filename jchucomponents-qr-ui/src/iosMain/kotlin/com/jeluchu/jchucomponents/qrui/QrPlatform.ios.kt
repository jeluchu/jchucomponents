package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import platform.UIKit.UIPasteboard
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

@Composable
internal actual fun rememberQrActions(): QrActions = remember { IosQrActions() }

private class IosQrActions : QrActions {
    override suspend fun share(png: ByteArray, content: String) {
        val file = NSURL.fileURLWithPath("${NSTemporaryDirectory()}jchu-qr.png")
        val data = png.usePinned { NSData.create(bytes = it.addressOf(0), length = png.size.convert()) }
        if (!data.writeToURL(file, atomically = true)) return

        var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
        while (true) presenter = presenter.presentedViewController ?: break
        val controller = UIActivityViewController(activityItems = listOf(file, content), applicationActivities = null)
        val popover = (controller as UIViewController).popoverPresentationController
        popover?.sourceView = presenter.view
        popover?.sourceRect = CGRectMake(0.0, 0.0, 1.0, 1.0)
        presenter.presentViewController(controller, animated = true, completion = null)
    }

    override suspend fun copy(content: String) {
        UIPasteboard.generalPasteboard.string = content
    }
}
