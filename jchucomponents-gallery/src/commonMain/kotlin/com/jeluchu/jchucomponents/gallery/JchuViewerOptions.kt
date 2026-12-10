package com.jeluchu.jchucomponents.gallery

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * What the viewer offers, so each screen of each app can differ.
 *
 * @param showShare Shows the share button, which sends the file itself.
 * @param showSave Shows the button that saves the file to the device's photo library.
 * @param locked Share and save carry a padlock and call [onLockedClick] instead, for premium functions.
 * @param shareText Text sent along with the shared file.
 * @param maxScale How far images zoom.
 */
@Immutable
data class JchuViewerOptions(
    val showShare: Boolean = true,
    val showSave: Boolean = true,
    val showTitle: Boolean = true,
    val showCounter: Boolean = true,
    val locked: Boolean = false,
    val onLockedClick: (JchuGalleryItem) -> Unit = {},
    val shareText: (JchuGalleryItem) -> String? = { null },
    val maxScale: Float = 3f,
    val colors: JchuViewerColors = JchuViewerColors(),
)

/**
 * Colors of the viewer. Those left unspecified come from the app's `MaterialTheme`.
 *
 * @param content Icons, texts and loader over the background.
 */
@Immutable
data class JchuViewerColors(
    val background: Color = Color.Black,
    val content: Color = Color.White,
    val actionContainer: Color = Color.White.copy(alpha = 0.18f),
    val noticeContainer: Color = Color.Unspecified,
    val noticeContent: Color = Color.Unspecified,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified,
)
