package com.example.vk.domain.appdetails

import javax.inject.Inject

class GetAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository,
) {
    suspend operator fun invoke(id: String): AppDetails = repository.getAppDetails(id)
}
