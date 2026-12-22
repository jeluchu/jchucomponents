package com.jeluchu.jchucomponents.charts

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

internal fun Modifier.graphicsAlpha(alpha: Float): Modifier = graphicsLayer { this.alpha = alpha }
