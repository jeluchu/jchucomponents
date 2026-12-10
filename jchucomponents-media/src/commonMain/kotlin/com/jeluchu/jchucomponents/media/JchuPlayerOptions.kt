package com.jeluchu.jchucomponents.media

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState

/** The functions of the player that can be locked, as received by `onLockedClick`. */
enum class JchuPlayerFeature {
    PictureInPicture,
    FullScreen,
    PreviousNext,
    Skip,
    SeekBar,
    Speed,
    Mute,
    Repeat
}

/**
 * Which parts of the player show and which are premium. Each function is enabled, locked behind a padlock or
 * hidden: `JchuPlayerFeatures(speed = JchuFeatureState.premium(isSubscribed), mute = JchuFeatureState.Hidden)`.
 *
 * Back, picture-in-picture and full screen also need their callbacks, and previous and next a playlist.
 *
 * @param speeds Values the speed button cycles through.
 */
@Immutable
data class JchuPlayerFeatures(
    val showBack: Boolean = true,
    val showTitle: Boolean = true,
    val showPlayPause: Boolean = true,
    val showTime: Boolean = true,
    val pictureInPicture: JchuFeatureState = JchuFeatureState.Enabled,
    val fullScreen: JchuFeatureState = JchuFeatureState.Enabled,
    val previousNext: JchuFeatureState = JchuFeatureState.Enabled,
    val skip: JchuFeatureState = JchuFeatureState.Enabled,
    val seekBar: JchuFeatureState = JchuFeatureState.Enabled,
    val speed: JchuFeatureState = JchuFeatureState.Enabled,
    val mute: JchuFeatureState = JchuFeatureState.Enabled,
    /** Only on [JchuAudioPlayerBar]. */
    val repeat: JchuFeatureState = JchuFeatureState.Enabled,
    val speeds: List<Float> = listOf(1f, 1.5f, 2f, 0.5f)
)

/**
 * Colors of the player. Those left unspecified keep the default look: white over the video, and the
 * app's `MaterialTheme` for play/pause, the audio bar and the padlock.
 *
 * @param content Icons, texts and seek bar over the video, or in the audio bar.
 * @param scrim Gradients behind the top and bottom controls of the video.
 * @param buttonContainer Round background of the skip, previous and next buttons.
 * @param background Behind the video on [JchuVideoScreen], or the card of [JchuAudioPlayerBar].
 */
@Immutable
data class JchuPlayerColors(
    val content: Color = Color.Unspecified,
    val scrim: Color = Color.Unspecified,
    val buttonContainer: Color = Color.Unspecified,
    val playContainer: Color = Color.Unspecified,
    val playContent: Color = Color.Unspecified,
    val background: Color = Color.Unspecified,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified
)
