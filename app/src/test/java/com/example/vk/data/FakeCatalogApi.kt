package com.example.vk.data

import com.example.vk.data.appdetails.AppDetailsDto
import com.example.vk.data.applist.AppDto
import com.example.vk.data.network.CatalogApi

/** Подмена сети: ответы задаются в тесте, задержки getRating нет. */
class FakeCatalogApi(
    private val catalog: List<AppDto> = emptyList(),
    private val details: Map<String, AppDetailsDto> = emptyMap(),
    private val ratings: Map<String, Float> = emptyMap(),
    private val catalogError: Throwable? = null,
    private val detailsError: Throwable? = null,
    private val ratingError: Throwable? = null,
) : CatalogApi {

    val ratingCalls = mutableListOf<String>()
    var lastDetailsId: String? = null

    override suspend fun getCatalog(): List<AppDto> {
        catalogError?.let { throw it }
        return catalog
    }

    override suspend fun getAppDetails(id: String): AppDetailsDto {
        lastDetailsId = id
        detailsError?.let { throw it }
        return details.getValue(id)
    }

    override suspend fun getRating(id: String): Float {
        ratingCalls += id
        ratingError?.let { throw it }
        return ratings.getValue(id)
    }
}
