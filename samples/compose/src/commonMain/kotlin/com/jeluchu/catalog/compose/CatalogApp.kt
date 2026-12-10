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

    var showQr by rememberSaveable { mutableStateOf(false) }

    MaterialTheme {
        if (showQr) {
            QrDemoScreen(onBack = { showQr = false })
            return@MaterialTheme
        }
        if (showVideo) {
            VideoDemoScreen(onBack = { showVideo = false })
            return@MaterialTheme
        }
        if (showWeb) {
            WebDemoScreen(onBack = { showWeb = false })
            return@MaterialTheme
        }
        if (showPdf) {
            PdfDemoScreen(onBack = { showPdf = false })
            return@MaterialTheme
        }
        if (showImage) {
            ImageDemoScreen(onBack = { showImage = false })
            return@MaterialTheme
        }
        if (showGallery) {
            GalleryDemoScreen(onBack = { showGallery = false })
            return@MaterialTheme
        }
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            Text("JchuComponents", style = MaterialTheme.typography.headlineMedium)
            CaptureDemo()
            MediaDemo()
            GalleryDemo(onOpen = { showGallery = true }, onOpenImage = { showImage = true })
            PdfDemo(onOpen = { showPdf = true })
            WebDemo(onOpen = { showWeb = true })
            VideoDemo(onOpen = { showVideo = true })
            QrDemo(onOpen = { showQr = true })
        }
    }
}
