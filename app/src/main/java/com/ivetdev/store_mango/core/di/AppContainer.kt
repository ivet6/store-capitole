package com.ivetdev.store_mango.core.di

import android.content.Context
import com.ivetdev.store_mango.core.datastore.dataStore
import com.ivetdev.store_mango.feature.products.data.local.FavoritesLocalDataSource
import com.ivetdev.store_mango.feature.products.data.repository.FavoritesRepositoryImpl
import com.ivetdev.store_mango.feature.products.data.repository.ProductRepositoryImpl
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ToggleFavoriteUseCase

class AppContainer(context: Context) {

    // Products
    private val productRepository by lazy {
        ProductRepositoryImpl()
    }

    val getProductsUseCase by lazy {
        GetProductsUseCase(productRepository)
    }

    // Favorites
    private val favoritesLocalDataSource by lazy {
        FavoritesLocalDataSource(context.dataStore)
    }

    private val favoritesRepository by lazy {
        FavoritesRepositoryImpl(favoritesLocalDataSource)
    }

    val observeFavoriteIdsUseCase by lazy {
        ObserveFavoriteIdsUseCase(favoritesRepository)
    }

    val toggleFavoriteUseCase by lazy {
        ToggleFavoriteUseCase(favoritesRepository)
    }
}