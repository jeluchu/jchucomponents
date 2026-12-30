package com.jeluchu.jchucomponents.ui

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberDerivedStateOf
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberMutableDoubleStateOf
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberMutableFloatStateOf
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberMutableIntStateOf
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberMutableLongStateOf
import com.jeluchu.jchucomponents.ui.runtime.remember.rememberMutableStateOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame

@OptIn(ExperimentalTestApi::class)
class RememberStateKeysTest {
    @Test
    fun manyKeysKeepTheStateUntilOneChanges() =
        runComposeUiTest {
            var recompositions by mutableIntStateOf(0)
            var key by mutableIntStateOf(0)
            var states = emptyList<State<*>>()

            setContent {
                recompositions
                states =
                    listOf(
                        rememberMutableIntStateOf(1, 2, 3, key, value = 0),
                        rememberMutableLongStateOf(1, 2, 3, key, value = 0L),
                        rememberMutableFloatStateOf(1, 2, 3, key, value = 0f),
                        rememberMutableDoubleStateOf(1, 2, 3, key, value = 0.0),
                        rememberMutableStateOf(1, 2, 3, key, value = "a"),
                        rememberDerivedStateOf(1, 2, 3, key) { 0 }
                    )
            }
            waitForIdle()
            val first = states

            recompositions++
            waitForIdle()
            first.zip(states).forEach { (before, after) -> assertSame(before, after) }

            key++
            waitForIdle()
            first.zip(states).forEach { (before, after) -> assertNotSame(before, after) }
        }

    @Test
    fun twoKeysNeedNoTypeArgument() =
        runComposeUiTest {
            lateinit var state: MutableIntState
            setContent { state = rememberMutableIntStateOf(key1 = "a", key2 = "b", value = 7) }
            waitForIdle()
            assertEquals(7, state.intValue)
        }
}
