package com.example.vk.data

import com.example.vk.data.appdetails.AppDetailsDto
import com.example.vk.data.appdetails.AppDetailsMapper
import com.example.vk.data.appdetails.AppDetailsRepositoryImpl
import com.example.vk.data.applist.AppDto
import com.example.vk.data.applist.AppListRepositoryImpl
import com.example.vk.data.applist.AppMapper
import com.example.vk.domain.applist.AppSummary
import com.example.vk.domain.applist.Category
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AppRepositoriesTest {

    private val quickNote = AppDto(
        id = "1",
        name = "QuickNote",
        description = "Заметки",
        category = "Производительность",
        iconUrl = "https://icon/1",
    )
    private val mindSprint = AppDto(
        id = "2",
        name = "MindSprint",
        description = "Игры",
        category = "GAME",
        iconUrl = "https://icon/2",
    )

    @Test
    fun getApps_mapsCatalogInServerOrder() = runBlocking {
        val repository = AppListRepositoryImpl(
            FakeCatalogApi(catalog = listOf(quickNote, mindSprint)),
            AppMapper(),
        )

        assertEquals(
            listOf(
                AppSummary("1", "QuickNote", "Заметки", Category.PRODUCTIVITY, "https://icon/1"),
                AppSummary("2", "MindSprint", "Игры", Category.GAME, "https://icon/2"),
            ),
            repository.getApps(),
        )
    }

    @Test
    fun getApps_returnsEmptyListWhenCatalogIsEmpty() = runBlocking {
        val repository = AppListRepositoryImpl(FakeCatalogApi(), AppMapper())

        assertTrue(repository.getApps().isEmpty())
    }

    @Test
    fun getApps_propagatesApiError() {
        val repository = AppListRepositoryImpl(
            FakeCatalogApi(catalogError = IllegalStateException("network")),
            AppMapper(),
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.getApps() }
        }
    }

    @Test
    fun getAppDetails_requestsIdAndMapsDto() = runBlocking {
        val api = FakeCatalogApi(
            details = mapOf(
                "1" to AppDetailsDto(
                    id = "1",
                    name = "QuickNote",
                    developer = "QuickSoft",
                    category = "Производительность",
                    ageRating = 3,
                    size = 8.5,
                    iconUrl = "https://icon/1",
                    screenshots = listOf("https://shot/1"),
                    description = "Заметки",
                ),
            ),
        )
        val repository = AppDetailsRepositoryImpl(api, AppDetailsMapper())

        val details = repository.getAppDetails("1")

        assertEquals("1", api.lastDetailsId)
        assertEquals("QuickSoft", details.developer)
        assertEquals(Category.PRODUCTIVITY, details.category)
        assertEquals(8.5f, details.sizeMb)
        assertEquals(listOf("https://shot/1"), details.screenshotUrls)
    }

    @Test
    fun getAppDetails_propagatesApiError() {
        val repository = AppDetailsRepositoryImpl(
            FakeCatalogApi(detailsError = IllegalStateException("missing")),
            AppDetailsMapper(),
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.getAppDetails("1") }
        }
    }

    @Test
    fun loadRatingsSequentially_returnsRatingsInRequestOrder() = runBlocking {
        val api = FakeCatalogApi(ratings = mapOf("1" to 4.2f, "2" to 3.5f))
        val repository = AppListRepositoryImpl(api, AppMapper())

        val ratings = repository.loadRatingsSequentially(listOf("1", "2"))

        assertEquals(mapOf("1" to 4.2f, "2" to 3.5f), ratings)
        assertEquals(listOf("1", "2"), api.ratingCalls)
    }

    @Test
    fun loadRatingsInParallel_returnsRatingForEveryId() = runBlocking {
        val api = FakeCatalogApi(ratings = mapOf("1" to 4.2f, "2" to 3.5f))
        val repository = AppListRepositoryImpl(api, AppMapper())

        val ratings = repository.loadRatingsInParallel(listOf("2", "1"))

        assertEquals(mapOf("2" to 3.5f, "1" to 4.2f), ratings)
        assertEquals(setOf("1", "2"), api.ratingCalls.toSet())
    }

    @Test
    fun loadRatings_emptyIdsReturnEmptyMap() = runBlocking {
        val api = FakeCatalogApi()
        val repository = AppListRepositoryImpl(api, AppMapper())

        assertTrue(repository.loadRatingsSequentially(emptyList()).isEmpty())
        assertTrue(repository.loadRatingsInParallel(emptyList()).isEmpty())
        assertTrue(api.ratingCalls.isEmpty())
    }
}
