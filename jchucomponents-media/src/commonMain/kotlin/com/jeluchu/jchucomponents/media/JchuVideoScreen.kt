package com.jeluchu.jchucomponents.media

import com.jeluchu.jchucomponents.ui.composables.systembars.JchuSystemBarsStyle
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Full screen player for one video: black background and the library controls, with back, title,
 * picture-in-picture and, on Android, a button that switches to landscape.
 *
 * The video pauses when the app goes to the background and the screen stays on while it plays. On Android,
 * see [JchuLandscapeImmersiveEffect] and [rememberJchuPictureInPicture] for what the activity has to declare.
 *
 * @param url An http(s) URL or a local file path.
 * @param skipMillis How far the skip buttons move; match it in [icons] with `JchuPlayerDefaults.icons(skipMillis)`.
 * @param features Which functions show, and which are premium.
 * @param colors Colors of the screen and its controls.
 * @param typography Fonts of the texts of the controls.
 * @param onLockedClick A premium function was pressed; navigate to the app's subscription screen from here.
 * @param topBarActions Extra buttons in the top bar.
 * @param overlay Drawn over the video and its controls, such as a premium banner.
 */
@Composable
fun JchuVideoScreen(
    url: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    autoPlay: Boolean = true,
    config: JchuMediaPlayerConfig = JchuMediaPlayerConfig(),
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(),
    features: JchuPlayerFeatures = JchuPlayerFeatures(),
    colors: JchuPlayerColors = JchuPlayerColors(),
    typography: JchuPlayerTypography = JchuPlayerTypography(),
    onLockedClick: (JchuPlayerFeature) -> Unit = {},
    autoHideMillis: Long = 4_000L,
    skipMillis: Long = 10_000L,
    topBarActions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val items = remember(url, title) { listOf(JchuMediaItem(url = url, title = title)) }
    JchuVideoScreen(
        items = items,
        onBack = onBack,
        modifier = modifier,
        autoPlay = autoPlay,
        config = config,
        labels = labels,
        icons = icons,
        features = features,
        colors = colors,
        typography = typography,
        onLockedClick = onLockedClick,
        autoHideMillis = autoHideMillis,
        skipMillis = skipMillis,
        topBarActions = topBarActions,
        overlay = overlay
    )
}

/**
 * Full screen player for a playlist; the controls add previous and next, and the title follows the item playing.
 *
 * @param startIndex Item to start from.
 */
@Composable
fun JchuVideoScreen(
    items: List<JchuMediaItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    startIndex: Int = 0,
    autoPlay: Boolean = true,
    config: JchuMediaPlayerConfig = JchuMediaPlayerConfig(),
    labels: JchuPlayerLabels = JchuPlayerLabels(),
    icons: JchuPlayerIcons = JchuPlayerDefaults.icons(),
    features: JchuPlayerFeatures = JchuPlayerFeatures(),
    colors: JchuPlayerColors = JchuPlayerColors(),
    typography: JchuPlayerTypography = JchuPlayerTypography(),
    onLockedClick: (JchuPlayerFeature) -> Unit = {},
    autoHideMillis: Long = 4_000L,
    skipMillis: Long = 10_000L,
    topBarActions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val player = rememberJchuMediaPlayer(items = items, startIndex = startIndex, autoPlay = autoPlay, config = config)
    val pictureInPicture = rememberJchuPictureInPicture()
    val isInPictureInPicture = videoScreenLifecycle(player)
    var isLandscape by rememberSaveable { mutableStateOf(false) }

    // Back leaves landscape first.
    val back = { if (isLandscape) isLandscape = false else onBack() }
    VideoBackHandler(onBack = back)
    if (isLandscape) JchuLandscapeImmersiveEffect()

    JchuSystemBarsStyle(darkBackground = colors.background.takeOrElse { Color.Black }.luminance() < 0.5f)

    Box(modifier = modifier.fillMaxSize().background(colors.background.takeOrElse { Color.Black })) {
        JchuVideoPlayer(
            player = player,
            modifier = Modifier.fillMaxSize(),
            controls = {
                // The small picture-in-picture window only shows the video.
                if (!isInPictureInPicture) {
                    JchuPlayerControls(
                        player = player,
                        windowInsets = WindowInsets.safeDrawing,
                        skipMillis = skipMillis,
                        topActions = topBarActions,
                        onBack = back,
                        onToggleFullScreen = if (canToggleLandscape) ({ isLandscape = !isLandscape }) else null,
                        isFullScreen = isLandscape,
                        pictureInPicture = pictureInPicture,
                        features = features,
                        colors = colors,
                        typography = typography,
                        onLockedClick = onLockedClick,
                        autoHideMillis = autoHideMillis,
                        labels = labels,
                        icons = icons
                    )
                }
            }
        )
        if (!isInPictureInPicture) overlay()
    }
}
