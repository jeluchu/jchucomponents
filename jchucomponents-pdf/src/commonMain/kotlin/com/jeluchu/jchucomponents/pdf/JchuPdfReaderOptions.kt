package com.jeluchu.jchucomponents.pdf

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.jeluchu.jchucomponents.ui.composables.features.JchuFeatureState

/** The functions of the PDF reader that can be locked, as received by [JchuPdfReaderOptions.onLockedClick]. */
enum class JchuPdfFeature { Share, Rotate, PageButtons }

/**
 * What the PDF reader offers. Provide it above the navigation host:
 * `CompositionLocalProvider(LocalJchuPdfReaderOptions provides options) { ... }`.
 *
 * @param pageButtons Previous and next; swiping between pages always works.
 * @param onLockedClick A premium function was pressed; navigate to the app's subscription screen from here.
 */
@Immutable
data class JchuPdfReaderOptions(
    val share: JchuFeatureState = JchuFeatureState.Enabled,
    val rotate: JchuFeatureState = JchuFeatureState.Enabled,
    val pageButtons: JchuFeatureState = JchuFeatureState.Enabled,
    val showPageIndicator: Boolean = true,
    val onLockedClick: (JchuPdfFeature) -> Unit = {},
    val colors: JchuPdfReaderColors = JchuPdfReaderColors(),
    val typography: JchuPdfReaderTypography = JchuPdfReaderTypography(),
)

/**
 * Colors of the PDF reader.
 *
 * @param background Around the pages.
 * @param controlContainer Background of the buttons and the page indicator.
 * @param content Icons, texts and loader.
 */
@Immutable
data class JchuPdfReaderColors(
    val background: Color = Color(0xFF3F3F3F),
    val controlContainer: Color = Color.Black.copy(alpha = 0.4f),
    val content: Color = Color.White,
    val lockContainer: Color = Color.Unspecified,
    val lockContent: Color = Color.Unspecified,
)

val LocalJchuPdfReaderOptions = staticCompositionLocalOf { JchuPdfReaderOptions() }
