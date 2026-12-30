package com.jeluchu.jchucomponents.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jeluchu.jchucomponents.ui.composables.structures.JchuDetailsScaffold
import com.jeluchu.jchucomponents.ui.composables.structures.JchuScaffoldLayout
import com.jeluchu.jchucomponents.ui.composables.structures.JchuScreenScaffold
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class JchuScreenScaffoldTest {
    private val topBar = @Composable { Box(Modifier.fillMaxWidth().height(40.dp)) }
    private val bottomBar = @Composable { Box(Modifier.fillMaxWidth().height(30.dp)) }
    private val insets = WindowInsets(left = 5, top = 11, right = 9, bottom = 13)

    @Test
    fun withTheDefaultsItLaysOutAsMaterial() =
        runComposeUiTest {
            val padding = mutableMapOf<String, PaddingValues>()
            val bounds = mutableMapOf<String, Any>()

            @Composable
            fun Probe(name: String, received: PaddingValues) {
                padding[name] = received
                Box(Modifier.fillMaxSize().onGloballyPositioned { bounds[name] = it.boundsInRoot() })
            }
            setContent {
                Box(Modifier.size(300.dp, 500.dp)) {
                    Scaffold(topBar = topBar, bottomBar = bottomBar, contentWindowInsets = insets) { Probe("material", it) }
                }
                Box(Modifier.size(300.dp, 500.dp)) {
                    JchuScreenScaffold(
                        topBar = topBar,
                        bottomBar = bottomBar,
                        layout = JchuScaffoldLayout(contentWindowInsets = insets)
                    ) { Probe("jchu", it) }
                }
            }
            waitForIdle()

            fun PaddingValues.sides() =
                listOf(
                    calculateLeftPadding(LayoutDirection.Ltr),
                    calculateTopPadding(),
                    calculateRightPadding(LayoutDirection.Ltr),
                    calculateBottomPadding()
                )
            assertEquals(padding.getValue("material").sides(), padding.getValue("jchu").sides())
            assertEquals(40.dp, padding.getValue("jchu").calculateTopPadding())
            assertEquals(bounds["material"], bounds["jchu"])
        }

    @Test
    fun aWideScreenStaysCenteredWithinItsMaximum() =
        runComposeUiTest {
            var left = 0f
            var right = 0f
            setContent {
                Box(Modifier.size(1000.dp, 500.dp)) {
                    JchuScreenScaffold(layout = JchuScaffoldLayout(keepSidesClear = true, maxWidth = 400.dp)) {
                        Box(
                            Modifier.fillMaxSize().onGloballyPositioned {
                                left = it.boundsInRoot().left
                                right = it.boundsInRoot().right
                            }
                        )
                    }
                }
            }
            waitForIdle()
            with(density) {
                assertEquals(300.dp, left.toDp())
                assertEquals(700.dp, right.toDp())
            }
        }

    @Test
    fun theDetailsShowOneStateAtATime() =
        runComposeUiTest {
            var data by mutableStateOf<String?>(null)
            var isLoading by mutableStateOf(true)
            var error by mutableStateOf<String?>(null)
            var errorFirst by mutableStateOf(false)
            setContent {
                JchuDetailsScaffold(
                    data = data,
                    isLoading = isLoading,
                    error = error,
                    errorFirst = errorFirst,
                    onLoading = { Text("loading") },
                    onFailure = { message, _ -> Text("failure:$message") },
                    overlay = { Text("overlay") }
                ) { value, _ -> Text("content:$value") }
            }

            fun shows(text: String) {
                waitForIdle()
                onNodeWithText(text).assertIsDisplayed()
                onNodeWithText("overlay").assertIsDisplayed()
                listOf("loading", "failure", "content").filterNot(text::startsWith).forEach {
                    onAllNodesWithText(it, substring = true).assertCountEquals(0)
                }
            }
            shows("loading")
            isLoading = false
            shows("failure:null")
            data = "old"
            error = "offline"
            shows("content:old")
            errorFirst = true
            shows("failure:offline")
        }
}
