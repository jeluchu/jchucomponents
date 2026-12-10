package com.jeluchu.jchucomponents.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** What a [JchuWebView] is showing and the actions on it. */
@Stable
class JchuWebViewState {
    /** Address of the page on screen; follows redirects and navigation. */
    var url by mutableStateOf("")
        internal set

    /** Title of the page, `null` until it has one. */
    var title by mutableStateOf<String?>(null)
        internal set

    var isLoading by mutableStateOf(false)
        internal set

    /** Load progress from 0 to 1. */
    var progress by mutableStateOf(0f)
        internal set

    var canGoBack by mutableStateOf(false)
        internal set

    /** True when the page itself could not be loaded; [reload] tries again. */
    var hasError by mutableStateOf(false)
        internal set

    internal var controller: WebController? = null

    /** Goes to the previous page of the history, if there is one. */
    fun goBack() {
        controller?.goBack()
    }

    fun reload() {
        hasError = false
        controller?.reload()
    }
}

@Composable
fun rememberJchuWebViewState(): JchuWebViewState = remember { JchuWebViewState() }

internal interface WebController {
    fun goBack()

    fun reload()
}
