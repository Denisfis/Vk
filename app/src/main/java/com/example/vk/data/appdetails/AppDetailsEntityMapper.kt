package com.example.vk.data.appdetails

import com.example.vk.data.applist.toCategory
import com.example.vk.domain.appdetails.AppDetails
import javax.inject.Inject

class AppDetailsEntityMapper @Inject constructor() {

    fun toDomain(entity: AppDetailsEntity): AppDetails = AppDetails(
        id = entity.id,
        name = entity.name,
        developer = entity.developer,
        category = entity.category.toCategory(),
        ageRating = entity.ageRating,
        sizeMb = entity.sizeMb,
        iconUrl = entity.iconUrl,
        screenshotUrls = entity.screenshotUrls,
        description = entity.description,
        isInWishlist = entity.isInWishlist,
    )

    fun toEntity(details: AppDetails): AppDetailsEntity = AppDetailsEntity(
        id = details.id,
        name = details.name,
        developer = details.developer,
        category = details.category.name,
        ageRating = details.ageRating,
        sizeMb = details.sizeMb,
        iconUrl = details.iconUrl,
        screenshotUrls = details.screenshotUrls,
        description = details.description,
        isInWishlist = details.isInWishlist,
    )
}
