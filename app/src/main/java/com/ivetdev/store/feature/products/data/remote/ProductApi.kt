package com.ivetdev.store.feature.products.data.remote

import com.ivetdev.store.feature.products.data.remote.dto.ProductDto
import retrofit2.http.GET

interface ProductApi {

    @GET("products")
    suspend fun getProducts(): List<ProductDto>
}
