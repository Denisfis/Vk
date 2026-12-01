package com.example.vk.data.applist

import com.example.vk.data.appdetails.AppDetailsDto
import com.example.vk.data.network.CatalogApi
import kotlin.system.measureTimeMillis
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppListRepositoryImplTest {

    private val api = object : CatalogApi {
        override suspend fun getCatalog(): List<AppDto> = emptyList()

        override suspend fun getAppDetails(id: String): AppDetailsDto = error("not used")
    }

    private val repository = AppListRepositoryImpl(api, AppMapper())

    @Test
    fun sequentialRatingsTakeLongerThanParallel() = runBlocking {
        val ids = List(APP_COUNT) { index -> "app-$index" }

        lateinit var sequential: Map<String, Float>
        val sequentialMs = measureTimeMillis {
            sequential = repository.loadRatingsSequentially(ids)
        }
        lateinit var parallel: Map<String, Float>
        val parallelMs = measureTimeMillis {
            parallel = repository.loadRatingsInParallel(ids)
        }

        println("ratings sequential=$sequentialMs ms parallel=$parallelMs ms count=$APP_COUNT")

        assertEquals(ids.toSet(), sequential.keys)
        assertEquals(ids.toSet(), parallel.keys)
        assertTrue(sequential.values.all { it in 3f..5f })
        assertTrue(parallel.values.all { it in 3f..5f })
        assertTrue("sequential=$sequentialMs", sequentialMs > APP_COUNT * 1_400L)
        assertTrue("parallel=$parallelMs", parallelMs < 6_000L)
        assertTrue(parallelMs * 3 < sequentialMs)
    }

    private companion object {
        const val APP_COUNT = 12
    }
}
