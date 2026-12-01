package com.example.vk.presentation.appdetails

import com.example.vk.domain.appdetails.AppDetails

sealed interface AppDetailsState {
    data object Loading : AppDetailsState
    data object Error : AppDetailsState
    data class Content(
        val details: AppDetails,
        val installState: InstallState = InstallState.NotInstalled,
    ) : AppDetailsState
}

sealed interface InstallState {
    data object NotInstalled : InstallState
    data class Installing(val progress: Int) : InstallState
    data object Installed : InstallState
}
