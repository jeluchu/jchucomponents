package com.jeluchu.jchucomponents.ui.platform

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
actual fun rememberJchuSystemActions(): JchuSystemActions {
    val context = LocalContext.current
    return remember(context) { JchuSystemActions(context) }
}

/** The actions for [context], which can be an activity or the application. */
fun JchuSystemActions(context: Context): JchuSystemActions = AndroidSystemActions(context)

/** Declared in the manifest of the library to share files. Its own subclass, so it does not clash with the one of an app. */
class JchuShareFileProvider : FileProvider()

private class AndroidSystemActions(
    private val context: Context
) : JchuSystemActions {
    override fun openUrl(url: String): Boolean = start(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

    override fun sendEmail(address: String, subject: String, body: String): Boolean =
        start(
            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
                .putExtra(Intent.EXTRA_SUBJECT, subject)
                .putExtra(Intent.EXTRA_TEXT, body)
        )

    override fun dial(phoneNumber: String): Boolean =
        start(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phoneNumber, null)))

    override fun shareText(text: String, title: String?): Boolean =
        start(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), title))

    override fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        text: String?,
        title: String?
    ): Boolean {
        val uri =
            runCatching {
                val folder = File(context.cacheDir, SHARE_FOLDER).apply { mkdirs() }
                val file = File(folder, safeFileName(fileName)).apply { writeBytes(bytes) }
                FileProvider.getUriForFile(context, "${context.packageName}.jchucomponents.share.files", file)
            }.getOrNull() ?: return false
        val send =
            Intent(Intent.ACTION_SEND)
                .setType(mimeType)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (text != null) send.putExtra(Intent.EXTRA_TEXT, text)
        // The share sheet reads the preview from here.
        send.clipData = ClipData.newRawUri(null, uri)
        return start(Intent.createChooser(send, title).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    override fun saveFile(bytes: ByteArray, fileName: String, mimeType: String): Boolean {
        val file =
            runCatching {
                val folder = File(context.cacheDir, SAVE_FOLDER).apply { mkdirs() }
                File.createTempFile("save", null, folder).apply { writeBytes(bytes) }
            }.getOrNull() ?: return false
        return start(JchuSaveFileActivity.intent(context, file, safeFileName(fileName), mimeType)).also { if (!it) file.delete() }
    }

    override fun copyToClipboard(text: String): Boolean =
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(null, text))
        }.isSuccess

    override fun openAppSettings(): Boolean =
        start(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))

    override fun openNotificationSettings(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            start(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            )
        } else {
            openAppSettings()
        }

    override fun openStorePage(appStoreId: String?): Boolean =
        openUrl("market://details?id=${context.packageName}") ||
            openUrl("https://play.google.com/store/apps/details?id=${context.packageName}")

    private fun start(intent: Intent): Boolean {
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}

private const val SHARE_FOLDER = "jchu-share"
private const val SAVE_FOLDER = "jchu-save"
