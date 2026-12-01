package com.example.vk.domain.appdetails

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository,
) {
    suspend operator fun invoke(id: String): AppDetails = repository.getAppDetails(id)

    fun observe(id: String): Flow<AppDetails> = repository.observeAppDetails(id)

    suspend fun toggleWishlist(id: String) = repository.toggleWishlist(id)
}
