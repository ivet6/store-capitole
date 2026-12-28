
package com.ivetdev.store_mango.feature.products.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ToggleFavoriteUseCase

/**
 * Factory responsible for creating ProductsViewModel instances.
 *
 * Receives all required use cases through constructor injection.
 */
class ProductsViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ProductsViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ProductsViewModel(
                getProductsUseCase = getProductsUseCase,
                observeFavoriteIdsUseCase = observeFavoriteIdsUseCase,
                toggleFavoriteUseCase = toggleFavoriteUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
