package com.jeluchu.jchucomponents.ui.platform

import androidx.compose.runtime.Composable

/**
 * What an app asks the system to do outside its own screens. Every function returns false when the device could not do
 * it, such as sending an email where there is no mail app, and none of them throws.
 *
 * In a composable use [rememberJchuSystemActions]; elsewhere, `JchuSystemActions(context)` on Android and
 * `JchuSystemActions()` on the other platforms.
 */
interface JchuSystemActions {
    /** Opens [url] in the app that handles it, usually the browser. */
    fun openUrl(url: String): Boolean

    /** Opens the mail app with a draft for [address]. */
    fun sendEmail(address: String, subject: String = "", body: String = ""): Boolean

    /** Opens the phone app with [phoneNumber] ready to be called. */
    fun dial(phoneNumber: String): Boolean

    /** Opens the share sheet with [text]. [title] heads it on Android. Not available on desktop. */
    fun shareText(text: String, title: String? = null): Boolean

    /**
     * Opens the share sheet with a file made of [bytes], and [text] next to it when there is one. [title] heads the
     * sheet on Android. Not available on desktop and web.
     */
    fun shareFile(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        text: String? = null,
        title: String? = null
    ): Boolean

    /**
     * Lets the user keep a file made of [bytes]: they choose where, except on the web, where it goes to the downloads. It
     * needs no permission. True means that the choice was offered, as the user can still cancel it.
     */
    fun saveFile(bytes: ByteArray, fileName: String, mimeType: String): Boolean

    fun copyToClipboard(text: String): Boolean

    /** Opens the page of this app in the settings of the device. Android and iOS only. */
    fun openAppSettings(): Boolean

    /** Opens the notification settings of this app. Android and iOS only. */
    fun openNotificationSettings(): Boolean

    /**
     * Opens the page of this app in the store. iOS needs [appStoreId], the number in its App Store address, and opens
     * the review form. Android and iOS only.
     */
    fun openStorePage(appStoreId: String? = null): Boolean
}

@Composable
expect fun rememberJchuSystemActions(): JchuSystemActions

/** Percent-encodes [value] for a query, spaces included: mail apps draw a `+` as it is. */
internal fun encodeQuery(value: String): String =
    buildString {
        value.encodeToByteArray().forEach { byte ->
            val char = (byte.toInt() and 0xFF).toChar()
            if (char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char in "-._~") {
                append(char)
            } else {
                append('%').append((byte.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
            }
        }
    }

internal fun mailAddress(address: String, subject: String, body: String): String {
    val fields = listOf("subject" to subject, "body" to body).filter { it.second.isNotEmpty() }
    val query = fields.joinToString("&") { (key, value) -> "$key=${encodeQuery(value)}" }
    return "mailto:$address" + if (query.isEmpty()) "" else "?$query"
}

/** The name without folders or characters that a file system could refuse. */
internal fun safeFileName(name: String): String =
    name.replace(Regex("[^\\p{L}\\p{N}._ -]"), "_").trimStart('.').ifBlank { "file" }
