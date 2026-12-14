package com.jeluchu.jchucomponents.qrui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.qr.resources.Res
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_action_allow
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_action_back
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_action_settings
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_action_torch
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_error
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_permission
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_title_barcode
import com.jeluchu.jchucomponents.qr.resources.jchu_scanner_title_qr
import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import org.jetbrains.compose.resources.stringResource

/**
 * Full screen scanner with a back button, a flash button under the scan area, a title over the scan area and an animated frame. Each part
 * can be restyled or replaced; pass `{}` to remove one.
 *
 * It is an ordinary composable: put it in the app's navigation and give the result back from there. For the
 * camera parameters see [JchuScanner].
 *
 * @param title Over the scan area; by default it depends on [formats].
 * @param message Under the title.
 * @param navigation Top start; the back button by default.
 * @param actions Top end, for buttons of the app; empty by default.
 * @param torch Centered under the scan area; the flash button by default, if the device has a flash.
 * @param icon Over the title; the QR or barcode icon of [icons] by default, none when `null`.
 * @param header Over the scan area; icon, title and message by default.
 * @param footer Under the flash button.
 * @param permissionDenied Shown when the camera is not allowed; `onAllow` asks again, or opens the settings when
 * the system no longer asks.
 */
@Composable
fun JchuScannerScreen(
    onScanned: (JchuScanResult) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    state: JchuScannerState = rememberJchuScannerState(),
    formats: Set<JchuScanFormat> = JchuScanFormat.Qr,
    scanArea: JchuScanArea = JchuScanArea.of(formats),
    restrictToArea: Boolean = true,
    continuous: Boolean = false,
    hapticFeedback: Boolean = true,
    title: String? = null,
    message: String? = null,
    style: JchuScannerStyle = JchuScannerStyle(),
    colors: JchuScannerColors = JchuScannerColors(),
    typography: JchuScannerTypography = JchuScannerTypography(),
    icons: JchuScannerIcons = JchuScannerDefaults.icons(),
    navigation: @Composable () -> Unit = {
        JchuScannerButton(icons.back, stringResource(Res.string.jchu_scanner_action_back), onBack, colors = colors)
    },
    actions: @Composable () -> Unit = {},
    torch: @Composable () -> Unit = {
        if (state.hasTorch) JchuScannerTorchButton(state, colors = colors, icons = icons)
    },
    icon: ImageVector? = if (JchuScanFormat.Barcodes.containsAll(formats)) icons.barcode else icons.qr,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: @Composable ColumnScope.() -> Unit = {},
    permissionDenied: (@Composable BoxScope.(canAskAgain: Boolean, onAllow: () -> Unit) -> Unit)? = null,
) {
    val barcode = JchuScanFormat.Barcodes.containsAll(formats)

    // The camera and the scrim are dark whatever the theme of the app says.
    JchuSystemBarsStyle(darkBackground = true)

    JchuScanner(
        onScanned = onScanned,
        modifier = modifier.fillMaxSize(),
        state = state,
        formats = formats,
        scanArea = scanArea,
        restrictToArea = restrictToArea,
        continuous = continuous,
        hapticFeedback = hapticFeedback,
        permissionDenied = { canAskAgain, onAllow ->
            if (permissionDenied != null) {
                permissionDenied(canAskAgain, onAllow)
            } else {
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ScannerText(stringResource(Res.string.jchu_scanner_permission), typography, colors)
                    Button(onClick = onAllow) {
                        Text(
                            stringResource(
                                if (canAskAgain) {
                                    Res.string.jchu_scanner_action_allow
                                } else {
                                    Res.string.jchu_scanner_action_settings
                                },
                            ),
                        )
                    }
                }
            }
        },
    ) { area ->
        val density = LocalDensity.current
        val top = with(density) { area.top.toDp() }
        val bottom = with(density) { area.bottom.toDp() }

        if (state.permission != JchuCameraPermission.Denied) {
            JchuScannerFrame(area = area, style = style, colors = colors, isScanning = !state.isPaused)
        }
        Column(
            modifier = Modifier.fillMaxWidth().height(top).safeDrawingPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (header != null) {
                header()
            } else {
                icon?.let {
                    Icon(it, contentDescription = null, tint = colors.content, modifier = Modifier.size(48.dp))
                }
                Text(
                    text = title ?: stringResource(
                        if (barcode) Res.string.jchu_scanner_title_barcode else Res.string.jchu_scanner_title_qr,
                    ),
                    style = MaterialTheme.typography.headlineSmall.merge(typography.title),
                    color = colors.content,
                    textAlign = TextAlign.Center,
                )
                message?.let { ScannerText(it, typography, colors) }
            }
        }
        Column(
            modifier = Modifier.offset(y = bottom).fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.error != null) ScannerText(stringResource(Res.string.jchu_scanner_error), typography, colors)
            if (state.permission == JchuCameraPermission.Granted) {
                Box(Modifier.padding(top = 32.dp)) { torch() }
            }
            footer()
        }
        Box(Modifier.align(Alignment.TopStart).safeDrawingPadding().padding(16.dp)) { navigation() }
        Box(Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(16.dp)) { actions() }
    }
}

/** The round button of [JchuScannerScreen], for extra actions that should look the same. */
@Composable
fun JchuScannerButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: JchuScannerColors = JchuScannerColors(),
    selected: Boolean = false,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .background(if (selected) colors.torchOnContainer else colors.buttonContainer, CircleShape),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = if (selected) colors.torchOnContent else colors.buttonContent,
        ),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
    }
}

/** Turns the flash on and off. */
@Composable
fun JchuScannerTorchButton(
    state: JchuScannerState,
    modifier: Modifier = Modifier,
    colors: JchuScannerColors = JchuScannerColors(),
    icons: JchuScannerIcons = JchuScannerDefaults.icons(),
) {
    JchuScannerButton(
        icon = if (state.isTorchOn) icons.torchOn else icons.torchOff,
        contentDescription = stringResource(Res.string.jchu_scanner_action_torch),
        onClick = state::toggleTorch,
        modifier = modifier,
        colors = colors,
        selected = state.isTorchOn,
        size = 72.dp,
        iconSize = 34.dp,
    )
}

@Composable
private fun ScannerText(text: String, typography: JchuScannerTypography, colors: JchuScannerColors) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.merge(typography.message),
        color = colors.content,
        textAlign = TextAlign.Center,
    )
}
