package com.jeluchu.jchucomponents.network

import com.jeluchu.jchucomponents.network.models.Failure
import com.jeluchu.jchucomponents.network.models.Resource
import com.jeluchu.jchucomponents.network.resource.networkBoundResource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class NetworkBoundResourceTest {
    private fun values(emissions: List<Resource<Failure, String>>) =
        emissions.map { it::class.simpleName to it.data }

    @Test
    fun waitsForTheFetchBeforeEmittingWhenNotEmittingStale() = runBlocking {
        val db = MutableStateFlow<String?>("old")
        val emissions = networkBoundResource(
            query = { db },
            fetch = { "new" },
            dbTransform = { it },
            shouldFetch = { true },
            saveFetchResult = { db.value = it },
        ).take(2).toList()

        assertEquals(listOf("Loading" to null, "Success" to "new"), values(emissions))
    }

    @Test
    fun emitsStoredValueFirstThenTheRefreshedOneWhenEmittingStale() = runBlocking {
        val db = MutableStateFlow<String?>("old")
        val emissions = networkBoundResource(
            query = { db },
            fetch = { "new" },
            dbTransform = { it },
            shouldFetch = { true },
            emitStale = true,
            saveFetchResult = { db.value = it },
        ).take(3).toList()

        assertEquals(
            listOf("Loading" to null, "Success" to "old", "Success" to "new"),
            values(emissions),
        )
    }

    @Test
    fun emitsNothingEarlyWhenTheDatabaseIsEmpty() = runBlocking {
        val db = MutableStateFlow<String?>(null)
        val emissions = networkBoundResource(
            query = { db },
            fetch = { "new" },
            dbTransform = { it },
            shouldFetch = { true },
            emitStale = true,
            saveFetchResult = { db.value = it },
        ).take(2).toList()

        assertEquals(listOf("Loading" to null, "Success" to "new"), values(emissions))
    }

    @Test
    fun keepsStoredValueInTheErrorWhenTheRefreshFails() = runBlocking {
        val db = MutableStateFlow<String?>("old")
        val emissions = networkBoundResource<String, String>(
            query = { db },
            fetch = { throw IOException("offline") },
            dbTransform = { it },
            shouldFetch = { true },
            emitStale = true,
            saveFetchResult = { db.value = it },
        ).take(3).toList()

        assertEquals("old", emissions[1].data)
        val error = assertIs<Resource.Error<Failure, String>>(emissions[2])
        assertEquals("old", error.data)
    }

    @Test
    fun doesNotFetchWhenShouldFetchIsFalse() = runBlocking {
        val db = MutableStateFlow<String?>("stored")
        var fetched = false
        val emissions = networkBoundResource(
            query = { db },
            fetch = { fetched = true; "new" },
            dbTransform = { it },
            shouldFetch = { false },
            emitStale = true,
            saveFetchResult = { db.value = it },
        ).take(2).toList()

        assertEquals(false, fetched)
        assertEquals(listOf("Loading" to null, "Success" to "stored"), values(emissions))
    }
}
