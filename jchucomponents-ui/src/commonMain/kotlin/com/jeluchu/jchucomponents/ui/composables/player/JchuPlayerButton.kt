package com.jeluchu.jchucomponents.ui.composables.player

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

/**
 * A round player button whose shape morphs, whatever engine plays: [squared] turns the circle into a soft square
 * (play against pause, a toggle that is on), and pressing tightens the corners further.
 *
 * @param size height of the button, and its width unless [width] or [fillWidth] say otherwise.
 * @param decoration applied to the button with its current shape, for instance to draw a focus ring on TV.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JchuPlayerButton(
    onClick: () -> Unit,
    size: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    squared: Boolean = false,
    container: Color = Color.Black.copy(alpha = 0.45f),
    content: Color = Color.White,
    width: Dp = size,
    fillWidth: Boolean = false,
    decoration: @Composable Modifier.(Shape) -> Modifier = { this },
    icon: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(if (squared) 30 else 50)
    IconButton(
        onClick = onClick,
        shapes = IconButtonShapes(shape = shape, pressedShape = RoundedCornerShape(20)),
        modifier =
            modifier
                .then(if (fillWidth) Modifier.fillMaxWidth().height(size) else Modifier.size(width, size))
                .decoration(shape),
        enabled = enabled,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = container,
                contentColor = content,
                disabledContainerColor = container.copy(alpha = container.alpha * 0.6f),
                disabledContentColor = content.copy(alpha = 0.38f)
            ),
        content = icon
    )
}
