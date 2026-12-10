package com.jeluchu.jchucomponents.qrui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.jeluchu.jchucomponents.qrui.resources.Res
import com.jeluchu.jchucomponents.qrui.resources.jchu_qr_description
import com.jeluchu.qr.EncodeHintType
import com.jeluchu.qr.qrcode.decoder.ErrorCorrectionLevel
import com.jeluchu.qr.qrcode.encoder.ByteMatrix
import com.jeluchu.qr.qrcode.encoder.Encoder
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

/**
 * A square QR code of [content], with the quiet zone readers need around it. Draws nothing when the content
 * cannot be encoded (empty or too long).
 *
 * Keep [color] much darker than [background]; many readers cannot scan the opposite.
 */
@Composable
fun JchuQrCode(
    content: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    background: Color = Color.White,
) {
    val matrix = remember(content) { qrMatrixOf(content) } ?: return
    val description = stringResource(Res.string.jchu_qr_description)

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .background(background)
            .semantics { contentDescription = description },
    ) {
        val module = size.minDimension / (matrix.width + QUIET_ZONE * 2)
        // Whole pixels per module edge avoid hairlines between neighbours.
        val side = ceil(module)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y] == 1.toByte()) {
                    drawRect(
                        color = color,
                        topLeft = Offset((x + QUIET_ZONE) * module, (y + QUIET_ZONE) * module),
                        size = Size(side, side),
                    )
                }
            }
        }
    }
}

internal fun qrMatrixOf(content: String): ByteMatrix? {
    if (content.isEmpty()) return null
    // Anything beyond ASCII has to say it is UTF-8, or readers may garble it.
    val hints = if (content.all { it.code < 128 }) {
        null
    } else {
        hashMapOf<EncodeHintType, Any?>(EncodeHintType.CHARACTER_SET to "UTF-8")
    }
    return try {
        Encoder.encode(content, ErrorCorrectionLevel.M, hints).matrix
    } catch (_: Exception) {
        null
    }
}

private const val QUIET_ZONE = 4
