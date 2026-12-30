package com.jeluchu.jchucomponents.ui.composables.toolbars

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The strip under a top bar that fades from the color of the bar, [startColor], into the content that scrolls. */
@Composable
fun JchuBarGradient(
    startColor: Color,
    modifier: Modifier = Modifier,
    endColor: Color = Color.Transparent,
    height: Dp = 16.dp
) = Spacer(
    modifier =
        modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.verticalGradient(listOf(startColor, endColor)))
)
