package com.example.vk.presentation.applist

import com.example.vk.domain.applist.AppSummary

data class AppListState(
    val apps: List<AppSummary> = emptyList(),
    val ratings: Map<String, Float> = emptyMap(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val ratingsLoading: RatingsMode? = null,
    val sequentialTiming: RatingTiming? = null,
    val parallelTiming: RatingTiming? = null,
)

enum class RatingsMode {
    Sequential,
    Parallel,
}

data class RatingTiming(
    val appCount: Int,
    val millis: Long,
)
