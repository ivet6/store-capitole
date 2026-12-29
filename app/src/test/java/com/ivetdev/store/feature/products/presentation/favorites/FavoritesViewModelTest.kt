
package com.ivetdev.store.feature.products.presentation.favorites

import com.ivetdev.store.feature.products.domain.model.Product
import com.ivetdev.store.feature.products.domain.repository.FavoritesRepository
import com.ivetdev.store.feature.products.domain.repository.ProductRepository
import com.ivetdev.store.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store.feature.products.domain.usecase.ToggleFavoriteUseCase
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
 * Unit tests for FavoritesViewModel.
 */
class FavoritesViewModelTest {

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

    private class FakeFavoritesRepository(
        initialFavoriteIds: Set<Int> = emptySet(),
        private val exception: Exception? = null
    ) : FavoritesRepository {

        private val favoriteIds = MutableStateFlow(initialFavoriteIds)

        override fun observeFavoriteIds(): Flow<Set<Int>> = favoriteIds

        override suspend fun toggleFavorite(productId: Int) {
            exception?.let { throw it }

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

    private val secondProduct = Product(
        id = 2,
        title = "Another product",
        price = 19.99,
        description = "Another description",
        category = "electronics",
        imageUrl = "https://example.com/image2.jpg",
        rating = 4.0,
        ratingCount = 80
    )

    private fun createViewModel(
        productRepository: ProductRepository = FakeProductRepository(),
        favoritesRepository: FavoritesRepository = FakeFavoritesRepository()
    ): FavoritesViewModel {
        return FavoritesViewModel(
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
        val viewModel = createViewModel()

        assertEquals(
            FavoritesUiState.Loading,
            viewModel.uiState.value
        )
    }

    @Test
    fun `loads favorite products successfully`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val favoritesRepository = FakeFavoritesRepository(
                initialFavoriteIds = setOf(sampleProduct.id)
            )

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = favoritesRepository
            )

            runCurrent()

            assertEquals(
                FavoritesUiState.Success(listOf(sampleProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `shows Empty when there are no favorite products`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct)
                )
            )

            runCurrent()

            assertEquals(
                FavoritesUiState.Empty,
                viewModel.uiState.value
            )
        }

    @Test
    fun `shows Error when product repository fails`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    exception = RuntimeException("Repository error")
                )
            )

            runCurrent()

            assertEquals(
                FavoritesUiState.Error,
                viewModel.uiState.value
            )
        }

    @Test
    fun `search filters favorite products by title`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(1, 2)
                )
            )

            runCurrent()

            viewModel.onSearchQueryChange("Another")

            assertEquals(
                FavoritesUiState.Success(listOf(secondProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `search ignores uppercase and lowercase differences`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(sampleProduct.id)
                )
            )

            runCurrent()

            viewModel.onSearchQueryChange("TEST PRODUCT")

            assertEquals(
                FavoritesUiState.Success(listOf(sampleProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `search with no matching products returns empty success list`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(sampleProduct.id)
                )
            )

            runCurrent()

            viewModel.onSearchQueryChange("Not found")

            assertEquals(
                FavoritesUiState.Success(emptyList()),
                viewModel.uiState.value
            )
        }

    @Test
    fun `removeFavorite removes product from displayed list`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(1, 2)
                )
            )

            runCurrent()

            viewModel.removeFavorite(sampleProduct)

            assertEquals(
                FavoritesUiState.Success(listOf(secondProduct)),
                viewModel.uiState.value
            )

            runCurrent()
        }

    @Test
    fun `undoRemoval restores removed favorite`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(1, 2)
                )
            )

            runCurrent()

            viewModel.removeFavorite(sampleProduct)
            runCurrent()

            viewModel.undoRemoval()
            runCurrent()

            assertEquals(
                FavoritesUiState.Success(listOf(sampleProduct, secondProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `clearPendingRemoval prevents undo from restoring product`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(1, 2)
                )
            )

            runCurrent()

            viewModel.removeFavorite(sampleProduct)
            runCurrent()

            viewModel.clearPendingRemoval()
            viewModel.undoRemoval()
            runCurrent()

            assertEquals(
                FavoritesUiState.Success(listOf(secondProduct)),
                viewModel.uiState.value
            )
        }

    @Test
    fun `searchQuery initially is empty`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel()

            assertEquals("", viewModel.searchQuery.value)
        }

    @Test
    fun `undo restores only the most recently removed favorite`() =
        runTest(mainDispatcherRule.testDispatcher) {

            val viewModel = createViewModel(
                productRepository = FakeProductRepository(
                    products = listOf(sampleProduct, secondProduct)
                ),
                favoritesRepository = FakeFavoritesRepository(
                    initialFavoriteIds = setOf(1, 2)
                )
            )

            runCurrent()

            // Remove first product.
            viewModel.removeFavorite(sampleProduct)
            runCurrent()

            // Remove second product.
            viewModel.removeFavorite(secondProduct)
            runCurrent()

            // Undo the most recent removal.
            viewModel.undoRemoval()
            runCurrent()

            assertEquals(
                FavoritesUiState.Success(listOf(secondProduct)),
                viewModel.uiState.value
            )
        }
}
