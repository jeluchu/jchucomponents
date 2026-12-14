package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The camera preview, reporting the codes of every frame. */
@Composable
internal expect fun ScannerCamera(
    formats: Set<JchuScanFormat>,
    torchOn: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onDetected: (List<ScanDetection>) -> Unit,
    modifier: Modifier,
)

internal class CameraAccess(
    val permission: JchuCameraPermission,
    val canAskAgain: Boolean,
    val request: () -> Unit,
    val openSettings: () -> Unit,
)

/** The camera permission, read again when the app comes back from the settings. */
@Composable
internal expect fun rememberCameraAccess(): CameraAccess
