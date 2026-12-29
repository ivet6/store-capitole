package com.ivetdev.store

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.ivetdev.store.feature.navigation.AppNavigation
import com.ivetdev.store.feature.products.presentation.ProductsViewModel
import com.ivetdev.store.feature.products.presentation.ProductsViewModelFactory
import com.ivetdev.store.feature.products.presentation.favorites.FavoritesViewModel
import com.ivetdev.store.feature.profile.presentation.ProfileViewModel
import com.ivetdev.store.ui.theme.StoreTheme

class MainActivity : ComponentActivity() {

    private lateinit var productsViewModel: ProductsViewModel
    private lateinit var favoritesViewModel: FavoritesViewModel
    private lateinit var profileViewModel: ProfileViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )

        val appContainer =
            (application as StoreApplication).appContainer

        val productsFactory = ProductsViewModelFactory(
            getProductsUseCase = appContainer.getProductsUseCase,
            observeFavoriteIdsUseCase = appContainer.observeFavoriteIdsUseCase,
            toggleFavoriteUseCase = appContainer.toggleFavoriteUseCase
        )

        productsViewModel = ViewModelProvider(
            this,
            productsFactory
        )[ProductsViewModel::class.java]

        favoritesViewModel = ViewModelProvider(
            this,
            appContainer.favoritesViewModelFactory
        )[FavoritesViewModel::class.java]

        profileViewModel = ViewModelProvider(
            this,
            appContainer.profileViewModelFactory
        )[ProfileViewModel::class.java]


        setContent {
            StoreTheme {
                AppNavigation(
                    viewModel = productsViewModel,
                    favoritesViewModel = favoritesViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
