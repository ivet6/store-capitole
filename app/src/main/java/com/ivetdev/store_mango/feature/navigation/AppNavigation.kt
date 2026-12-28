package com.ivetdev.store_mango.feature.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ivetdev.store_mango.feature.products.presentation.ProductsScreen
import com.ivetdev.store_mango.feature.products.presentation.ProductsUiState
import com.ivetdev.store_mango.feature.products.presentation.ProductsViewModel
import com.ivetdev.store_mango.feature.products.presentation.ProductDetailScreen
import com.ivetdev.store_mango.ui.components.EmptyState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import com.ivetdev.store_mango.R

/**
 * Main navigation host of Store Mango.
 *
 * Shares the products ViewModel between the product list
 * and product detail destinations.
 *
 * @param viewModel Shared ViewModel used by product screens.
 */
@Composable
fun AppNavigation(
    viewModel: ProductsViewModel
) {
    val navController = rememberNavController()

    // Observe favorite IDs shared by all product screens.
    val favoriteIds = viewModel.favoriteIds.collectAsState().value

    NavHost(
        navController = navController,
        startDestination = Screen.Products.route
    ) {

        // Products listing
        composable(
            route = Screen.Products.route
        ) {
            ProductsScreen(
                viewModel = viewModel,
                onProductClick = { productId ->
                    navController.navigate(
                        Screen.ProductDetail.createRoute(productId)
                    )
                }
            )
        }

        // Product detail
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

            val state = viewModel.uiState.collectAsState().value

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
                    title = stringResource(
                        R.string.product_detail_not_found_title
                    ),
                    message = stringResource(
                        R.string.product_detail_not_found_description
                    )
                )
            }
        }
    }
}
