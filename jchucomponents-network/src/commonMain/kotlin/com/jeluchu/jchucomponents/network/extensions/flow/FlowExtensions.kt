package com.jeluchu.jchucomponents.network.extensions.flow

import com.jeluchu.jchucomponents.network.models.Failure
import com.jeluchu.jchucomponents.network.models.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

/**
 * Collects this flow in [scope], passing every value to [onExecute].
 *
 * An exception thrown by the flow or by [onExecute] ends the collection and goes to [onError], which prints it by
 * default. Cancelling [scope] is not an error.
 */
fun <T> Flow<T>.flowCollector(
    scope: CoroutineScope,
    onError: (Throwable) -> Unit = { it.printStackTrace() },
    onExecute: (T) -> Unit
) {
    scope.launch {
        try {
            collect { onExecute(it) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Throwable) {
            onError(error)
        }
    }
}

/**
 * Collects this flow in [scope] and dispatches every [Resource] to its callback.
 *
 * [onLoading] is called once when the collection starts; a leading [Resource.Loading] does not repeat it, a later one
 * does. The returned job completes when the flow does.
 *
 * @param initialValue Not used. Kept so existing calls keep compiling.
 */
fun <T, S> Flow<Resource<Failure, T>>.flowResourceCollector(
    @Suppress("UNUSED_PARAMETER") initialValue: S,
    scope: CoroutineScope,
    onLoading: () -> Unit,
    onSuccess: (T?) -> Unit,
    onFailure: (Failure?) -> Unit
): Job {
    var isFirst = true
    return onStart { onLoading() }
        .onEach {
            when (it) {
                is Resource.Success -> onSuccess(it.data)
                is Resource.Loading -> if (!isFirst) onLoading()
                is Resource.Error -> onFailure(it.error)
            }
            isFirst = false
        }.launchIn(scope)
}
