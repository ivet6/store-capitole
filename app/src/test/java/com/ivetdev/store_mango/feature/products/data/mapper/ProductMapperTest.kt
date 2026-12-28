package com.ivetdev.store_mango.feature.products.data.mapper

import com.ivetdev.store_mango.feature.products.data.remote.dto.ProductDto
import com.ivetdev.store_mango.feature.products.data.remote.dto.RatingDto
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for ProductDto to Product mapping.
 *
 * Verifies that API response data is correctly transformed
 * into the domain model.
 */
class ProductMapperTest {

    /**
     * Checks that all DTO properties are correctly mapped
     * to the corresponding domain properties.
     */
    @Test
    fun `toDomain maps all product fields correctly`() {
        // Arrange
        val dto = ProductDto(
            id = 1,
            title = "Test product",
            price = 29.99,
            description = "Product description",
            category = "electronics",
            image = "https://example.com/image.jpg",
            rating = RatingDto(
                rate = 4.5,
                count = 120
            )
        )

        // Act
        val result = dto.toDomain()

        // Assert
        assertEquals(1, result.id)
        assertEquals("Test product", result.title)
        assertEquals(29.99, result.price, 0.001)
        assertEquals("Product description", result.description)
        assertEquals("electronics", result.category)
        assertEquals("https://example.com/image.jpg", result.imageUrl)
        assertEquals(4.5, result.rating, 0.001)
        assertEquals(120, result.ratingCount)
    }

    /**
     * Checks that rating information is correctly mapped
     * from the nested RatingDto object.
     */
    @Test
    fun `toDomain maps rating fields correctly`() {
        // Arrange
        val dto = ProductDto(
            id = 2,
            title = "Another product",
            price = 15.0,
            description = "Another description",
            category = "jewelery",
            image = "https://example.com/product.jpg",
            rating = RatingDto(
                rate = 3.8,
                count = 45
            )
        )

        // Act
        val result = dto.toDomain()

        // Assert
        assertEquals(3.8, result.rating, 0.001)
        assertEquals(45, result.ratingCount)
    }
}
