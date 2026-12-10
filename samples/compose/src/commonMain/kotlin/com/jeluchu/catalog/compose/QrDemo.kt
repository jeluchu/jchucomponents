package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.qrui.JchuQrScreen

@Composable
internal fun QrDemo(onOpen: () -> Unit) {
    Text("QR screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the QR screen") }
}

@Composable
internal fun QrDemoScreen(onBack: () -> Unit) =
    JchuQrScreen(content = "https://github.com/Jeluchu/jchucomponents", message = "Scan to open the repository", onBack = onBack)
