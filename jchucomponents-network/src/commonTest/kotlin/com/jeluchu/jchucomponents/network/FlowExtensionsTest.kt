package com.jeluchu.jchucomponents.network

import com.jeluchu.jchucomponents.network.extensions.flow.flowCollector
import com.jeluchu.jchucomponents.network.extensions.flow.flowResourceCollector
import com.jeluchu.jchucomponents.network.models.Failure
import com.jeluchu.jchucomponents.network.models.Resource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FlowExtensionsTest {
    @Test
    fun flowCollectorCollectsEveryValue() =
        runBlocking {
            val values = mutableListOf<Int>()
            val collected = CompletableDeferred<Unit>()

            flowOf(1, 2, 3).flowCollector(this) {
                values += it
                if (it == 3) collected.complete(Unit)
            }
            collected.await()

            assertEquals(listOf(1, 2, 3), values)
        }

    @Test
    fun flowResourceCollectorDispatchesEveryResourceState() =
        runBlocking {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
            val events = mutableListOf<String>()
            val failure = Failure.CustomError(errorMessage = "Failed")

            flowOf(
                Resource.Loading(),
                Resource.Success("Loaded"),
                Resource.Error<Failure, String>(failure)
            ).flowResourceCollector(
                scope = scope,
                initialValue = Resource.Loading(),
                onLoading = { events += "loading" },
                onSuccess = { events += "success:$it" },
                onFailure = { events += "failure:${it?.message}" }
            )

            assertEquals(
                listOf("loading", "success:Loaded", "failure:Failed"),
                events
            )
            scope.cancel()
        }

    @Test
    fun flowResourceCollectorRepeatsLoadingWhenItComesAgain() =
        runBlocking {
            val events = mutableListOf<String>()

            flowOf<Resource<Failure, String>>(
                Resource.Loading(),
                Resource.Success("Old"),
                Resource.Loading(),
                Resource.Success("New")
            ).flowResourceCollector(
                scope = this,
                initialValue = null,
                onLoading = { events += "loading" },
                onSuccess = { events += "success:$it" },
                onFailure = {}
            ).join()

            assertEquals(listOf("loading", "success:Old", "loading", "success:New"), events)
        }

    @Test
    fun flowResourceCollectorJobCompletesWithTheFlow() =
        runBlocking {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

            val job =
                flowOf<Resource<Failure, String>>(Resource.Success("Loaded")).flowResourceCollector(
                    scope = scope,
                    initialValue = null,
                    onLoading = {},
                    onSuccess = {},
                    onFailure = {}
                )

            assertTrue(job.isCompleted)
            assertTrue(scope.coroutineContext.job.children.none(), "No coroutine may outlive the flow")
            scope.cancel()
        }

    @Test
    fun flowCollectorReportsTheErrorAndKeepsTheScopeAlive() =
        runBlocking {
            val scope = CoroutineScope(Job() + Dispatchers.Unconfined)
            val values = mutableListOf<Int>()
            val errors = mutableListOf<String?>()

            flow {
                emit(1)
                error("Broken")
            }.flowCollector(scope, onError = { errors += it.message }) { values += it }

            assertEquals(listOf(1), values)
            assertEquals(listOf<String?>("Broken"), errors)
            assertTrue(scope.isActive)
            scope.cancel()
        }

    @Test
    fun flowCollectorDoesNotReportCancellation() =
        runBlocking {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
            val errors = mutableListOf<Throwable>()

            flow<Int> { awaitCancellation() }.flowCollector(scope, onError = { errors += it }) {}
            scope.cancel()

            assertTrue(errors.isEmpty())
        }
}
