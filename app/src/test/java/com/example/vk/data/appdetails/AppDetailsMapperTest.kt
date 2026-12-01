package com.example.vk.data.appdetails

import com.example.vk.domain.appdetails.AppDetails
import com.example.vk.domain.applist.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class AppDetailsMapperTest {

    private val mapper = AppDetailsMapper()

    @Test
    fun toDomain_mapsAllFields() {
        val dto = AppDetailsDto(
            id = "1",
            name = "QuickNote",
            developer = "QuickSoft",
            category = "Производительность",
            ageRating = 3,
            size = 8.5,
            iconUrl = "https://icon/1",
            screenshots = listOf("https://shot/1", "https://shot/2"),
            description = "Заметки",
        )

        assertEquals(
            AppDetails(
                id = "1",
                name = "QuickNote",
                developer = "QuickSoft",
                category = Category.PRODUCTIVITY,
                ageRating = 3,
                sizeMb = 8.5f,
                iconUrl = "https://icon/1",
                screenshotUrls = listOf("https://shot/1", "https://shot/2"),
                description = "Заметки",
            ),
            mapper.toDomain(dto),
        )
    }

    @Test
    fun toDomain_nullScreenshotsBecomeEmptyList() {
        val dto = AppDetailsDto(id = "1", name = "QuickNote", screenshots = null)

        assertEquals(emptyList<String>(), mapper.toDomain(dto).screenshotUrls)
    }

    @Test
    fun toDomain_unknownCategoryBecomesApp() {
        val dto = AppDetailsDto(id = "1", name = "FitRiver", category = "Здоровье и фитнес")

        assertEquals(Category.APP, mapper.toDomain(dto).category)
    }

    @Test
    fun toDto_mapsAllFieldsAndWritesEnumName() {
        val details = sampleDetails()

        assertEquals(
            AppDetailsDto(
                id = "2",
                name = "MindSprint",
                developer = "PlayLab",
                category = "GAME",
                ageRating = 12,
                size = 20.0,
                iconUrl = "https://icon/2",
                screenshots = listOf("https://shot/3"),
                description = "Игры для мозга",
            ),
            mapper.toDto(details),
        )
    }

    @Test
    fun roundTrip_preservesDomainModel() {
        val details = sampleDetails()

        assertEquals(details, mapper.toDomain(mapper.toDto(details)))
    }

    private fun sampleDetails() = AppDetails(
        id = "2",
        name = "MindSprint",
        developer = "PlayLab",
        category = Category.GAME,
        ageRating = 12,
        sizeMb = 20f,
        iconUrl = "https://icon/2",
        screenshotUrls = listOf("https://shot/3"),
        description = "Игры для мозга",
    )
}
