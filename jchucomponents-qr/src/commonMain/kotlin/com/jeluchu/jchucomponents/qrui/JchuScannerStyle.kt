package com.jeluchu.jchucomponents.qrui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How the scan area is outlined. */
enum class JchuScanFrame { Border, Corners, None }

/** What moves while it is reading. */
enum class JchuScanAnimation { None, Line, Pulse }

/**
 * @param cornerRadius Of the hole in the scrim and of the frame.
 * @param cornerLength Length of each arm with [JchuScanFrame.Corners].
 * @param animationMillis Duration of one pass of the animation.
 */
@Immutable
data class JchuScannerStyle(
    val frame: JchuScanFrame = JchuScanFrame.Border,
    val animation: JchuScanAnimation = JchuScanAnimation.Line,
    val cornerRadius: Dp = 24.dp,
    val strokeWidth: Dp = 4.dp,
    val cornerLength: Dp = 32.dp,
    val animationMillis: Int = 1800,
)

/**
 * @param scrim Over the camera, outside the scan area.
 * @param frame The outline of the area.
 * @param success The outline once a code has been read.
 * @param content Texts and icons.
 * @param buttonContainer Behind the back and torch buttons.
 * @param torchOnContainer The torch button while the light is on.
 */
@Immutable
data class JchuScannerColors(
    val scrim: Color = Color.Black.copy(alpha = 0.6f),
    val frame: Color = Color.White.copy(alpha = 0.85f),
    val animation: Color = Color.White,
    val success: Color = Color(0xFF4CD964),
    val content: Color = Color.White,
    val buttonContainer: Color = Color.White.copy(alpha = 0.25f),
    val buttonContent: Color = Color.White,
    val torchOnContainer: Color = Color.White,
    val torchOnContent: Color = Color.Black,
)

/** Merged over the theme of the app. */
@Immutable
data class JchuScannerTypography(
    val title: TextStyle = TextStyle.Default,
    val message: TextStyle = TextStyle.Default,
)
