package com.ivetdev.store_mango.feature.products.domain.repository

import com.ivetdev.store_mango.feature.products.domain.model.Product

interface ProductRepository {

    /**
     * Retrieves all available products.
     * @return A list of domain Product objects.
     */
    suspend fun getProducts(): List<Product>
}
