package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.web.JchuWebScreen

@Composable
internal fun WebDemo(onOpen: () -> Unit) {
    Text("Web screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open a web page") }
}

@Composable
internal fun WebDemoScreen(onBack: () -> Unit) = JchuWebScreen(url = "https://developer.mozilla.org", onBack = onBack)
