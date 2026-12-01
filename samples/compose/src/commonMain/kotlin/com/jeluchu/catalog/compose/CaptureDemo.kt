package com.jeluchu.catalog.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.graphics.captureable
import com.jeluchu.jchucomponents.ui.graphics.rememberJchuCaptureState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap

/** Captures a composable as PNG/JPEG with `captureable` and shows the decoded result next to the byte counts. */
@Composable
fun CaptureDemo() {
    val capture = rememberJchuCaptureState()
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }
    var report by remember { mutableStateOf("Nothing captured yet") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Capture composables as images", style = MaterialTheme.typography.titleLarge)

        Column(
            modifier =
                Modifier
                    .captureable(capture)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6A11CB), Color(0xFF2575FC))))
                    .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Captured card", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text("This exact composable is rendered to an image.", color = Color.White)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                scope.launch {
                    val png = capture.captureToPngBytes()
                    val jpeg = capture.captureToJpegBytes(quality = 85)
                    if (png == null) {
                        report = "PNG encoding failed"
                    } else {
                        val signature = png.take(4).joinToString(" ") { (it.toInt() and 0xFF).toString(16).uppercase() }
                        preview = png.decodeToImageBitmap()
                        report = "PNG ${png.size} bytes (header $signature), JPEG ${jpeg?.size ?: "failed"} bytes, " +
                            "${preview?.width}x${preview?.height} px"
                    }
                }
            }) { Text("Capture") }
        }

        Text(report, style = MaterialTheme.typography.bodyMedium)

        preview?.let {
            Text("Decoded from the PNG bytes:", style = MaterialTheme.typography.labelLarge)
            Image(
                bitmap = it,
                contentDescription = "Captured image",
                modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp))
            )
        }
    }
}
