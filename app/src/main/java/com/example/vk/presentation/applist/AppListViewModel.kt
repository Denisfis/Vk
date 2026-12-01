package com.example.vk.presentation.applist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vk.domain.applist.GetAppListUseCase
import com.example.vk.domain.applist.LoadAppRatingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.system.measureTimeMillis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AppListViewModel @Inject constructor(
    // Hilt собирает UseCase сам: внутри него AppListRepository, вместо которого подставляется AppListRepositoryImpl
    private val getAppList: GetAppListUseCase,
    private val loadAppRatings: LoadAppRatingsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AppListState())
    val state: StateFlow<AppListState> = _state.asStateFlow()

    // Channel отдаёт каждое событие ровно одному подписчику, поэтому
    // после поворота экрана snackbar не покажется повторно.
    private val _events = Channel<AppListEvent>(Channel.BUFFERED)
    val events: Flow<AppListEvent> = _events.receiveAsFlow()

    init {
        // ViewModel переживает поворот экрана, поэтому загрузка выполняется один раз
        loadApps()
    }

    fun onToolbarClick() {
        viewModelScope.launch { _events.send(AppListEvent.ShowToolbarSnackbar) }
    }

    fun onRetryClick() {
        loadApps()
    }

    fun onLoadRatingsSequentially() {
        loadRatings(RatingsMode.Sequential)
    }

    fun onLoadRatingsInParallel() {
        loadRatings(RatingsMode.Parallel)
    }

    private fun loadRatings(mode: RatingsMode) {
        val ids = _state.value.apps.map { it.id }
        if (ids.isEmpty() || _state.value.ratingsLoading != null) return
        _state.update { it.copy(ratingsLoading = mode) }
        viewModelScope.launch {
            try {
                var ratings = emptyMap<String, Float>()
                val millis = measureTimeMillis {
                    ratings = when (mode) {
                        RatingsMode.Sequential -> loadAppRatings.sequentially(ids)
                        RatingsMode.Parallel -> loadAppRatings.inParallel(ids)
                    }
                }
                Log.d(TAG, "Рейтинги $mode для ${ids.size} приложений: $millis мс")
                val timing = RatingTiming(appCount = ids.size, millis = millis)
                _state.update {
                    it.copy(
                        ratings = ratings,
                        ratingsLoading = null,
                        sequentialTiming = if (mode == RatingsMode.Sequential) timing else it.sequentialTiming,
                        parallelTiming = if (mode == RatingsMode.Parallel) timing else it.parallelTiming,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Не удалось загрузить рейтинги", e)
                _state.update { it.copy(ratingsLoading = null) }
            }
        }
    }

    private fun loadApps() {
        _state.update { it.copy(isLoading = true, isError = false) }
        viewModelScope.launch {
            Log.d(TAG, "Загрузка списка приложений")
            try {
                val apps = getAppList()
                _state.update { it.copy(apps = apps, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Не удалось загрузить каталог", e)
                _state.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }

    private companion object {
        const val TAG = "AppListViewModel"
    }
}
