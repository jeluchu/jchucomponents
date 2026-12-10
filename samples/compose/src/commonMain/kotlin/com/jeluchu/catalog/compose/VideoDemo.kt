package com.jeluchu.catalog.compose

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jeluchu.jchucomponents.media.JchuVideoScreen

private const val SAMPLE_VIDEO = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"

@Composable
internal fun VideoDemo(onOpen: () -> Unit) {
    Text("Video screen", style = MaterialTheme.typography.titleLarge)
    Button(onClick = onOpen) { Text("Open the video screen") }
}

@Composable
internal fun VideoDemoScreen(onBack: () -> Unit) = JchuVideoScreen(url = SAMPLE_VIDEO, title = "Flower", onBack = onBack)
