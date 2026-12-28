package com.ivetdev.store_mango.feature.products.data.remote

import com.ivetdev.store_mango.feature.products.data.remote.dto.ProductDto
import retrofit2.http.GET

interface ProductApi {

    @GET("products")
    suspend fun getProducts(): List<ProductDto>
}
