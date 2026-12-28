package com.ivetdev.store_mango.feature.products.domain.usecase

import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.repository.ProductRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Unit tests for GetProductsUseCase.
 *
 * Verifies that products are correctly retrieved
 * through the repository contract.
 */
class GetProductsUseCaseTest {

    /**
     * Fake repository used to isolate the use case
     * from external data sources.
     */
    private class FakeProductRepository(
        private val products: List<Product> = emptyList(),
        private val exception: Exception? = null
    ) : ProductRepository {

        override suspend fun getProducts(): List<Product> {
            exception?.let { throw it }
            return products
        }
    }

    private val sampleProduct = Product(
        id = 1,
        title = "Test product",
        price = 29.99,
        description = "Product description",
        category = "electronics",
        imageUrl = "https://example.com/image.jpg",
        rating = 4.5,
        ratingCount = 120
    )

    /**
     * Verifies that the use case returns products
     * provided by the repository.
     */
    @Test
    fun `invoke returns products from repository`() = runBlocking {
        // Arrange
        val repository = FakeProductRepository(
            products = listOf(sampleProduct)
        )
        val useCase = GetProductsUseCase(repository)

        // Act
        val result = useCase()

        // Assert
        assertEquals(listOf(sampleProduct), result)
    }

    /**
     * Verifies that an empty repository response
     * is returned as an empty list.
     */
    @Test
    fun `invoke returns empty list when repository has no products`() = runBlocking {
        // Arrange
        val repository = FakeProductRepository()
        val useCase = GetProductsUseCase(repository)

        // Act
        val result = useCase()

        // Assert
        assertEquals(emptyList<Product>(), result)
    }

    /**
     * Verifies that repository exceptions
     * are propagated by the use case.
     */
    @Test
    fun `invoke propagates repository exception`() = runBlocking {
        // Arrange
        val expectedException = RuntimeException("Repository error")
        val repository = FakeProductRepository(
            exception = expectedException
        )
        val useCase = GetProductsUseCase(repository)

        // Act & Assert
        val thrownException = assertThrows(
            RuntimeException::class.java
        ) {
            runBlocking {
                useCase()
            }
        }

        assertEquals("Repository error", thrownException.message)
    }
}
