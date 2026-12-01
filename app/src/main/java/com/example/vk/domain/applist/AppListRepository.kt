package com.example.vk.domain.applist

interface AppListRepository {
    suspend fun getApps(): List<AppSummary>

    /** Рейтинг каждого приложения запрашивается только после предыдущего. */
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>

    /** Рейтинги всех приложений запрашиваются одновременно. */
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
}
