package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class JchuCameraPermission { Unknown, Granted, Denied }

/** Controls a scanner from outside: torch, pause and what is going on with the camera. */
@Stable
class JchuScannerState {
    var isTorchOn: Boolean by mutableStateOf(false)
        private set

    /** False on devices without a flash; hide the torch button then. */
    var hasTorch: Boolean by mutableStateOf(false)
        internal set

    /** While paused the preview goes on but nothing is read. */
    var isPaused: Boolean by mutableStateOf(false)
        private set

    var permission: JchuCameraPermission by mutableStateOf(JchuCameraPermission.Unknown)
        internal set

    /** Why the camera could not start, such as on a simulator. */
    var error: String? by mutableStateOf(null)
        internal set

    /** The last code read. */
    var lastResult: JchuScanResult? by mutableStateOf(null)
        internal set

    fun toggleTorch() {
        isTorchOn = hasTorch && !isTorchOn
    }

    fun pause() {
        isPaused = true
    }

    internal var resumeCount: Int by mutableStateOf(0)
        private set

    /** Reads again after a result, even the same code. */
    fun resume() {
        resumeCount++
        keepReading()
    }

    /** Reads again, ignoring the last code while it stays in view. */
    internal fun keepReading() {
        lastResult = null
        isPaused = false
    }
}

@Composable
fun rememberJchuScannerState(): JchuScannerState = remember { JchuScannerState() }
