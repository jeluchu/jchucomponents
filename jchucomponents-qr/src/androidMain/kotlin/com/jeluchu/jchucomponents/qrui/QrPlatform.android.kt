package com.jeluchu.jchucomponents.qrui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal actual fun rememberQrActions(): QrActions {
    val context = LocalContext.current
    return remember(context) { AndroidQrActions(context) }
}

private class AndroidQrActions(private val context: Context) : QrActions {
    override suspend fun share(png: ByteArray, content: String) {
        val file = withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "jchu-qr").apply { mkdirs() }
            File(directory, "qr.png").apply { writeBytes(png) }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.jchucomponents.qr.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, content)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, null)
        if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    override suspend fun copy(content: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(null, content))
    }
}
