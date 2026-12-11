package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState

/** The functions of [JchuQrScreen] that can be locked, as received by `onLockedClick`. */
enum class JchuQrFeature { Share, Copy }

/** Which buttons show and which are premium. */
@Immutable
data class JchuQrFeatures(
    val share: JchuFeatureState = JchuFeatureState.Enabled,
    val copy: JchuFeatureState = JchuFeatureState.Enabled,
)

/**
 * Colors of [JchuQrScreen]. Those left unspecified come from the app's `MaterialTheme`, except the code,
 * which is black on white so it can be read with dark themes too.
 *
 * @param code Keep it much darker than [codeBackground].
 * @param content Title, icons of the top bar and message.
 * @param secondaryContent The content written under the code.
 */
@Immutable
data class JchuQrColors(
    val container: Color = Color.Unspecified,
    val topBarContainer: Color = Color.Unspecified,
    val content: Color = Color.Unspecified,
    val secondaryContent: Color = Color.Unspecified,
    val code: Color = Color.Black,
    val codeBackground: Color = Color.White,
    val shareContainer: Color = Color.Unspecified,
    val shareContent: Color = Color.Unspecified,
    val copyContainer: Color = Color.Unspecified,
    val copyContent: Color = Color.Unspecified,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified,
)
