package com.jeluchu.catalog.compose

import androidx.compose.runtime.CompositionLocalProvider
import com.jeluchu.jchucomponents.pdf.JchuPdfReaderOptions
import com.jeluchu.jchucomponents.pdf.LocalJchuPdfReaderOptions
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.pdf.JchuPdfReaderScreen

private const val SAMPLE_PDF = "https://raw.githubusercontent.com/mozilla/pdf.js/master/web/compressed.tracemonkey-pldi-09.pdf"

@Composable
internal fun PdfDemo(onOpen: () -> Unit) {
    Text("PDF reader", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the PDF reader") }
}

@Composable
internal fun PdfDemoScreen(subscribed: Boolean, onPaywall: (Any) -> Unit, onBack: () -> Unit) =
    CompositionLocalProvider(
        LocalJchuPdfReaderOptions provides
            JchuPdfReaderOptions(share = JchuFeatureState.premium(subscribed), onLockedClick = onPaywall),
    ) {
        JchuPdfReaderScreen(url = SAMPLE_PDF, onBack = onBack)
    }
