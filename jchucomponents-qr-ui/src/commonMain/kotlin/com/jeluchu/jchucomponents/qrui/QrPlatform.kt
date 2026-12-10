package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable

internal interface QrActions {
    /** Shares the image of the code together with its content. */
    suspend fun share(png: ByteArray, content: String)

    suspend fun copy(content: String)
}

@Composable
internal expect fun rememberQrActions(): QrActions
