package com.ivetdev.store_mango.feature.navigation

/**
 * Defines the navigation destinations available in the application.
 */
sealed class Screen(val route: String) {

    /**
     * Main products listing destination.
     */
    data object Products : Screen("products")

    /**
     * Favorites listing destination.
     */
    data object Favorites : Screen("favorites")

    /**
     * Product detail destination.
     * @param productId Identifier of the selected product.
     */
    data object ProductDetail : Screen("product_detail/{productId}") {

        /**
         * Creates the detail route for a specific product.
         */
        fun createRoute(productId: Int): String {
            return "product_detail/$productId"
        }
    }

    /**
     * Profile detail.
     **/
    data object Profile : Screen("profile")
}
