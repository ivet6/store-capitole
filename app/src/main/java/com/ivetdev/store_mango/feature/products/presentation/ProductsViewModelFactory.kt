
package com.ivetdev.store_mango.feature.products.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase

/**
 * Factory responsible for creating ProductsViewModel instances.
 *
 * Receives the required use case through constructor injection.
 *
 * @property getProductsUseCase Use case injected into the ViewModel.
 */
class ProductsViewModelFactory(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ProductsViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ProductsViewModel(
                getProductsUseCase = getProductsUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
