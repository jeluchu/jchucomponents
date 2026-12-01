package com.jeluchu.catalog.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.media.JchuVideoPlayer
import com.jeluchu.jchucomponents.media.rememberJchuMediaPlayer

private const val VIDEO_URL = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"
private const val AUDIO_URL = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"

/** One player for video (with native controls) and another for audio (custom controls), both from `jchucomponents-media`. */
@Composable
fun MediaDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Video and audio player", style = MaterialTheme.typography.titleLarge)

        val video = rememberJchuMediaPlayer(url = VIDEO_URL)
        JchuVideoPlayer(
            player = video,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))
        )
        Text("Video: ${video.state} ${video.positionMs / 1000}s / ${video.durationMs / 1000}s", style = MaterialTheme.typography.bodyMedium)
        video.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }

        val audio = rememberJchuMediaPlayer(url = AUDIO_URL)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { audio.togglePlayPause() }) { Text(if (audio.isPlaying) "Pause" else "Play audio") }
            OutlinedButton(onClick = { audio.speed = if (audio.speed >= 2f) 1f else audio.speed + 0.5f }) { Text("${audio.speed}x") }
        }
        Slider(
            value = audio.positionMs.toFloat(),
            onValueChange = { audio.seekTo(it.toLong()) },
            valueRange = 0f..audio.durationMs.coerceAtLeast(1L).toFloat()
        )
        Text("Audio: ${audio.state} ${audio.positionMs / 1000}s / ${audio.durationMs / 1000}s", style = MaterialTheme.typography.bodyMedium)
        audio.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
    }
}
