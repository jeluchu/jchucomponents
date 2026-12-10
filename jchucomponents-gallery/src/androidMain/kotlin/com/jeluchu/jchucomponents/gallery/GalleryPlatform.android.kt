package com.jeluchu.jchucomponents.gallery

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@Composable
internal actual fun rememberGalleryExporter(): GalleryExporter {
    val context = LocalContext.current
    return remember(context) { AndroidGalleryExporter(context) }
}

@Composable
internal actual fun GalleryBackHandler(onBack: () -> Unit) = BackHandler(onBack = onBack)

private class AndroidGalleryExporter(private val context: Context) : GalleryExporter {
    // Before Android 10 saving needs a storage permission that the app would have to request.
    override val canSave: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    override suspend fun share(item: JchuGalleryItem, text: String?) {
        val file = download(item)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.jchucomponents.gallery.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeTypeOf(file, item)
            putExtra(Intent.EXTRA_STREAM, uri)
            text?.let { putExtra(Intent.EXTRA_TEXT, it) }
            clipData = ClipData.newRawUri(item.title, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, item.title)
        if (context !is android.app.Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    override suspend fun save(item: JchuGalleryItem) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) error("Saving needs Android 10 or later.")
        insert(download(item), item)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun insert(file: File, item: JchuGalleryItem) = withContext(Dispatchers.IO) {
        val isVideo = item.type == JchuGalleryItemType.Video
        val collection = if (isVideo) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeTypeOf(file, item))
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES,
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = checkNotNull(resolver.insert(collection, values)) { "Could not create the media entry." }
        try {
            checkNotNull(resolver.openOutputStream(uri)).use { output -> file.inputStream().use { it.copyTo(output) } }
            resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
        } catch (cause: Throwable) {
            resolver.delete(uri, null, null)
            throw cause
        }
    }

    private suspend fun download(item: JchuGalleryItem): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "jchu-gallery").apply { mkdirs() }
        val staleBefore = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
        directory.listFiles()?.filter { it.lastModified() < staleBefore }?.forEach(File::delete)

        var file: File? = null
        try {
            downloadMedia(item.url, item.fallbackExtension) { extension ->
                val target = File(directory, "media-${System.currentTimeMillis()}.$extension").also { file = it }
                val output = FileOutputStream(target)
                object : MediaSink {
                    override fun write(bytes: ByteArray, length: Int) = output.write(bytes, 0, length)
                    override fun close() = output.close()
                }
            }
        } catch (cause: Throwable) {
            file?.delete()
            throw cause
        }
        checkNotNull(file)
    }

    private fun mimeTypeOf(file: File, item: JchuGalleryItem): String =
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension)
            ?: if (item.type == JchuGalleryItemType.Video) "video/mp4" else "image/jpeg"
}
