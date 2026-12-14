package com.jeluchu.jchucomponents.qrui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * The camera reading codes, with nothing on top: draw your own design in [overlay]. Use [JchuScannerScreen]
 * for a ready-made one. It asks for the camera permission when shown.
 *
 * The app must declare `NSCameraUsageDescription` in its `Info.plist`; Android needs nothing.
 *
 * @param onScanned A code was read.
 * @param scanArea Where codes are accepted.
 * @param restrictToArea Turn it off to accept codes anywhere on the screen.
 * @param continuous Keeps reading after a result; otherwise it pauses until [JchuScannerState.resume].
 * @param hapticFeedback Vibrates on each result.
 * @param permissionDenied Shown instead of the camera; `onAllow` asks again, or opens the settings when the
 * system no longer asks.
 * @param overlay Drawn over the camera; receives [scanArea] in pixels.
 */
@Composable
fun JchuScanner(
    onScanned: (JchuScanResult) -> Unit,
    modifier: Modifier = Modifier,
    state: JchuScannerState = rememberJchuScannerState(),
    formats: Set<JchuScanFormat> = JchuScanFormat.Qr,
    scanArea: JchuScanArea = JchuScanArea.of(formats),
    restrictToArea: Boolean = true,
    continuous: Boolean = false,
    hapticFeedback: Boolean = true,
    permissionDenied: @Composable BoxScope.(canAskAgain: Boolean, onAllow: () -> Unit) -> Unit = { _, _ -> },
    overlay: @Composable BoxScope.(area: Rect) -> Unit = {},
) {
    val access = rememberCameraAccess()
    val haptics = LocalHapticFeedback.current
    val currentOnScanned by rememberUpdatedState(onScanned)
    val filter = remember { ScanFilter() }

    LaunchedEffect(access.permission) {
        state.permission = access.permission
        if (access.permission == JchuCameraPermission.Unknown) access.request()
    }
    // A resume asked for by the app reads the same code again.
    LaunchedEffect(state.resumeCount) { filter.reset() }

    BoxWithConstraints(modifier = modifier.background(Color.Black)) {
        val container = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val area = scanAreaRect(container, scanArea, with(LocalDensity.current) { scanArea.maxWidth.toPx() })
        val currentArea by rememberUpdatedState(area.takeIf { restrictToArea })
        val currentFormats by rememberUpdatedState(formats)
        val currentContinuous by rememberUpdatedState(continuous)

        when (access.permission) {
            JchuCameraPermission.Granted -> ScannerCamera(
                formats = formats,
                torchOn = state.isTorchOn,
                onTorchAvailable = { state.hasTorch = it },
                onError = { state.error = it },
                onDetected = { detections ->
                    if (!state.isPaused) {
                        filter.accept(detections, currentFormats, currentArea)?.let { result ->
                            if (!currentContinuous) state.pause()
                            state.lastResult = result
                            if (hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnScanned(result)
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            JchuCameraPermission.Denied -> Box(Modifier.fillMaxSize()) {
                permissionDenied(access.canAskAgain, if (access.canAskAgain) access.request else access.openSettings)
            }
            JchuCameraPermission.Unknown -> Unit
        }
        overlay(area)
    }
}
