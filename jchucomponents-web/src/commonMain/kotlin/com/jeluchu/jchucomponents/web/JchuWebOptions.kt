package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState

/** The functions of [JchuWebScreen] that can be locked, as received by `onLockedClick`. */
enum class JchuWebFeature { Reload, Share, OpenInBrowser }

/** Which buttons show and which are premium. */
@Immutable
data class JchuWebFeatures(
    val reload: JchuFeatureState = JchuFeatureState.Enabled,
    val share: JchuFeatureState = JchuFeatureState.Enabled,
    val openInBrowser: JchuFeatureState = JchuFeatureState.Enabled,
)

/**
 * Colors of [JchuWebScreen]. Those left unspecified come from the app's `MaterialTheme`.
 *
 * @param content Title and icons of the top bar and the error message.
 * @param secondaryContent The host under the title.
 */
@Immutable
data class JchuWebColors(
    val container: Color = Color.Unspecified,
    val topBarContainer: Color = Color.Unspecified,
    val content: Color = Color.Unspecified,
    val secondaryContent: Color = Color.Unspecified,
    val progress: Color = Color.Unspecified,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified,
)
