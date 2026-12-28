package com.ivetdev.store_mango.feature.products.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Defines the contract for managing favorite products.
 */
interface FavoritesRepository {

    /**
     * Observes the IDs of favorite products.
     */
    fun observeFavoriteIds(): Flow<Set<Int>>

    /**
     * Adds or removes a product from favorites.
     */
    suspend fun toggleFavorite(productId: Int)
}