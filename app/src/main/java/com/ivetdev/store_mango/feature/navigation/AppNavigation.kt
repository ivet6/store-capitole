package com.ivetdev.store_mango.feature.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.products.presentation.ProductDetailScreen
import com.ivetdev.store_mango.feature.products.presentation.ProductsScreen
import com.ivetdev.store_mango.feature.products.presentation.ProductsUiState
import com.ivetdev.store_mango.feature.products.presentation.ProductsViewModel
import com.ivetdev.store_mango.feature.products.presentation.favorites.FavoritesScreen
import com.ivetdev.store_mango.feature.products.presentation.favorites.FavoritesViewModel
import com.ivetdev.store_mango.feature.profile.presentation.ProfileScreen
import com.ivetdev.store_mango.feature.profile.presentation.ProfileViewModel
import com.ivetdev.store_mango.ui.components.BottomBar
import com.ivetdev.store_mango.ui.components.EmptyState

/**
 * Main navigation host of Store Mango.
 *
 * Shares ViewModels between the product listing, favorites
 * and product detail destinations.
 */
@Composable
fun AppNavigation(
    viewModel: ProductsViewModel,
    favoritesViewModel: FavoritesViewModel,
    profileViewModel: ProfileViewModel
) {
    val navController = rememberNavController()

    val favoriteIds by viewModel.favoriteIds.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar =
        currentRoute == Screen.Products.route ||
                currentRoute == Screen.Favorites.route ||
                currentRoute == Screen.Profile.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(
                    selectedItem = currentRoute ?: Screen.Products.route,
                    onItemSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Products.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Products.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            //PRODUCTS
            composable(Screen.Products.route) {
                ProductsScreen(
                    viewModel = viewModel,
                    onProductClick = { productId ->
                        navController.navigate(
                            Screen.ProductDetail.createRoute(productId)
                        )
                    }
                )
            }

            //FAVORITES
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onProductClick = { productId ->
                        navController.navigate(
                            Screen.ProductDetail.createRoute(productId)
                        )
                    }
                )
            }

            //DETAIL PRODUCT
            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val productId = backStackEntry.arguments
                    ?.getInt("productId")

                val state by viewModel.uiState.collectAsState()

                val product = (state as? ProductsUiState.Success)
                    ?.products
                    ?.find { it.id == productId }

                if (product != null) {
                    ProductDetailScreen(
                        product = product,
                        isFavorite = product.id in favoriteIds,
                        onFavoriteClick = {
                            viewModel.toggleFavorite(product.id)
                        },
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    EmptyState(
                        title = androidx.compose.ui.res.stringResource(
                            R.string.product_detail_not_found_title
                        ),
                        message = androidx.compose.ui.res.stringResource(
                            R.string.product_detail_not_found_description
                        )
                    )
                }
            }

            //PROFILE
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    favoriteCount = favoriteIds.size,
                    onFavoritesClick = {
                        navController.navigate(Screen.Favorites.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
