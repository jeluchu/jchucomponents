package com.jeluchu.jchucomponents.ui.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import java.io.File
import kotlin.concurrent.thread

/**
 * Has no screen of its own: it asks where to save the file and writes it there. Being an activity, the answer arrives even
 * if the one that asked was recreated, or the system closed the app, while the user was choosing.
 */
class JchuSaveFileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val picker =
            Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(intent.type)
                .putExtra(Intent.EXTRA_TITLE, intent.getStringExtra(EXTRA_NAME))
        if (runCatching { startActivityForResult(picker, 0) }.isFailure) {
            source()?.delete()
            finish()
        }
    }

    @Deprecated("The replacement needs androidx.activity, which this activity does without.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val target = data?.data?.takeIf { resultCode == RESULT_OK }
        val source = source()
        val app = applicationContext
        thread {
            if (target != null && source != null) app.write(source, target)
            source?.delete()
        }
        finish()
    }

    private fun source(): File? = intent.getStringExtra(EXTRA_FILE)?.let(::File)

    internal companion object {
        private const val EXTRA_FILE = "file"
        private const val EXTRA_NAME = "name"

        fun intent(context: Context, file: File, name: String, mimeType: String): Intent =
            Intent(context, JchuSaveFileActivity::class.java)
                .setType(mimeType)
                .putExtra(EXTRA_FILE, file.path)
                .putExtra(EXTRA_NAME, name)
    }
}

/** The document already exists, empty, so a failure has to take it away. */
private fun Context.write(source: File, target: Uri) {
    runCatching {
        checkNotNull(contentResolver.openOutputStream(target)).use { output -> source.inputStream().use { it.copyTo(output) } }
    }.onFailure {
        runCatching { DocumentsContract.deleteDocument(contentResolver, target) }
    }
}
