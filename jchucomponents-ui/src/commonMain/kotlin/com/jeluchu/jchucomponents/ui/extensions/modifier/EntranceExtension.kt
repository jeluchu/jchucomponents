package com.jeluchu.jchucomponents.ui.extensions.modifier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Fades an item in while it rises by [offset], each one [stepMillis] after the previous, so a list settles one row
 * after another. It plays once per [key]: scrolling back or rotating does not repeat it.
 *
 * @param maxStaggered The items from this [index] on wait the same, so the end of a long list does not take forever.
 */
@Composable
fun Modifier.staggeredEntrance(
    index: Int,
    key: Any = index,
    offset: Dp = 24.dp,
    stepMillis: Int = 70,
    maxStaggered: Int = 8,
    animationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 420, easing = FastOutSlowInEasing)
): Modifier {
    var played by rememberSaveable(key) { mutableStateOf(false) }
    val progress = remember(key) { Animatable(if (played) 1f else 0f) }
    LaunchedEffect(key) {
        if (!played) {
            delay(index.coerceIn(0, maxStaggered) * stepMillis.toLong())
            progress.animateTo(1f, animationSpec)
            played = true
        }
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * offset.toPx()
    }
}
