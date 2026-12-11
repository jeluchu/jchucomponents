package com.jeluchu.jchucomponents.navigation3

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * A web page as a destination of the back stack. See [NavigateToWeb].
 *
 * @param title Fixed title of the screen; the one of the page when `null`.
 */
@Serializable
data class JchuWebRoute(
    val url: String,
    val title: String? = null,
) : NavKey
