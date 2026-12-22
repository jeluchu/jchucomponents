package com.jeluchu.catalog.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Entry point of the Compose Multiplatform catalog shared by iOS (and any target that hosts it). */
@Composable
fun CatalogApp() {
    var showGallery by rememberSaveable { mutableStateOf(false) }
    var showImage by rememberSaveable { mutableStateOf(false) }

    var showPdf by rememberSaveable { mutableStateOf(false) }

    var showWeb by rememberSaveable { mutableStateOf(false) }

    var showVideo by rememberSaveable { mutableStateOf(false) }

    var showAbout by rememberSaveable { mutableStateOf(false) }

    var showQr by rememberSaveable { mutableStateOf(false) }

    var showCharts by rememberSaveable { mutableStateOf(false) }

    var subscribed by rememberSaveable { mutableStateOf(false) }
    var paywall by rememberSaveable { mutableStateOf<String?>(null) }

    MaterialTheme {
        // Over whichever screen asked for it, so Back returns there.
        paywall?.let {
            PaywallDemoScreen(function = it, onBack = { paywall = null })
            return@MaterialTheme
        }
        val openPaywall: (Any) -> Unit = { paywall = it.toString() }
        if (showCharts) {
            ChartsDemoScreen(onBack = { showCharts = false })
            return@MaterialTheme
        }
        if (showAbout) {
            AboutDemoScreen(onBack = { showAbout = false })
            return@MaterialTheme
        }
        if (showQr) {
            QrDemoScreen(subscribed, openPaywall, onBack = { showQr = false })
            return@MaterialTheme
        }
        if (showVideo) {
            VideoDemoScreen(subscribed, openPaywall, onBack = { showVideo = false })
            return@MaterialTheme
        }
        if (showWeb) {
            WebDemoScreen(subscribed, openPaywall, onBack = { showWeb = false })
            return@MaterialTheme
        }
        if (showPdf) {
            PdfDemoScreen(subscribed, openPaywall, onBack = { showPdf = false })
            return@MaterialTheme
        }
        if (showImage) {
            ImageDemoScreen(subscribed, openPaywall, onBack = { showImage = false })
            return@MaterialTheme
        }
        if (showGallery) {
            GalleryDemoScreen(subscribed, openPaywall, onBack = { showGallery = false })
            return@MaterialTheme
        }
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            Text("JchuComponents", style = MaterialTheme.typography.headlineMedium)
            PremiumDemo(subscribed, onChange = { subscribed = it })
            CaptureDemo()
            MediaDemo()
            GalleryDemo(onOpen = { showGallery = true }, onOpenImage = { showImage = true })
            PdfDemo(onOpen = { showPdf = true })
            WebDemo(onOpen = { showWeb = true })
            VideoDemo(onOpen = { showVideo = true })
            QrDemo(onOpen = { showQr = true })
            ChartsDemo(onOpen = { showCharts = true })
            AboutDemo(onOpen = { showAbout = true })
        }
    }
}
