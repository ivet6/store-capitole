
package com.ivetdev.store_mango.feature.products.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.NumberFormat

@RunWith(AndroidJUnit4::class)
class ProductDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleProduct = Product(
        id = 1,
        title = "Test Product",
        price = 29.99,
        description = "This is a test product description.",
        category = "Electronics",
        imageUrl = "https://example.com/image.jpg",
        rating = 4.5,
        ratingCount = 120
    )

    @Test
    fun displaysProductInformation() {
        setProductDetailScreen()

        composeRule.onNodeWithText("Test Product")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Electronics")
            .assertIsDisplayed()

        composeRule.onNodeWithText("This is a test product description.")
            .assertIsDisplayed()
    }

    @Test
    fun displaysScreenTitle() {
        setProductDetailScreen()

        composeRule.onNodeWithText(
            getString(R.string.product_detail_title)
        ).assertIsDisplayed()
    }

    @Test
    fun displaysFormattedPrice() {
        setProductDetailScreen()

        val formattedPrice = NumberFormat
            .getCurrencyInstance()
            .format(sampleProduct.price)

        composeRule.onNodeWithText(formattedPrice)
            .assertIsDisplayed()
    }

    @Test
    fun displaysRatingAndReviewCount() {
        setProductDetailScreen()

        composeRule.onNodeWithText("4.5")
            .assertIsDisplayed()

        composeRule.onNodeWithText(
            getString(
                R.string.product_detail_reviews,
                sampleProduct.ratingCount
            )
        ).assertIsDisplayed()
    }

    @Test
    fun displaysFavoriteButtonAsFavorite() {
        setProductDetailScreen(isFavorite = true)

        composeRule.onNodeWithContentDescription(
            "Remove from favorites"
        ).assertIsDisplayed()
    }

    @Test
    fun displaysFavoriteButtonAsNotFavorite() {
        setProductDetailScreen(isFavorite = false)

        composeRule.onNodeWithContentDescription(
            "Add to favorites"
        ).assertIsDisplayed()
    }

    @Test
    fun clickingFavoriteButtonInvokesCallback() {
        var favoriteClicked = false

        setProductDetailScreen(
            onFavoriteClick = {
                favoriteClicked = true
            }
        )

        composeRule.onNodeWithContentDescription(
            "Add to favorites"
        ).performClick()

        composeRule.runOnIdle {
            assertEquals(true, favoriteClicked)
        }
    }

    @Test
    fun clickingBackButtonInvokesCallback() {
        var backClicked = false

        setProductDetailScreen(
            onBackClick = {
                backClicked = true
            }
        )

        composeRule.onNodeWithContentDescription(
            getString(R.string.common_back)
        ).performClick()

        composeRule.runOnIdle {
            assertEquals(true, backClicked)
        }
    }

    private fun setProductDetailScreen(
        isFavorite: Boolean = false,
        onFavoriteClick: () -> Unit = {},
        onBackClick: () -> Unit = {}
    ) {
        composeRule.setContent {
            StoremangoTheme {
                ProductDetailScreen(
                    product = sampleProduct,
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    onBackClick = onBackClick
                )
            }
        }
    }

    private fun getString(
        resourceId: Int,
        vararg formatArgs: Any
    ): String {
        return androidx.test.platform.app.InstrumentationRegistry
            .getInstrumentation()
            .targetContext
            .getString(resourceId, *formatArgs)
    }
}
