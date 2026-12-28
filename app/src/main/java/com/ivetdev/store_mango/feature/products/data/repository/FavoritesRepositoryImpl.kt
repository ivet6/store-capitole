package com.ivetdev.store_mango.feature.products.data.repository

import com.ivetdev.store_mango.feature.products.data.local.FavoritesLocalDataSource
import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Implements favorite management using local DataStore persistence.
 */
class FavoritesRepositoryImpl(
    private val localDataSource: FavoritesLocalDataSource
) : FavoritesRepository {

    override fun observeFavoriteIds(): Flow<Set<Int>> {
        return localDataSource.observeFavoriteIds()
    }

    override suspend fun toggleFavorite(productId: Int) {
        localDataSource.toggleFavorite(productId)
    }
}