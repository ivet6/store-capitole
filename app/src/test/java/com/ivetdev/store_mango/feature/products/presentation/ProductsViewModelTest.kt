
package com.ivetdev.store_mango.feature.products.presentation

import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import com.ivetdev.store_mango.feature.products.domain.repository.ProductRepository
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
 */
class ProductsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeProductRepository(
        private val products: List<Product> = emptyList(),
        private val exception: Exception? = null
    ) : ProductRepository {

        override suspend fun getProducts(): List<Product> {
            exception?.let { throw it }
            return products
        }
    }

    /**
     * Fake repository for testing favorite products.
     */
    private class FakeFavoritesRepository : FavoritesRepository {

        private val favoriteIds = MutableStateFlow<Set<Int>>(emptySet())

        override fun observeFavoriteIds(): Flow<Set<Int>> = favoriteIds

        override suspend fun toggleFavorite(productId: Int) {
            favoriteIds.value = if (productId in favoriteIds.value) {
                favoriteIds.value - productId
            } else {
                favoriteIds.value + productId
            }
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

    private fun createViewModel(
        productRepository: ProductRepository = FakeProductRepository(),
        favoritesRepository: FavoritesRepository = FakeFavoritesRepository()
    ): ProductsViewModel {
        return ProductsViewModel(
            getProductsUseCase = GetProductsUseCase(productRepository),
            observeFavoriteIdsUseCase = ObserveFavoriteIdsUseCase(
                favoritesRepository
            ),
            toggleFavoriteUseCase = ToggleFavoriteUseCase(
                favoritesRepository
            )
        )
    }

    @Test
    fun `initial state is Loading`() = runTest(mainDispatcherRule.testDispatcher) {
        // Arrange
        val viewModel = createViewModel()

        // Assert
        assertEquals(
            ProductsUiState.Loading,
            viewModel.uiState.value
        )
    }

    @Test
    fun `loadProducts updates state to Success when products are returned`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProductRepository(
                products = listOf(sampleProduct)
            )
            val viewModel = createViewModel(productRepository = repository)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Success(listOf(sampleProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `loadProducts updates state to Empty when no products are returned`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val viewModel = createViewModel()

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Empty,
                viewModel.uiState.value
            )
        }

    @Test
    fun `loadProducts updates state to Error when repository fails`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val repository = FakeProductRepository(
                exception = RuntimeException("Repository error")
            )
            val viewModel = createViewModel(productRepository = repository)

            // Act
            runCurrent()

            // Assert
            assertEquals(
                ProductsUiState.Error,
                viewModel.uiState.value
            )
        }

    @Test
    fun `toggleFavorite adds product to favorite IDs`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val favoritesRepository = FakeFavoritesRepository()
            val viewModel = createViewModel(
                favoritesRepository = favoritesRepository
            )

            // Act
            runCurrent()
            viewModel.toggleFavorite(sampleProduct.id)
            runCurrent()

            // Assert
            assertEquals(
                setOf(sampleProduct.id),
                viewModel.favoriteIds.value
            )
        }

    @Test
    fun `toggleFavorite removes product from favorite IDs`() =
        runTest(mainDispatcherRule.testDispatcher) {

            // Arrange
            val favoritesRepository = FakeFavoritesRepository()
            val viewModel = createViewModel(
                favoritesRepository = favoritesRepository
            )

            // Act
            runCurrent()
            viewModel.toggleFavorite(sampleProduct.id)
            runCurrent()
            viewModel.toggleFavorite(sampleProduct.id)
            runCurrent()

            // Assert
            assertEquals(
                emptySet<Int>(),
                viewModel.favoriteIds.value
            )
        }
}
