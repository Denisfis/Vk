package com.example.vk.data.appdetails

import com.example.vk.data.network.CatalogApi
import com.example.vk.domain.appdetails.AppDetails
import com.example.vk.domain.appdetails.AppDetailsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull

class AppDetailsRepositoryImpl @Inject constructor(
    private val api: CatalogApi,
    private val mapper: AppDetailsMapper,
    private val entityMapper: AppDetailsEntityMapper,
    private val appDetailsDao: AppDetailsDao,
) : AppDetailsRepository {

    override suspend fun getAppDetails(id: String): AppDetails {
        val fromNetwork = mapper.toDomain(api.getAppDetails(id))
        val savedWishlist = appDetailsDao.getAppDetails(id).first()?.isInWishlist ?: false
        val entity = entityMapper.toEntity(fromNetwork.copy(isInWishlist = savedWishlist))
        appDetailsDao.insert(entity)
        return entityMapper.toDomain(entity)
    }

    override fun observeAppDetails(id: String): Flow<AppDetails> {
        return appDetailsDao.getAppDetails(id)
            .mapNotNull { entity -> entity?.let(entityMapper::toDomain) }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }
}
