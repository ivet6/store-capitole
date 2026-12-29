package com.ivetdev.store.core.di

import android.content.Context
import com.ivetdev.store.core.datastore.dataStore
import com.ivetdev.store.core.network.NetworkModule
import com.ivetdev.store.feature.products.data.local.FavoritesLocalDataSource
import com.ivetdev.store.feature.products.data.repository.FavoritesRepositoryImpl
import com.ivetdev.store.feature.products.data.repository.ProductRepositoryImpl
import com.ivetdev.store.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store.feature.products.domain.usecase.ToggleFavoriteUseCase
import com.ivetdev.store.feature.products.presentation.ProductsViewModelFactory
import com.ivetdev.store.feature.products.presentation.favorites.FavoritesViewModelFactory
import com.ivetdev.store.feature.profile.data.repository.ProfileRepositoryImpl
import com.ivetdev.store.feature.profile.domain.usecase.GetUserProfileUseCase
import com.ivetdev.store.feature.profile.presentation.ProfileViewModelFactory

class AppContainer(context: Context) {

    // Products
    private val productApi by lazy {
        NetworkModule.productApi
    }

    private val productRepository by lazy {
        ProductRepositoryImpl(productApi)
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

    val productsViewModelFactory by lazy {
        ProductsViewModelFactory(
            getProductsUseCase = getProductsUseCase,
            observeFavoriteIdsUseCase = observeFavoriteIdsUseCase,
            toggleFavoriteUseCase = toggleFavoriteUseCase
        )
    }

    /**
     * Provides the factory for creating FavoritesViewModel instances.
     */
    val favoritesViewModelFactory by lazy {
        FavoritesViewModelFactory(
            getProductsUseCase = getProductsUseCase,
            observeFavoriteIdsUseCase = observeFavoriteIdsUseCase,
            toggleFavoriteUseCase = toggleFavoriteUseCase
        )
    }

    // Profile
    private val profileApi by lazy {
        NetworkModule.profileApi
    }

    private val profileRepository by lazy {
        ProfileRepositoryImpl(profileApi)
    }

    val getUserProfileUseCase by lazy {
        GetUserProfileUseCase(profileRepository)
    }

    val profileViewModelFactory by lazy {
        ProfileViewModelFactory(
            getUserProfileUseCase = getUserProfileUseCase
        )
    }
}