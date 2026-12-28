package com.ivetdev.store_mango.feature.products.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Handles local persistence of favorite product IDs using Preferences DataStore.
 */
class FavoritesLocalDataSource(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val FAVORITE_PRODUCT_IDS =
            stringSetPreferencesKey("favorite_product_ids")
    }

    /**
     * Observes the IDs of all favorite products.
     */
    fun observeFavoriteIds(): Flow<Set<Int>> {
        return dataStore.data.map { preferences ->
            preferences[FAVORITE_PRODUCT_IDS]
                .orEmpty()
                .mapNotNull(String::toIntOrNull)
                .toSet()
        }
    }

    /**
     * Adds or removes a product from favorites.
     */
    suspend fun toggleFavorite(productId: Int) {
        dataStore.edit { preferences ->
            val favoriteIds = preferences[FAVORITE_PRODUCT_IDS]
                .orEmpty()
                .toMutableSet()

            val id = productId.toString()

            if (id in favoriteIds) {
                favoriteIds.remove(id)
            } else {
                favoriteIds.add(id)
            }

            preferences[FAVORITE_PRODUCT_IDS] = favoriteIds
        }
    }
}