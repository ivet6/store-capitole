package com.ivetdev.store_mango.feature.products.data.mapper

import com.ivetdev.store_mango.feature.products.data.remote.dto.ProductDto
import com.ivetdev.store_mango.feature.products.domain.model.Product

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        title = title,
        price = price,
        description = description,
        category = category,
        imageUrl = image,
        rating = rating.rate,
        ratingCount = rating.count
    )
}
