
package com.ivetdev.store_mango.feature.products.presentation

import com.ivetdev.store_mango.feature.products.domain.model.Product

/**
 * Represents the different UI states of the products screen.
 */
sealed interface ProductsUiState {
    /** Products are currently being loaded. */
    data object Loading : ProductsUiState

    /**
     * Products have been successfully retrieved.
     * @property products List of available products.
     */
    data class Success(
        val products: List<Product>
    ) : ProductsUiState

    /** The request succeeded but no products were returned. */
    data object Empty : ProductsUiState

    /** An error occurred while retrieving products. */
    data object Error : ProductsUiState
}
