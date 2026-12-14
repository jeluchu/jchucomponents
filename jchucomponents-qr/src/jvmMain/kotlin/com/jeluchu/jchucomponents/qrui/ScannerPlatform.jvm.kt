package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

// Desktop has no scanner: it reports the camera as not available.

@Composable
internal actual fun ScannerCamera(
    formats: Set<JchuScanFormat>,
    torchOn: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onDetected: (List<ScanDetection>) -> Unit,
    modifier: Modifier,
) {
    LaunchedEffect(Unit) { onError("Camera unavailable") }
}

@Composable
internal actual fun rememberCameraAccess(): CameraAccess =
    CameraAccess(JchuCameraPermission.Granted, canAskAgain = false, request = {}, openSettings = {})
