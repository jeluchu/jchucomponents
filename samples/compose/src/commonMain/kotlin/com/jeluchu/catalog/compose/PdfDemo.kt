package com.jeluchu.catalog.compose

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
internal fun PdfDemoScreen(onBack: () -> Unit) = JchuPdfReaderScreen(url = SAMPLE_PDF, onBack = onBack)
