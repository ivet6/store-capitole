package com.ivetdev.store_mango.feature.products.presentation

import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.repository.ProductRepository
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Replaces the Main dispatcher with a test dispatcher.
 *
 * Allows ViewModel coroutines to be controlled during unit tests.
 */
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

/**
 * Unit tests for ProductsViewModel.
 *
 * Verifies that the ViewModel exposes the correct UI state
 * depending on the repository response.
 */
class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /**
     * Fake repository used to simulate different data responses.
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
     * Verifies that the initial UI state is Loading.
     */
    @Test
    fun `initial state is Loading`() = runTest(mainDispatcherRule.testDispatcher) {
        // Arrange
        val repository = FakeProductRepository()
        val useCase = GetProductsUseCase(repository)

        // Act
        val viewModel = ProductsViewModel(useCase)

        // Assert
        assertEquals(
            ProductsUiState.Loading,
            viewModel.uiState.value
        )
    }

    /**
     * Verifies that the UI state becomes Success
     * when the repository returns products.
     */
    @Test
    fun `loadProducts updates state to Success when products are returned`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProductRepository(
                products = listOf(sampleProduct)
            )
            val useCase = GetProductsUseCase(repository)
            val viewModel = ProductsViewModel(useCase)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Success(listOf(sampleProduct)),
                viewModel.uiState.value
            )
        }

    /**
     * Verifies that the UI state becomes Empty
     * when the repository returns no products.
     */
    @Test
    fun `loadProducts updates state to Empty when no products are returned`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProductRepository()
            val useCase = GetProductsUseCase(repository)
            val viewModel = ProductsViewModel(useCase)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Empty,
                viewModel.uiState.value
            )
        }

    /**
     * Verifies that the UI state becomes Error
     * when the repository throws an exception.
     */
    @Test
    fun `loadProducts updates state to Error when repository fails`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProductRepository(
                exception = RuntimeException("Repository error")
            )
            val useCase = GetProductsUseCase(repository)
            val viewModel = ProductsViewModel(useCase)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Error,
                viewModel.uiState.value
            )
        }
}
