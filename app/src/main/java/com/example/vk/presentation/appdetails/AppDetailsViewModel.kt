package com.example.vk.presentation.appdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vk.domain.appdetails.GetAppDetailsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel @AssistedInject constructor(
    @Assisted private val appId: String,
    private val getAppDetails: GetAppDetailsUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(appId: String): AppDetailsViewModel
    }

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null

    init {
        observeAppDetails()
        loadDetails()
    }

    fun onRetryClick() {
        _state.value = AppDetailsState.Loading
        loadDetails()
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            getAppDetails.toggleWishlist(appId)
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return
        if (current.installState is InstallState.Installed) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
        } else {
            // Состояние меняется сразу, чтобы повторное нажатие отменяло эту джобу, а не запускало вторую.
            updateInstallState(InstallState.Installing(0))
            installJob = viewModelScope.launch {
                try {
                    emulateInstall()
                } catch (e: CancellationException) {
                    updateInstallState(InstallState.NotInstalled)
                    throw e
                }
            }
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 0..100 step 5) {
            delay(150)
            updateInstallState(InstallState.Installing(progress))
        }
        updateInstallState(InstallState.Installed)
    }

    private fun updateInstallState(installState: InstallState) {
        _state.update { state ->
            (state as? AppDetailsState.Content)?.copy(installState = installState) ?: state
        }
    }

    private fun observeAppDetails() {
        viewModelScope.launch {
            getAppDetails.observe(appId)
                .catch { error ->
                    Log.e(TAG, "Подписка на карточку $appId оборвалась", error)
                    _state.value = AppDetailsState.Error
                }
                .collect { appDetails ->
                    _state.update { current ->
                        AppDetailsState.Content(
                            details = appDetails,
                            installState = (current as? AppDetailsState.Content)?.installState
                                ?: InstallState.NotInstalled,
                        )
                    }
                }
        }
    }

    private fun loadDetails() {
        viewModelScope.launch {
            Log.d(TAG, "Загрузка карточки $appId")
            try {
                // Стейт успеха придёт из Flow после записи в БД.
                getAppDetails(appId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Не удалось загрузить карточку $appId", e)
                if (_state.value !is AppDetailsState.Content) {
                    _state.value = AppDetailsState.Error
                }
            }
        }
    }

    private companion object {
        const val TAG = "AppDetailsViewModel"
    }
}
