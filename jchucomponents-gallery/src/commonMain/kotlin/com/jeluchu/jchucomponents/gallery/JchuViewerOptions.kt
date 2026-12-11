package com.jeluchu.jchucomponents.gallery

import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The functions of the viewer that can be locked, as received by [JchuViewerOptions.onLockedClick]. */
enum class JchuViewerFeature { Save, Share }

/**
 * What the viewer offers, so each screen of each app can differ. Save and share are enabled, locked behind a
 * padlock or hidden: `JchuViewerOptions(save = JchuFeatureState.premium(isSubscribed))` leaves sharing free.
 *
 * @param share Sends the file itself.
 * @param save Saves the file to the device's photo library.
 * @param onLockedClick A premium function was pressed; navigate to the app's subscription screen from here.
 * @param shareText Text sent along with the shared file.
 * @param maxScale How far images zoom.
 */
@Immutable
data class JchuViewerOptions(
    val share: JchuFeatureState = JchuFeatureState.Enabled,
    val save: JchuFeatureState = JchuFeatureState.Enabled,
    val showTitle: Boolean = true,
    val showCounter: Boolean = true,
    val onLockedClick: (JchuViewerFeature, JchuGalleryItem) -> Unit = { _, _ -> },
    val shareText: (JchuGalleryItem) -> String? = { null },
    val maxScale: Float = 3f,
    val colors: JchuViewerColors = JchuViewerColors(),
    val typography: JchuViewerTypography = JchuViewerTypography(),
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

/**
 * Colors of the grid of [JchuGalleryScreen]. Those left unspecified come from the app's `MaterialTheme`.
 *
 * @param content Title and icons of the top bar and the empty message.
 * @param cellContainer Behind a thumbnail while it loads.
 */
@Immutable
data class JchuGalleryColors(
    val container: Color = Color.Unspecified,
    val topBarContainer: Color = Color.Unspecified,
    val content: Color = Color.Unspecified,
    val cellContainer: Color = Color.Unspecified,
    val playContainer: Color = Color.Unspecified,
    val playContent: Color = Color.Unspecified,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified,
)
