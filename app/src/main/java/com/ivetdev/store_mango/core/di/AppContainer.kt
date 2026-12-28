
package com.ivetdev.store_mango.core.di

import com.ivetdev.store_mango.feature.products.data.repository.ProductRepositoryImpl
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase

class AppContainer {

    private val productRepository by lazy {
        ProductRepositoryImpl()
    }

    val getProductsUseCase by lazy {
        GetProductsUseCase(productRepository)
    }
}
