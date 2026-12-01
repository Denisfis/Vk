package com.example.vk.data.applist

import com.example.vk.data.network.CatalogApi
import com.example.vk.domain.applist.AppListRepository
import com.example.vk.domain.applist.AppSummary
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class AppListRepositoryImpl @Inject constructor(
    private val api: CatalogApi,
    private val mapper: AppMapper,
) : AppListRepository {

    override suspend fun getApps(): List<AppSummary> =
        api.getCatalog().map(mapper::toDomain)

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> = buildMap {
        for (id in ids) {
            put(id, api.getRating(id))
        }
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> = coroutineScope {
        ids.map { id -> async { id to api.getRating(id) } }
            .awaitAll()
            .toMap()
    }
}
