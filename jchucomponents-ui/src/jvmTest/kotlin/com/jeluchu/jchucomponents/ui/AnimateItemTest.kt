package com.jeluchu.jchucomponents.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.animations.lists.Animations
import com.jeluchu.jchucomponents.ui.animations.lists.animateItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AnimateItemTest {
    @Test
    fun fadeAndSlideMovesHorizontally() = assertSlides(Animations.FadeAndSlide) { it.x }

    @Test
    fun slideUpMovesVertically() = assertSlides(Animations.SlideUp) { it.y }

    private fun assertSlides(animation: Animations, axis: (Offset) -> Float) =
        runComposeUiTest {
            var position = Offset.Zero
            mainClock.autoAdvance = false
            setContent {
                Box(
                    Modifier
                        .animateItem(animation)
                        .onGloballyPositioned { position = it.positionInRoot() }
                        .size(20.dp)
                        .background(Color.Red)
                )
            }
            mainClock.advanceTimeBy(100)
            assertTrue(axis(position) != 0f, "The item must be displaced while it animates")

            mainClock.advanceTimeBy(2_000)
            assertEquals(0f, axis(position))
        }
}
