package com.jeluchu.jchucomponents.qrui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
internal actual fun ScannerCamera(
    formats: Set<JchuScanFormat>,
    torchOn: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onDetected: (List<ScanDetection>) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnDetected by rememberUpdatedState(onDetected)
    val currentOnError by rememberUpdatedState(onError)
    val currentOnTorchAvailable by rememberUpdatedState(onTorchAvailable)
    val controller = remember { LifecycleCameraController(context) }
    var ready by remember { mutableStateOf(false) }

    DisposableEffect(controller, lifecycleOwner) {
        controller.bindToLifecycle(lifecycleOwner)
        val initialization = controller.initializationFuture
        initialization.addListener(
            {
                runCatching { initialization.get() }
                    .onSuccess {
                        ready = true
                        currentOnTorchAvailable(controller.cameraInfo?.hasFlashUnit() == true)
                    }
                    .onFailure { currentOnError(it.message.orEmpty()) }
            },
            ContextCompat.getMainExecutor(context),
        )
        onDispose { controller.unbind() }
    }

    DisposableEffect(controller, formats) {
        val wanted = formats.map { it.toMlKit() }
        val options = BarcodeScannerOptions.Builder()
        if (wanted.isNotEmpty()) options.setBarcodeFormats(wanted.first(), *wanted.drop(1).toIntArray())
        val scanner = BarcodeScanning.getClient(options.build())
        val executor = ContextCompat.getMainExecutor(context)
        controller.setImageAnalysisAnalyzer(
            executor,
            MlKitAnalyzer(listOf(scanner), ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED, executor) { frame ->
                val detections = frame.getValue(scanner).orEmpty().mapNotNull { it.toDetection() }
                if (detections.isNotEmpty()) currentOnDetected(detections)
            },
        )
        onDispose {
            controller.clearImageAnalysisAnalyzer()
            scanner.close()
        }
    }

    LaunchedEffect(torchOn, ready) {
        if (ready) controller.enableTorch(torchOn)
    }

    AndroidView(
        factory = {
            PreviewView(it).apply {
                // A TextureView, so it follows the transitions of the navigation.
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                this.controller = controller
            }
        },
        modifier = modifier,
    )
}

private fun Barcode.toDetection(): ScanDetection? {
    val value = rawValue ?: return null
    val format = JchuScanFormat.entries.firstOrNull { it.toMlKit() == format } ?: return null
    val box = boundingBox ?: return null
    return ScanDetection(JchuScanResult(value, format), Offset(box.exactCenterX(), box.exactCenterY()))
}

private fun JchuScanFormat.toMlKit(): Int = when (this) {
    JchuScanFormat.QrCode -> Barcode.FORMAT_QR_CODE
    JchuScanFormat.Aztec -> Barcode.FORMAT_AZTEC
    JchuScanFormat.DataMatrix -> Barcode.FORMAT_DATA_MATRIX
    JchuScanFormat.Pdf417 -> Barcode.FORMAT_PDF417
    JchuScanFormat.Ean8 -> Barcode.FORMAT_EAN_8
    JchuScanFormat.Ean13 -> Barcode.FORMAT_EAN_13
    JchuScanFormat.UpcA -> Barcode.FORMAT_UPC_A
    JchuScanFormat.UpcE -> Barcode.FORMAT_UPC_E
    JchuScanFormat.Code39 -> Barcode.FORMAT_CODE_39
    JchuScanFormat.Code93 -> Barcode.FORMAT_CODE_93
    JchuScanFormat.Code128 -> Barcode.FORMAT_CODE_128
    JchuScanFormat.Itf -> Barcode.FORMAT_ITF
}

@Composable
internal actual fun rememberCameraAccess(): CameraAccess {
    val context = LocalContext.current
    var permission by remember {
        mutableStateOf(if (context.hasCamera()) JchuCameraPermission.Granted else JchuCameraPermission.Unknown)
    }
    val activity = LocalActivity.current
    var canAskAgain by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = if (granted) JchuCameraPermission.Granted else JchuCameraPermission.Denied
        canAskAgain = !granted && activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (context.hasCamera()) permission = JchuCameraPermission.Granted
    }
    return CameraAccess(
        permission = permission,
        canAskAgain = canAskAgain,
        request = { launcher.launch(Manifest.permission.CAMERA) },
        openSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
    )
}

private fun Context.hasCamera(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
