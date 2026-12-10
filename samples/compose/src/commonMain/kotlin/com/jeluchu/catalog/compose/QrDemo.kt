package com.jeluchu.catalog.compose

import com.jeluchu.jchucomponents.qrui.JchuQrFeatures
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import com.jeluchu.jchucomponents.qrui.JchuQrScreen

@Composable
internal fun QrDemo(onOpen: () -> Unit) {
    Text("QR screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the QR screen") }
}

@Composable
internal fun QrDemoScreen(subscribed: Boolean, onPaywall: (Any) -> Unit, onBack: () -> Unit) =
    JchuQrScreen(
        content = "https://github.com/Jeluchu/jchucomponents",
        message = "Scan to open the repository",
        logo = DemoLogo,
        features = JchuQrFeatures(share = JchuFeatureState.premium(subscribed)),
        onLockedClick = onPaywall,
        onBack = onBack,
    )

/** Stands for the logo of an app. */
internal val DemoLogo =
    object : Painter() {
        override val intrinsicSize = Size.Unspecified

        override fun DrawScope.onDraw() {
            drawCircle(Color(0xFF2E5D43))
            drawCircle(Color.White, radius = size.minDimension * 0.18f)
        }
    }
