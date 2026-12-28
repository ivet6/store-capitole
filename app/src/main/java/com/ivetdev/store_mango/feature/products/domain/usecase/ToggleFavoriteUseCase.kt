package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository

/**
 * Toggles a product's favorite status.
 */
class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {

    suspend operator fun invoke(productId: Int) {
        favoritesRepository.toggleFavorite(productId)
    }
}