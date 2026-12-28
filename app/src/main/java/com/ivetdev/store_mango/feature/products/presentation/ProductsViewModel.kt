
package com.ivetdev.store_mango.feature.products.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing the products screen state.
 *
 * Retrieves products through GetProductsUseCase and exposes
 * the resulting UI state using StateFlow.
 *
 * @property getProductsUseCase Use case used to retrieve products.
 */
class ProductsViewModel(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ProductsUiState>(ProductsUiState.Loading)

    val uiState: StateFlow<ProductsUiState> =
        _uiState.asStateFlow()

    init {
        loadProducts()
    }

    /**
     * Loads products and updates the UI state according
     * to the result of the operation.
     *
     * Possible results:
     * - Loading: request in progress.
     * - Success: products retrieved successfully.
     * - Empty: no products returned.
     * - Error: request failed.
     */
    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = ProductsUiState.Loading

            try {
                val products = getProductsUseCase()

                _uiState.value = if (products.isEmpty()) {
                    ProductsUiState.Empty
                } else {
                    ProductsUiState.Success(products)
                }

            } catch (exception: Exception) {
                _uiState.value = ProductsUiState.Error
            }
        }
    }
}
