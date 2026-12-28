package com.ivetdev.store_mango.feature.products.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Manages product data and favorite products state.
 */
class ProductsViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ProductsUiState>(ProductsUiState.Loading)

    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    init {
        loadProducts()
        observeFavorites()
    }

    /**
     * Loads products from the repository.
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
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = ProductsUiState.Error
            }
        }
    }

    /**
     * Observes favorite product IDs from local storage.
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            observeFavoriteIdsUseCase().collect { ids ->
                _favoriteIds.value = ids
            }
        }
    }

    /**
     * Adds or removes a product from favorites.
     */
    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            toggleFavoriteUseCase(productId)
        }
    }
}