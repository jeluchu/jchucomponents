package com.jeluchu.jchucomponents.network.resource

import com.jeluchu.jchucomponents.network.extensions.toFailure
import com.jeluchu.jchucomponents.network.models.Failure
import com.jeluchu.jchucomponents.network.models.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException

/**
 * Single source of truth: the database is what callers read, the network only refreshes it.
 *
 * When [shouldFetch] is `false` the stored value is emitted as is. When it is `true` the data is
 * fetched and saved, then the database is emitted again.
 *
 * With [emitStale] set, whatever is already stored is emitted as [Resource.Success] *before* the
 * refresh starts (stale-while-revalidate), so a screen can paint with the old data and animate to
 * the new one instead of waiting on the network. Nothing is emitted early when the database is
 * empty. If the refresh fails, the stored data still comes back inside [Resource.Error].
 */
inline fun <ResultType, RequestType> networkBoundResource(
    crossinline query: () -> Flow<ResultType?>,
    crossinline fetch: suspend () -> RequestType,
    crossinline dbTransform: (ResultType) -> RequestType,
    crossinline shouldFetch: suspend () -> Boolean = { true },
    emitStale: Boolean = false,
    crossinline saveFetchResult: suspend (RequestType) -> Unit
) = flow {
    emit(value = Resource.Loading())

    val flow =
        if (shouldFetch()) {
            if (emitStale) {
                val stale = try {
                    query().firstOrNull()?.let(dbTransform)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    null
                }
                if (stale != null) emit(value = Resource.Success(data = stale))
            }
            try {
                saveFetchResult(fetch())
                query().mapToResource(transform = dbTransform)
            } catch (exception: IOException) {
                query().mapToResource(
                    transform = dbTransform,
                    failure = exception.toFailure()
                )
            } catch (error: Exception) {
                query().mapToResource(
                    transform = dbTransform,
                    failure = error.toFailure()
                )
            }
        } else {
            query().mapToResource(dbTransform)
        }

    emitAll(flow)
}

inline fun <RequestType> networkResource(
    crossinline fetch: suspend () -> RequestType,
    crossinline shouldFetch: () -> Boolean = { true }
) = flow {
    emit(value = Resource.Loading())

    if (shouldFetch()) {
        try {
            emit(value = Resource.Success(data = fetch()))
        } catch (exception: IOException) {
            emit(value = Resource.Error(error = exception.toFailure()))
        } catch (error: Exception) {
            emit(value = Resource.Error(error = error.toFailure()))
        }
    } else {
        emit(value = Resource.Error(error = Failure.NetworkConnection(errorMessage = "Fetch skipped")))
    }
}

inline fun <ResultType, RequestType> Flow<ResultType?>.mapToResource(
    crossinline transform: (ResultType) -> RequestType,
    failure: Failure? = null
): Flow<Resource<Failure, RequestType>> =
    map { result ->
        val data = result?.let(block = transform)

        when {
            failure != null -> Resource.Error(error = failure, data = data)
            data != null -> Resource.Success(data = data)
            else -> Resource.Error(error = Failure.DatabaseError())
        }
    }.catch { exception ->
        if (exception is CancellationException) throw exception
        emit(value = Resource.Error(error = exception.toFailure()))
    }
