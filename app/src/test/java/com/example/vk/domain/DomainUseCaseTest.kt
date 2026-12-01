package com.example.vk.domain

import com.example.vk.domain.appdetails.AppDetails
import com.example.vk.domain.appdetails.AppDetailsRepository
import com.example.vk.domain.appdetails.GetAppDetailsUseCase
import com.example.vk.domain.applist.AppListRepository
import com.example.vk.domain.applist.AppSummary
import com.example.vk.domain.applist.Category
import com.example.vk.domain.applist.GetAppListUseCase
import com.example.vk.domain.applist.LoadAppRatingsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainUseCaseTest {

    private val apps = listOf(
        AppSummary("1", "QuickNote", "Заметки", Category.PRODUCTIVITY, "https://icon/1"),
    )
    private val details = AppDetails(
        id = "1",
        name = "QuickNote",
        developer = "QuickSoft",
        category = Category.PRODUCTIVITY,
        ageRating = 3,
        sizeMb = 8.5f,
        iconUrl = "https://icon/1",
        screenshotUrls = emptyList(),
        description = "Заметки",
    )

    @Test
    fun getAppList_returnsRepositoryResult() = runBlocking {
        val useCase = GetAppListUseCase(FakeAppListRepository(apps = apps))

        assertEquals(apps, useCase())
    }

    @Test
    fun getAppList_returnsEmptyList() = runBlocking {
        val useCase = GetAppListUseCase(FakeAppListRepository())

        assertTrue(useCase().isEmpty())
    }

    @Test
    fun getAppList_propagatesRepositoryError() {
        val useCase = GetAppListUseCase(FakeAppListRepository(error = IllegalStateException("down")))

        assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase() }
        }
    }

    @Test
    fun getAppDetails_passesIdToRepository() = runBlocking {
        val repository = FakeAppDetailsRepository(details)
        val useCase = GetAppDetailsUseCase(repository)

        assertEquals(details, useCase("1"))
        assertEquals("1", repository.lastId)
    }

    @Test
    fun observeAppDetails_returnsRepositoryFlow() = runBlocking {
        val useCase = GetAppDetailsUseCase(FakeAppDetailsRepository(details))

        assertEquals(details, useCase.observe("1").first())
    }

    @Test
    fun toggleWishlist_delegatesToRepository() = runBlocking {
        val repository = FakeAppDetailsRepository(details)
        val useCase = GetAppDetailsUseCase(repository)

        useCase.toggleWishlist("1")

        assertEquals("1", repository.toggledId)
    }

    @Test
    fun getAppDetails_propagatesRepositoryError() {
        val useCase = GetAppDetailsUseCase(
            FakeAppDetailsRepository(details, error = IllegalStateException("missing")),
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase("1") }
        }
    }

    @Test
    fun loadRatingsSequentially_returnsRepositoryMap() = runBlocking {
        val repository = FakeAppListRepository(ratings = mapOf("1" to 4.2f, "2" to 3.0f))
        val useCase = LoadAppRatingsUseCase(repository)

        assertEquals(mapOf("1" to 4.2f, "2" to 3.0f), useCase.sequentially(listOf("1", "2")))
        assertEquals(listOf("1", "2"), repository.sequentialIds)
    }

    @Test
    fun loadRatingsInParallel_returnsRepositoryMap() = runBlocking {
        val repository = FakeAppListRepository(ratings = mapOf("1" to 4.2f))
        val useCase = LoadAppRatingsUseCase(repository)

        assertEquals(mapOf("1" to 4.2f), useCase.inParallel(listOf("1")))
        assertEquals(listOf("1"), repository.parallelIds)
    }
}

private class FakeAppListRepository(
    private val apps: List<AppSummary> = emptyList(),
    private val ratings: Map<String, Float> = emptyMap(),
    private val error: Throwable? = null,
) : AppListRepository {

    var sequentialIds: List<String>? = null
    var parallelIds: List<String>? = null

    override suspend fun getApps(): List<AppSummary> {
        error?.let { throw it }
        return apps
    }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        sequentialIds = ids
        error?.let { throw it }
        return ids.associateWith { ratings.getValue(it) }
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> {
        parallelIds = ids
        error?.let { throw it }
        return ids.associateWith { ratings.getValue(it) }
    }
}

private class FakeAppDetailsRepository(
    private val details: AppDetails,
    private val error: Throwable? = null,
) : AppDetailsRepository {

    var lastId: String? = null
    var toggledId: String? = null

    override suspend fun getAppDetails(id: String): AppDetails {
        lastId = id
        error?.let { throw it }
        return details
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> = flowOf(details)

    override suspend fun toggleWishlist(id: String) {
        toggledId = id
    }
}
