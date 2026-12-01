package com.example.vk.domain.applist

import javax.inject.Inject

class LoadAppRatingsUseCase @Inject constructor(
    private val repository: AppListRepository,
) {
    suspend fun sequentially(ids: List<String>): Map<String, Float> =
        repository.loadRatingsSequentially(ids)

    suspend fun inParallel(ids: List<String>): Map<String, Float> =
        repository.loadRatingsInParallel(ids)
}
