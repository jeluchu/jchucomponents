package com.jeluchu.catalog.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.media.JchuAudioPlayerBar
import com.jeluchu.jchucomponents.media.JchuMediaItem
import com.jeluchu.jchucomponents.media.JchuPlayerControls
import com.jeluchu.jchucomponents.media.JchuVideoPlayer
import com.jeluchu.jchucomponents.media.JchuVideoScale
import com.jeluchu.jchucomponents.media.isMediaFormatLikelySupported
import com.jeluchu.jchucomponents.media.rememberJchuPictureInPicture
import com.jeluchu.jchucomponents.media.rememberJchuMediaPlayer

private const val VIDEO_URL = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"

/** The three ways to show a player from `jchucomponents-media`: library controls, your own controls, and an audio bar. */
@Composable
fun MediaDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Video and audio player", style = MaterialTheme.typography.titleLarge)

        // 1. Material 3 Expressive controls from the library, with a selectable scale.
        Text("Library controls (Material 3 Expressive)", style = MaterialTheme.typography.titleSmall)
        var scale by remember { mutableStateOf(JchuVideoScale.Fit) }
        var expanded by remember { mutableStateOf(false) }
        val pip = rememberJchuPictureInPicture()
        val video = rememberJchuMediaPlayer(url = VIDEO_URL, loop = true)
        JchuVideoPlayer(
            player = video,
            scale = scale,
            modifier = Modifier.fillMaxWidth().aspectRatio(if (expanded) 1f else 16f / 9f).clip(RoundedCornerShape(24.dp)),
            controls = {
                JchuPlayerControls(
                    player = video,
                    title = "Flower",
                    onBack = {},
                    onToggleFullScreen = { expanded = !expanded },
                    isFullScreen = expanded,
                    pictureInPicture = pip
                )
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JchuVideoScale.entries.forEach {
                FilterChip(selected = scale == it, onClick = { scale = it }, label = { Text(it.name) })
            }
        }

        // 2. Fully custom controls: any composable on top of the video, driven by the player state.
        Text("Your own controls", style = MaterialTheme.typography.titleSmall)
        val custom = rememberJchuMediaPlayer(url = VIDEO_URL)
        JchuVideoPlayer(
            player = custom,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp)),
            controls = {
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = { custom.togglePlayPause() }) { Text(if (custom.isPlaying) "Stop it" else "Go") }
                    Text("${custom.positionMs / 1000}s / ${custom.durationMs / 1000}s", color = androidx.compose.ui.graphics.Color.White)
                }
            }
        )

        // 3. Audio playlist: no surface, just the bar with previous, next and repeat.
        Text("Audio playlist", style = MaterialTheme.typography.titleSmall)
        val audio =
            rememberJchuMediaPlayer(
                items = remember { (1..3).map { JchuMediaItem("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-$it.mp3", "SoundHelix Song $it", "SoundHelix") } }
            )
        JchuAudioPlayerBar(audio, modifier = Modifier.fillMaxWidth())
        Text("Track ${audio.currentIndex + 1} of ${audio.itemCount}", style = MaterialTheme.typography.bodyMedium)

        // 4. Picture-in-picture (Android) and format check.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (pip.isSupported) Button(onClick = { pip.enter() }) { Text("Picture in picture") }
            Text(
                ".mkv: ${isMediaFormatLikelySupported("https://x.test/a.mkv")}, .mp4: ${isMediaFormatLikelySupported("https://x.test/a.mp4")}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
