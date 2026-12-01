package com.example.vk.data.applist

import com.example.vk.domain.applist.AppSummary
import com.example.vk.domain.applist.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class AppMapperTest {

    private val mapper = AppMapper()

    @Test
    fun toDomain_mapsAllFieldsAndRussianCategory() {
        val dto = AppDto(
            id = "1",
            name = "QuickNote",
            description = "Заметки",
            category = "Производительность",
            iconUrl = "https://icon/1",
        )

        assertEquals(
            AppSummary(
                id = "1",
                name = "QuickNote",
                description = "Заметки",
                category = Category.PRODUCTIVITY,
                iconUrl = "https://icon/1",
            ),
            mapper.toDomain(dto),
        )
    }

    @Test
    fun toDomain_mapsCategoryByEnumNameIgnoringCase() {
        val dto = AppDto(id = "1", name = "MindSprint", category = "game")

        assertEquals(Category.GAME, mapper.toDomain(dto).category)
    }

    @Test
    fun toDomain_unknownCategoryBecomesApp() {
        val dto = AppDto(id = "1", name = "FitRiver", category = "Здоровье и фитнес")

        assertEquals(Category.APP, mapper.toDomain(dto).category)
    }

    @Test
    fun toDto_mapsAllFieldsAndWritesEnumName() {
        val app = AppSummary(
            id = "2",
            name = "GymMate",
            description = "Тренировки",
            category = Category.HEALTH,
            iconUrl = "https://icon/2",
        )

        assertEquals(
            AppDto(
                id = "2",
                name = "GymMate",
                description = "Тренировки",
                category = "HEALTH",
                iconUrl = "https://icon/2",
            ),
            mapper.toDto(app),
        )
    }

    @Test
    fun roundTrip_preservesDomainModel() {
        val app = AppSummary(
            id = "3",
            name = "BookNest",
            description = "Библиотека",
            category = Category.BOOKS,
            iconUrl = "https://icon/3",
        )

        assertEquals(app, mapper.toDomain(mapper.toDto(app)))
    }
}
