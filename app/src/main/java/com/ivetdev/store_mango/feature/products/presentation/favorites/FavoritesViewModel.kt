package com.ivetdev.store_mango.feature.products.presentation.favorites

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
 * Manages the favorites screen state and user interactions.
 */
class FavoritesViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var allProducts: List<Product> = emptyList()

    private var pendingRemoval: Product? = null

    private var favoriteProducts: List<Product> = emptyList()

    init {
        observeFavorites()
    }

    /**
     * Observes favorite IDs and updates the displayed products.
     */
    private fun observeFavorites() {
        viewModelScope.launch {
            try {
                val products = getProductsUseCase()
                allProducts = products

                observeFavoriteIdsUseCase().collect { favoriteIds ->
                    val favorites = allProducts.filter { product ->
                        product.id in favoriteIds
                    }
                    updateUiState(favorites)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = FavoritesUiState.Error
            }
        }
    }

    /**
     * Updates the search query and filters the favorites list.
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        updateUiState(favoriteProducts)
    }

    /**
     * Updates the UI using the complete favorites list and current query.
     */
    private fun updateUiState(products: List<Product>) {
        favoriteProducts = products

        if (products.isEmpty()) {
            _uiState.value = FavoritesUiState.Empty
            return
        }

        val query = _searchQuery.value.trim()

        val filteredProducts = if (query.isBlank()) {
            favoriteProducts
        } else {
            favoriteProducts.filter { product ->
                product.title.contains(query, ignoreCase = true)
            }
        }

        _uiState.value = FavoritesUiState.Success(filteredProducts)
    }

    /**
     * Removes a product immediately from the UI and updates persistent storage.
     */
    fun removeFavorite(product: Product) {
        pendingRemoval = product

        // Remove the product immediately from the displayed list.
        val updatedFavorites = favoriteProducts.filterNot {
            it.id == product.id
        }

        updateUiState(updatedFavorites)

        // Persist the change.
        viewModelScope.launch {
            try {
                toggleFavoriteUseCase(product.id)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Restore the product if persistence fails.
                pendingRemoval = null
                updateUiState(favoriteProducts + product)
            }
        }
    }

    /**
     * Restores the most recently removed favorite.
     */
    fun undoRemoval() {
        val product = pendingRemoval ?: return
        pendingRemoval = null

        viewModelScope.launch {
            toggleFavoriteUseCase(product.id)
        }
    }

    /**
     * Clears the pending removal after the Snackbar is dismissed.
     */
    fun clearPendingRemoval() {
        pendingRemoval = null
    }
}
