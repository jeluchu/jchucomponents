package com.jeluchu.jchucomponents.media

/**
 * Best guess, from the file extension of [url], of whether this platform can play it. Meant to decide between playing it here
 * or offering to open it elsewhere; the player itself reports a real [JchuMediaPlayer.error] when it cannot.
 *
 * Android (Media3) plays MP4, MKV, WebM, 3GP, TS, MP3, AAC, M4A, OGG, Opus, FLAC, WAV, AMR and MIDI, plus HLS (`.m3u8`),
 * DASH (`.mpd`) and Smooth Streaming (`.ism`). iOS (AVPlayer) plays MP4, M4V, MOV, MP3, AAC, M4A, WAV, AIFF, CAF and FLAC, plus
 * HLS, but not MKV, WebM, OGG, Opus, AVI or WMV. A URL without a recognisable extension (most streams) is assumed playable.
 */
fun isMediaFormatLikelySupported(url: String): Boolean {
    val extension =
        url
            .substringBefore('#')
            .substringBefore('?')
            .substringAfterLast('/')
            .substringAfterLast('.', missingDelimiterValue = "")
            .lowercase()
    return extension.isEmpty() || extension !in unsupportedExtensions
}

internal val commonUnsupportedExtensions = setOf("avi", "wmv", "asf", "flv", "rm", "rmvb", "swf", "divx", "xvid", "vob")

internal expect val unsupportedExtensions: Set<String>
