/*
 *
 *  Copyright 2022 Jeluchu
 *
 */

package com.jeluchu.jchucomponents.foundation.coroutines

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun noCrash(
    enableLog: Boolean = true,
    func: () -> Unit
): String? =
    runCatching {
        func()
        null
    }.getOrElse {
        if (enableLog) {
            it.printStackTrace()
        }
        it.message
    }

/** Launches [func] on the main thread, in a scope of its own: cancel the returned job to stop it. */
fun doOnUI(
    enableLog: Boolean = true,
    onLog: (text: String) -> Unit = {},
    func: suspend () -> Unit
) = CoroutineScope(Dispatchers.Main).launch {
    noCrashSuspend(enableLog) { func() }?.also { onLog(it) }
}

/**
 * Launches [func] in the background on [Dispatchers.Default], not on the main thread despite its name; for that use
 * [doOnUI]. It runs in a scope of its own: cancel the returned job to stop it.
 */
fun doOnMain(
    enableLog: Boolean = true,
    onLog: (text: String) -> Unit = {},
    func: suspend () -> Unit
) = CoroutineScope(Dispatchers.Default).launch {
    noCrashSuspend(enableLog) { func() }?.also { onLog(it) }
}

suspend fun noCrashSuspend(
    enableLog: Boolean = true,
    func: suspend () -> Unit
): String? =
    runCatchingCancellable {
        func()
        null
    }.getOrElse {
        if (enableLog) {
            it.printStackTrace()
        }
        it.message
    }
