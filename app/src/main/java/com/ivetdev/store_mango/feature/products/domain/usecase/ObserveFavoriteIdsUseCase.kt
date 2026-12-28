package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Observes the IDs of all favorite products.
 */
class ObserveFavoriteIdsUseCase(
    private val favoritesRepository: FavoritesRepository
) {

    operator fun invoke(): Flow<Set<Int>> {
        return favoritesRepository.observeFavoriteIds()
    }
}