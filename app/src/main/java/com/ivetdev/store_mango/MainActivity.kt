package com.ivetdev.store_mango

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.ivetdev.store_mango.feature.navigation.AppNavigation
import com.ivetdev.store_mango.feature.products.presentation.ProductsViewModel
import com.ivetdev.store_mango.feature.products.presentation.ProductsViewModelFactory
import com.ivetdev.store_mango.feature.products.presentation.favorites.FavoritesViewModel
import com.ivetdev.store_mango.feature.profile.presentation.ProfileViewModel
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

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
            (application as StoreMangoApplication).appContainer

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
            StoremangoTheme {
                AppNavigation(
                    viewModel = productsViewModel,
                    favoritesViewModel = favoritesViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
