
package com.ivetdev.store_mango.feature.products.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.feature.products.domain.repository.FavoritesRepository
import com.ivetdev.store_mango.feature.products.domain.repository.ProductRepository
import com.ivetdev.store_mango.feature.products.domain.usecase.GetProductsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ObserveFavoriteIdsUseCase
import com.ivetdev.store_mango.feature.products.domain.usecase.ToggleFavoriteUseCase
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented UI tests for ProductsScreen.
 */
class ProductsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeProductRepository(
        private val products: List<Product>,
        var exception: Exception? = null
    ) : ProductRepository {

        override suspend fun getProducts(): List<Product> {
            exception?.let { throw it }
            return products
        }
    }

    private class FakeFavoritesRepository(
        initialFavoriteIds: Set<Int>
    ) : FavoritesRepository {

        private val favoriteIds = MutableStateFlow(initialFavoriteIds)

        override fun observeFavoriteIds(): Flow<Set<Int>> {
            return favoriteIds
        }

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
        imageUrl = "",
        rating = 4.5,
        ratingCount = 120
    )

    private val secondProduct = Product(
        id = 2,
        title = "Another product",
        price = 19.99,
        description = "Another description",
        category = "clothing",
        imageUrl = "",
        rating = 4.0,
        ratingCount = 80
    )

    private fun createViewModel(
        products: List<Product>,
        favoriteIds: Set<Int> = emptySet(),
        productRepository: FakeProductRepository =
            FakeProductRepository(products)
    ): ProductsViewModel {

        val favoritesRepository = FakeFavoritesRepository(
            initialFavoriteIds = favoriteIds
        )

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

    private fun setProductsScreen(
        viewModel: ProductsViewModel,
        onProductClick: (Int) -> Unit = {}
    ) {
        composeRule.setContent {
            StoremangoTheme {
                ProductsScreen(
                    viewModel = viewModel,
                    onProductClick = onProductClick
                )
            }
        }
    }

    private fun getString(resourceId: Int): String {
        return InstrumentationRegistry
            .getInstrumentation()
            .targetContext
            .getString(resourceId)
    }

    @Test
    fun displaysProducts() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()
    }

    @Test
    fun displaysEmptyStateWhenNoProductsExist() {
        val viewModel = createViewModel(
            products = emptyList()
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            getString(R.string.products_empty_title)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.products_empty_description)
        ).assertIsDisplayed()
    }

    @Test
    fun displaysErrorState() {
        val repository = FakeProductRepository(
            products = emptyList(),
            exception = RuntimeException("Repository error")
        )

        val viewModel = createViewModel(
            products = emptyList(),
            productRepository = repository
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            getString(R.string.products_error_loading)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.common_retry)
        ).assertIsDisplayed()
    }

    @Test
    fun retryLoadsProductsAfterError() {
        val repository = FakeProductRepository(
            products = listOf(sampleProduct),
            exception = RuntimeException("Repository error")
        )

        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            productRepository = repository
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            getString(R.string.products_error_loading)
        ).assertIsDisplayed()

        repository.exception = null

        composeRule.onNodeWithText(
            getString(R.string.common_retry)
        ).performClick()

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(R.string.products_error_loading)
        ).assertDoesNotExist()
    }

    @Test
    fun searchFiltersProductsByTitle() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("Another")

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()
    }

    @Test
    fun searchFiltersProductsByCategory() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("clothing")

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()
    }

    @Test
    fun searchIsCaseInsensitive() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("TEST PRODUCT")

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Another product")
            .assertDoesNotExist()
    }

    @Test
    fun displaysEmptyStateWhenSearchDoesNotMatch() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("Unknown product")

        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            getString(R.string.products_empty_title)
        ).assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()
    }

    @Test
    fun clearingSearchRestoresProducts() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("Another")

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()

        composeRule.onNodeWithContentDescription(
            "Clean search"
        ).performClick()

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()
    }

    @Test
    fun clickingProductTriggersNavigation() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct)
        )

        var clickedProductId: Int? = null

        setProductsScreen(
            viewModel = viewModel,
            onProductClick = { productId ->
                clickedProductId = productId
            }
        )

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, clickedProductId)
        }
    }

    @Test
    fun clickingFavoriteAddsProductToFavorites() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = emptySet()
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(
            "Add to favorites"
        ).performClick()

        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(
            "Remove from favorites"
        ).assertIsDisplayed()
    }

    @Test
    fun clickingFavoriteRemovesProductFromFavorites() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = setOf(1)
        )

        setProductsScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(
            "Remove from favorites"
        ).performClick()

        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(
            "Add to favorites"
        ).assertIsDisplayed()
    }
}
