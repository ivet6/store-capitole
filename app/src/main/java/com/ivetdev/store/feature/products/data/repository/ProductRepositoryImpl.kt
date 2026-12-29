package com.ivetdev.store.feature.products.data.repository

import com.ivetdev.store.core.network.NetworkModule
import com.ivetdev.store.feature.products.data.mapper.toDomain
import com.ivetdev.store.feature.products.domain.model.Product
import com.ivetdev.store.feature.products.domain.repository.ProductRepository

class ProductRepositoryImpl : ProductRepository {

    private val api = NetworkModule.productApi

    override suspend fun getProducts(): List<Product> {
        return api.getProducts().map { it.toDomain() }
    }
}
