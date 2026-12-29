package com.ivetdev.store_mango.feature.products.presentation.favorites

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft

/**
 * Instrumented UI tests for FavoritesScreen.
 */
class FavoritesScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeProductRepository(
        private val products: List<Product>,
        private val exception: Exception? = null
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
        category = "electronics",
        imageUrl = "",
        rating = 4.0,
        ratingCount = 80
    )

    private fun createViewModel(
        products: List<Product>,
        favoriteIds: Set<Int>
    ): FavoritesViewModel {

        val productRepository = FakeProductRepository(products)

        val favoritesRepository = FakeFavoritesRepository(
            initialFavoriteIds = favoriteIds
        )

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

    private fun setFavoritesScreen(
        viewModel: FavoritesViewModel,
        onProductClick: (Int) -> Unit = {}
    ) {
        composeRule.setContent {
            StoremangoTheme {
                FavoritesScreen(
                    viewModel = viewModel,
                    onProductClick = onProductClick
                )
            }
        }
    }

    @Test
    fun displaysFavoriteProducts() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct),
            favoriteIds = setOf(1, 2)
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()
    }

    @Test
    fun searchFiltersProducts() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct),
            favoriteIds = setOf(1, 2)
        )

        setFavoritesScreen(viewModel)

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
    fun clickingProductTriggersNavigation() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = setOf(1)
        )

        var clickedProductId: Int? = null

        setFavoritesScreen(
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
    fun displaysEmptyStateWhenNoFavoritesExist() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = emptySet()
        )

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val emptyTitle = context.getString(
            R.string.favorites_empty_title
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText(emptyTitle)
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()
    }

    @Test
    fun displaysNoResultsWhenSearchDoesNotMatch() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = setOf(1)
        )

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val noResultsTitle = context.getString(
            R.string.favorites_no_results_title
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(hasSetTextAction())
            .performTextInput("Unknown product")

        composeRule.waitForIdle()

        composeRule.onNodeWithText(noResultsTitle)
            .assertIsDisplayed()
    }


    @Test
    fun displaysErrorState() {
        val viewModel = FavoritesViewModel(
            getProductsUseCase = GetProductsUseCase(
                FakeProductRepository(
                    products = emptyList(),
                    exception = RuntimeException("Repository error")
                )
            ),
            observeFavoriteIdsUseCase = ObserveFavoriteIdsUseCase(
                FakeFavoritesRepository(emptySet())
            ),
            toggleFavoriteUseCase = ToggleFavoriteUseCase(
                FakeFavoritesRepository(emptySet())
            )
        )

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val errorMessage = context.getString(
            R.string.favorites_error
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun clearingSearchRestoresProducts() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct, secondProduct),
            favoriteIds = setOf(1, 2)
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        val searchField = composeRule.onNode(hasSetTextAction())

        searchField.performTextInput("Another")

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()

        searchField.performTextClearance()

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Another product")
            .assertIsDisplayed()
    }

    @Test
    fun removingFavoriteDisplaysSnackbar() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = setOf(1)
        )

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val removedMessage = context.getString(
            R.string.favorite_removed
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(
            hasText("Test product") and hasClickAction()
        ).performTouchInput {
            swipeLeft()
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText(removedMessage)
            .assertIsDisplayed()

        composeRule.onNodeWithText("Test product")
            .assertDoesNotExist()
    }

    @Test
    fun undoRemovalRestoresFavorite() {
        val viewModel = createViewModel(
            products = listOf(sampleProduct),
            favoriteIds = setOf(1)
        )

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val removedMessage = context.getString(
            R.string.favorite_removed
        )

        val undoLabel = context.getString(
            R.string.undo
        )

        setFavoritesScreen(viewModel)

        composeRule.waitForIdle()

        composeRule.onNode(
            hasText("Test product") and hasClickAction()
        ).performTouchInput {
            swipeLeft()
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText(removedMessage)
            .assertIsDisplayed()

        composeRule.onNodeWithText(undoLabel)
            .performClick()

        composeRule.waitForIdle()

        composeRule.onNodeWithText("Test product")
            .assertIsDisplayed()
    }

}
