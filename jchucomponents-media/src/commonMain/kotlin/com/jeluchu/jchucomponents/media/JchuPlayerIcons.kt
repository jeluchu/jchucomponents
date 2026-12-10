package com.jeluchu.jchucomponents.media

import com.jeluchu.jchucomponents.media.resources.ic_deco_lock_solid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forward30
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Replay30
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeluchu.jchucomponents.media.resources.Res
import com.jeluchu.jchucomponents.media.resources.ic_deco_arrow_left
import com.jeluchu.jchucomponents.media.resources.ic_deco_full_screen_maximize
import com.jeluchu.jchucomponents.media.resources.ic_deco_full_screen_minimize
import com.jeluchu.jchucomponents.media.resources.ic_deco_pause
import com.jeluchu.jchucomponents.media.resources.ic_deco_picture_in_picture
import com.jeluchu.jchucomponents.media.resources.ic_deco_play
import com.jeluchu.jchucomponents.media.resources.ic_deco_repeat
import com.jeluchu.jchucomponents.media.resources.ic_deco_repeat_one
import com.jeluchu.jchucomponents.media.resources.ic_deco_speaker_mute_solid
import com.jeluchu.jchucomponents.media.resources.ic_deco_speaker_solid
import com.jeluchu.jchucomponents.media.resources.ic_deco_ten_seconds_left
import com.jeluchu.jchucomponents.media.resources.ic_deco_ten_seconds_right
import org.jetbrains.compose.resources.vectorResource

/**
 * Icons of the player controls. They are tinted, so only their shape matters.
 *
 * Start from [JchuPlayerDefaults.icons] and replace what the app needs:
 * `JchuPlayerDefaults.icons().copy(back = myArrow)`.
 */
@Immutable
data class JchuPlayerIcons(
    val back: ImageVector,
    val play: ImageVector,
    val pause: ImageVector,
    val previous: ImageVector,
    val next: ImageVector,
    val skipBack: ImageVector,
    val skipForward: ImageVector,
    val mute: ImageVector,
    val unmute: ImageVector,
    val fullScreen: ImageVector,
    val exitFullScreen: ImageVector,
    val pictureInPicture: ImageVector,
    val repeat: ImageVector,
    val repeatOne: ImageVector,
    val lock: ImageVector
)

/** Default values of the player controls. */
object JchuPlayerDefaults {
    /**
     * The Jiggicons set. Previous and next use the Material icons, as Jiggicons has no skip track icon.
     *
     * @param skipMillis picks the skip icons; 5 and 30 seconds use the Material ones, which show the number.
     */
    @Composable
    fun icons(skipMillis: Long = 10_000L): JchuPlayerIcons =
        JchuPlayerIcons(
            back = vectorResource(Res.drawable.ic_deco_arrow_left),
            play = vectorResource(Res.drawable.ic_deco_play),
            pause = vectorResource(Res.drawable.ic_deco_pause),
            previous = Icons.Rounded.SkipPrevious,
            next = Icons.Rounded.SkipNext,
            skipBack =
                when (skipMillis) {
                    5_000L -> Icons.Rounded.Replay5
                    30_000L -> Icons.Rounded.Replay30
                    else -> vectorResource(Res.drawable.ic_deco_ten_seconds_left)
                },
            skipForward =
                when (skipMillis) {
                    5_000L -> Icons.Rounded.Forward5
                    30_000L -> Icons.Rounded.Forward30
                    else -> vectorResource(Res.drawable.ic_deco_ten_seconds_right)
                },
            // The icon of the mute button shows the current state: [mute] while there is sound.
            mute = vectorResource(Res.drawable.ic_deco_speaker_solid),
            unmute = vectorResource(Res.drawable.ic_deco_speaker_mute_solid),
            fullScreen = vectorResource(Res.drawable.ic_deco_full_screen_maximize),
            exitFullScreen = vectorResource(Res.drawable.ic_deco_full_screen_minimize),
            pictureInPicture = vectorResource(Res.drawable.ic_deco_picture_in_picture),
            repeat = vectorResource(Res.drawable.ic_deco_repeat),
            repeatOne = vectorResource(Res.drawable.ic_deco_repeat_one),
            lock = vectorResource(Res.drawable.ic_deco_lock_solid)
        )
}
