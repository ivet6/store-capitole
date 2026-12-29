package com.ivetdev.store.feature.products.data.repository

import com.ivetdev.store.feature.products.data.mapper.toDomain
import com.ivetdev.store.feature.products.data.remote.ProductApi
import com.ivetdev.store.feature.products.domain.model.Product
import com.ivetdev.store.feature.products.domain.repository.ProductRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ProductRepositoryImpl(
    private val api: ProductApi
) : ProductRepository {

    private val mutex = Mutex()

    private var cachedProducts: List<Product>? = null

    override suspend fun getProducts(): List<Product> {
        return mutex.withLock {
            cachedProducts ?: api.getProducts()
                .map { it.toDomain() }
                .also { products ->
                    cachedProducts = products
                }
        }
    }
}