package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.repository.ProductRepository


class GetProductsUseCase(
    private val repository: ProductRepository
) {

    /**
     * Executes the product retrieval operation.
     * @return A list of available products.
     */
    suspend operator fun invoke(): List<Product> {
        return repository.getProducts()
    }
}
