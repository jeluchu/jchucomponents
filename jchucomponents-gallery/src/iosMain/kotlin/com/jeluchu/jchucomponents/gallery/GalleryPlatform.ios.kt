package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSBundle
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetCreationRequest
import platform.Photos.PHAssetResourceTypePhoto
import platform.Photos.PHAssetResourceTypeVideo
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIActivityTypeSaveToCameraRoll
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fwrite

@Composable
internal actual fun rememberGalleryExporter(): GalleryExporter = remember { IosGalleryExporter() }

@Composable
internal actual fun GalleryBackHandler(onBack: () -> Unit) =
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = onBack,
    )

private class IosGalleryExporter : GalleryExporter {
    // Writing to Photos without this Info.plist key terminates the app.
    override val canSave: Boolean =
        NSBundle.mainBundle.objectForInfoDictionaryKey("NSPhotoLibraryAddUsageDescription") != null

    override suspend fun share(item: JchuGalleryItem, text: String?) {
        val url = download(item)
        val presenter = checkNotNull(topViewController()) { "There is no screen to share from." }
        val controller = UIActivityViewController(activityItems = listOfNotNull(url, text), applicationActivities = null)
        if (!canSave) controller.excludedActivityTypes = listOf(UIActivityTypeSaveToCameraRoll)
        val popover = (controller as UIViewController).popoverPresentationController
        popover?.sourceView = presenter.view
        popover?.sourceRect = CGRectMake(0.0, 0.0, 1.0, 1.0)
        presenter.presentViewController(controller, animated = true, completion = null)
    }

    override suspend fun save(item: JchuGalleryItem) {
        check(canSave) { "NSPhotoLibraryAddUsageDescription is missing in Info.plist." }
        val url = download(item)

        val authorized = CompletableDeferred<Boolean>()
        PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelAddOnly) { status ->
            authorized.complete(status == PHAuthorizationStatusAuthorized || status == PHAuthorizationStatusLimited)
        }
        check(authorized.await()) { "No permission to add to Photos." }

        val saved = CompletableDeferred<Boolean>()
        PHPhotoLibrary.sharedPhotoLibrary().performChanges(
            changeBlock = {
                val type = if (item.type == JchuGalleryItemType.Video) {
                    PHAssetResourceTypeVideo
                } else {
                    PHAssetResourceTypePhoto
                }
                PHAssetCreationRequest.creationRequestForAsset().addResourceWithType(type, fileURL = url, options = null)
            },
            completionHandler = { success, _ -> saved.complete(success) },
        )
        check(saved.await()) { "Photos rejected the file." }
    }

    private suspend fun download(item: JchuGalleryItem): NSURL = withContext(Dispatchers.IO) {
        var path = ""
        downloadMedia(item.url, item.fallbackExtension) { extension ->
            path = "${NSTemporaryDirectory()}jchu-gallery-${NSUUID().UUIDString}.$extension"
            val file = checkNotNull(fopen(path, "wb")) { "Could not create the temporary file." }
            object : MediaSink {
                override fun write(bytes: ByteArray, length: Int) {
                    val written = bytes.usePinned { fwrite(it.addressOf(0), 1.convert(), length.convert(), file) }
                    check(written.toLong() == length.toLong()) { "Could not write the temporary file." }
                }

                override fun close() {
                    fclose(file)
                }
            }
        }
        NSURL.fileURLWithPath(path)
    }
}

private fun topViewController(): UIViewController? {
    var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) {
        presenter = presenter.presentedViewController ?: return presenter
    }
}
