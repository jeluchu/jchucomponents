@file:OptIn(BetaInteropApi::class)

package com.jeluchu.jchucomponents.qrui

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
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.readValue
import kotlinx.cinterop.useContents
import platform.AVFoundation.*
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.UIScreen
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

@Composable
internal actual fun ScannerCamera(
    formats: Set<JchuScanFormat>,
    torchOn: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onDetected: (List<ScanDetection>) -> Unit,
    modifier: Modifier,
) {
    val currentOnDetected by rememberUpdatedState(onDetected)
    val currentOnError by rememberUpdatedState(onError)
    val camera = remember { ScannerSession { currentOnDetected(it) } }

    DisposableEffect(camera) {
        val failure = camera.start()
        if (failure != null) currentOnError(failure)
        onTorchAvailable(camera.hasTorch)
        onDispose { camera.stop() }
    }
    LaunchedEffect(camera, formats) { camera.read(formats) }
    LaunchedEffect(camera, torchOn) { camera.torch(torchOn) }

    UIKitView(
        factory = { camera.view },
        modifier = modifier,
        properties = UIKitInteropProperties(isInteractive = false, isNativeAccessibilityEnabled = false),
    )
}

private class PreviewContainer(private val preview: AVCaptureVideoPreviewLayer) : UIView(frame = CGRectZero.readValue()) {
    init {
        layer.addSublayer(preview)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        preview.frame = bounds
    }
}

private class ScannerSession(
    private val onDetected: (List<ScanDetection>) -> Unit,
) : NSObject(), AVCaptureMetadataOutputObjectsDelegateProtocol {
    private val session = AVCaptureSession()
    private val queue = dispatch_queue_create("com.jeluchu.jchucomponents.scanner", null)
    private val output = AVCaptureMetadataOutput()
    private val device = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo)
    private val preview = AVCaptureVideoPreviewLayer(session = session)
    private var formats: Set<JchuScanFormat> = emptySet()

    val view: UIView = PreviewContainer(preview)
    val hasTorch: Boolean get() = device?.hasTorch == true

    /** Returns why it could not start, if it could not. */
    fun start(): String? {
        val input = device?.let { AVCaptureDeviceInput.deviceInputWithDevice(it, null) }
        if (input == null || !session.canAddInput(input) || !session.canAddOutput(output)) return "Camera unavailable"
        session.addInput(input)
        session.addOutput(output)
        output.setMetadataObjectsDelegate(this, dispatch_get_main_queue())
        preview.videoGravity = AVLayerVideoGravityResizeAspectFill
        dispatch_async(queue) { session.startRunning() }
        return null
    }

    fun read(formats: Set<JchuScanFormat>) {
        this.formats = formats
        val available = output.availableMetadataObjectTypes
        // UPC-A has no type of its own: it arrives as EAN-13.
        val wanted = formats.flatMap { if (it == JchuScanFormat.UpcA) listOf(AVMetadataObjectTypeEAN13Code) else listOf(it.toAv()) }
        output.metadataObjectTypes = wanted.distinct().filter { it in available }
    }

    fun torch(on: Boolean) {
        val camera = device?.takeIf { it.hasTorch } ?: return
        if (camera.lockForConfiguration(null)) {
            camera.torchMode = if (on) AVCaptureTorchModeOn else AVCaptureTorchModeOff
            camera.unlockForConfiguration()
        }
    }

    fun stop() {
        torch(false)
        output.setMetadataObjectsDelegate(null, null)
        dispatch_async(queue) { session.stopRunning() }
    }

    override fun captureOutput(
        output: AVCaptureOutput,
        didOutputMetadataObjects: List<*>,
        fromConnection: AVCaptureConnection,
    ) {
        // Compose works in pixels and UIKit in points.
        val scale = UIScreen.mainScreen.scale
        val detections = didOutputMetadataObjects.mapNotNull { seen ->
            val code = preview.transformedMetadataObjectForMetadataObject(seen as AVMetadataObject)
                as? AVMetadataMachineReadableCodeObject ?: return@mapNotNull null
            val value = code.stringValue ?: return@mapNotNull null
            val format = JchuScanFormat.entries.firstOrNull { it != JchuScanFormat.UpcA && it.toAv() == code.type }
                ?: return@mapNotNull null
            val center = code.bounds.useContents {
                Offset(((origin.x + size.width / 2) * scale).toFloat(), ((origin.y + size.height / 2) * scale).toFloat())
            }
            ScanDetection(upcAOrSelf(JchuScanResult(value, format), formats), center)
        }
        if (detections.isNotEmpty()) onDetected(detections)
    }
}

private fun JchuScanFormat.toAv(): String? = when (this) {
    JchuScanFormat.QrCode -> AVMetadataObjectTypeQRCode
    JchuScanFormat.Aztec -> AVMetadataObjectTypeAztecCode
    JchuScanFormat.DataMatrix -> AVMetadataObjectTypeDataMatrixCode
    JchuScanFormat.Pdf417 -> AVMetadataObjectTypePDF417Code
    JchuScanFormat.Ean8 -> AVMetadataObjectTypeEAN8Code
    JchuScanFormat.Ean13 -> AVMetadataObjectTypeEAN13Code
    JchuScanFormat.UpcE -> AVMetadataObjectTypeUPCECode
    JchuScanFormat.Code39 -> AVMetadataObjectTypeCode39Code
    JchuScanFormat.Code93 -> AVMetadataObjectTypeCode93Code
    JchuScanFormat.Code128 -> AVMetadataObjectTypeCode128Code
    JchuScanFormat.Itf -> AVMetadataObjectTypeInterleaved2of5Code
    JchuScanFormat.UpcA -> null
}

@Composable
internal actual fun rememberCameraAccess(): CameraAccess {
    var permission by remember { mutableStateOf(currentPermission()) }
    DisposableEffect(Unit) {
        val center = NSNotificationCenter.defaultCenter
        val observer = center.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ -> permission = currentPermission() }
        onDispose { center.removeObserver(observer) }
    }
    return CameraAccess(
        permission = permission,
        // iOS only asks once.
        canAskAgain = false,
        request = {
            AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { _ ->
                dispatch_async(dispatch_get_main_queue()) { permission = currentPermission() }
            }
        },
        openSettings = {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
                UIApplication.sharedApplication.openURL(it, emptyMap<Any?, Any>(), null)
            }
        },
    )
}

private fun currentPermission(): JchuCameraPermission =
    when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
        AVAuthorizationStatusAuthorized -> JchuCameraPermission.Granted
        AVAuthorizationStatusNotDetermined -> JchuCameraPermission.Unknown
        else -> JchuCameraPermission.Denied
    }
