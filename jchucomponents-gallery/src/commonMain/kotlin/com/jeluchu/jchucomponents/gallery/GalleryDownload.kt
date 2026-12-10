package com.jeluchu.jchucomponents.gallery

import com.jeluchu.jchucomponents.network.http.HttpClientConfiguration
import com.jeluchu.jchucomponents.network.http.createHttpClient
import io.ktor.client.request.headers
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.utils.io.readAvailable

/**
 * Streams the file of [url] into the sink that [open] creates for its extension.
 * Fails if the server answers with a web page, as hotlink protections do.
 */
internal suspend fun downloadMedia(
    url: String,
    fallbackExtension: String,
    open: (extension: String) -> MediaSink,
) {
    val client = createHttpClient(HttpClientConfiguration(enableCache = false, expectSuccess = true))
    try {
        client.prepareGet(url) {
            headers {
                remove(HttpHeaders.Accept)
                remove(HttpHeaders.ContentType)
            }
        }.execute { response ->
            val type = response.contentType()
            check(type?.match(ContentType.Text.Html) != true) { "The server did not return a media file." }
            val extension = mediaExtensionOf(url)
                ?: type?.contentSubtype?.lowercase()?.replace("jpeg", "jpg")?.replace("quicktime", "mov")
                ?: fallbackExtension
            val sink = open(extension)
            try {
                val channel = response.bodyAsChannel()
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = channel.readAvailable(buffer)
                    if (read < 0) break
                    if (read > 0) sink.write(buffer, read)
                }
            } finally {
                sink.close()
            }
        }
    } finally {
        client.close()
    }
}

internal interface MediaSink {
    fun write(bytes: ByteArray, length: Int)

    fun close()
}

internal val JchuGalleryItem.fallbackExtension: String
    get() = if (type == JchuGalleryItemType.Video) "mp4" else "jpg"
