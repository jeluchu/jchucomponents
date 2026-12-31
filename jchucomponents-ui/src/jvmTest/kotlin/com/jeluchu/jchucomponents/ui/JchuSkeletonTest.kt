package com.jeluchu.jchucomponents.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.skeleton.JchuSkeletonStyle
import com.jeluchu.jchucomponents.ui.composables.skeleton.JchuSkeletonText
import com.jeluchu.jchucomponents.ui.composables.skeleton.JchuSkeletonTheme
import com.jeluchu.jchucomponents.ui.composables.skeleton.jchuSkeleton
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class JchuSkeletonTest {
    private fun theme(style: JchuSkeletonStyle) =
        JchuSkeletonTheme(style = style, color = Color.Blue, highlightColor = Color.Yellow, shape = RectangleShape)

    @Test
    fun coversTheContentAndThenRevealsIt() =
        runComposeUiTest {
            var loading by mutableStateOf(true)
            setContent {
                Box(Modifier.testTag("box").jchuSkeleton(loading, theme(JchuSkeletonStyle.Still))) {
                    Box(Modifier.size(20.dp).background(Color.Red)) { Text("secret") }
                }
            }
            assertEquals(Color.Blue, onNodeWithTag("box").captureToImage().toPixelMap()[1, 18])
            onAllNodesWithText("secret").assertCountEquals(0)

            loading = false
            waitForIdle()
            assertEquals(Color.Red, onNodeWithTag("box").captureToImage().toPixelMap()[1, 18])
            onNodeWithText("secret").assertIsDisplayed()
        }

    @Test
    fun everyStyleButStillMoves() {
        val styles = listOf(JchuSkeletonStyle.Shimmer(), JchuSkeletonStyle.Pulse(), JchuSkeletonStyle.Wave(), JchuSkeletonStyle.Still)
        styles.forEach { style ->
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent { Box(Modifier.testTag("box").size(100.dp).jchuSkeleton(theme = theme(style))) }

                val frames =
                    List(6) {
                        mainClock.advanceTimeBy(250)
                        onNodeWithTag("box").captureToImage().toPixelMap()[50, 50]
                    }
                if (style == JchuSkeletonStyle.Still) assertEquals(1, frames.toSet().size) else assertTrue(frames.toSet().size > 2, "$style: $frames")
            }
        }
    }

    @Test
    fun theLightIsBrighterThanTheBlockInBothThemes() {
        listOf(lightColorScheme(), darkColorScheme()).forEach { scheme ->
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    MaterialTheme(scheme) {
                        Box(Modifier.testTag("box").size(40.dp).jchuSkeleton(theme = JchuSkeletonTheme(JchuSkeletonStyle.Pulse())))
                    }
                }
                val brightest =
                    List(8) {
                        mainClock.advanceTimeBy(200)
                        onNodeWithTag("box").captureToImage().toPixelMap()[20, 20].luminance()
                    }.max()
                assertTrue(brightest > scheme.surfaceContainerHighest.luminance() + 0.01f)
            }
        }
    }

    /** Two blocks side by side have to draw the same light as a single one that filled the place of both. */
    @Test
    fun theLightGoesOnFromOneBlockToTheNext() =
        runComposeUiTest {
            mainClock.autoAdvance = false
            val style = theme(JchuSkeletonStyle.Shimmer(angle = 0f))
            setContent {
                Column {
                    Box(Modifier.testTag("whole").size(200.dp, 10.dp).jchuSkeleton(theme = style))
                    Row(Modifier.testTag("halves")) {
                        repeat(2) { Box(Modifier.size(100.dp, 10.dp).jchuSkeleton(theme = style)) }
                    }
                }
            }
            mainClock.advanceTimeBy(400)

            val whole = onNodeWithTag("whole").captureToImage().toPixelMap()
            val halves = onNodeWithTag("halves").captureToImage().toPixelMap()
            assertNotEquals(whole[0, 5], whole[whole.width - 1, 5])
            for (x in 0 until whole.width) assertTrue(abs(whole[x, 5].red - halves[x, 5].red) < 0.02f, "x=$x")
        }

    @Test
    fun theTextTakesTheHeightOfARealOne() =
        runComposeUiTest {
            setContent {
                Column(Modifier.width(300.dp)) {
                    Text("1\n2\n3", Modifier.testTag("text"), style = MaterialTheme.typography.bodyLarge)
                    JchuSkeletonText(Modifier.testTag("skeleton"), lines = 3, style = MaterialTheme.typography.bodyLarge)
                }
            }
            fun height(tag: String) = onNodeWithTag(tag).getUnclippedBoundsInRoot().let { (it.bottom - it.top).value }
            assertTrue(abs(height("text") - height("skeleton")) <= 1f, "${height("text")} ${height("skeleton")}")
        }
}
