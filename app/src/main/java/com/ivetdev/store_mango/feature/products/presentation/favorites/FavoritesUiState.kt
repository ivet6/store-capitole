package com.ivetdev.store_mango.feature.products.presentation.favorites

import com.ivetdev.store_mango.feature.products.domain.model.Product

/**
 * Represents the UI states of the favorites screen.
 */
sealed interface FavoritesUiState {

    /**
     * Favorites are being loaded.
     */
    data object Loading : FavoritesUiState

    /**
     * Favorites were loaded successfully.
     */
    data class Success(
        val products: List<Product>
    ) : FavoritesUiState

    /**
     * No favorite products are available.
     */
    data object Empty : FavoritesUiState

    /**
     * An error occurred while loading favorites.
     */
    data object Error : FavoritesUiState
}
