package com.example.vk.data.appdetails

import com.example.vk.domain.appdetails.AppDetails
import com.example.vk.domain.applist.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppDetailsEntityMapperTest {

    private val mapper = AppDetailsEntityMapper()

    @Test
    fun toDomain_mapsWishlistFlag() {
        val entity = sampleEntity(isInWishlist = true)

        assertEquals(true, mapper.toDomain(entity).isInWishlist)
        assertEquals(Category.GAME, mapper.toDomain(entity).category)
    }

    @Test
    fun toEntity_mapsWishlistFlag() {
        val details = sampleDetails(isInWishlist = false)

        assertFalse(mapper.toEntity(details).isInWishlist)
        assertEquals("GAME", mapper.toEntity(details).category)
    }

    @Test
    fun roundTrip_preservesWishlist() {
        val details = sampleDetails(isInWishlist = true)

        assertEquals(details, mapper.toDomain(mapper.toEntity(details)))
    }

    private fun sampleDetails(isInWishlist: Boolean) = AppDetails(
        id = "2",
        name = "MindSprint",
        developer = "PlayLab",
        category = Category.GAME,
        ageRating = 12,
        sizeMb = 20f,
        iconUrl = "https://icon/2",
        screenshotUrls = listOf("https://shot/3"),
        description = "Игры для мозга",
        isInWishlist = isInWishlist,
    )

    private fun sampleEntity(isInWishlist: Boolean) = AppDetailsEntity(
        id = "2",
        name = "MindSprint",
        developer = "PlayLab",
        category = "GAME",
        ageRating = 12,
        sizeMb = 20f,
        iconUrl = "https://icon/2",
        screenshotUrls = listOf("https://shot/3"),
        description = "Игры для мозга",
        isInWishlist = isInWishlist,
    )
}
