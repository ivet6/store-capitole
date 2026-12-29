
package com.ivetdev.store_mango.feature.products.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.ui.components.AppTopBar
import com.ivetdev.store_mango.ui.components.EmptyState
import com.ivetdev.store_mango.ui.components.ErrorState
import com.ivetdev.store_mango.ui.components.Loading
import com.ivetdev.store_mango.ui.components.ProductCard
import com.ivetdev.store_mango.ui.components.SearchBar
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import java.text.NumberFormat

@Composable
fun ProductsScreen(
    viewModel: ProductsViewModel,
    onProductClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    ProductsScreenContent(
        uiState = uiState,
        favoriteIds = favoriteIds,
        onProductClick = onProductClick,
        onFavoriteClick = viewModel::toggleFavorite,
        onRetry = viewModel::loadProducts
    )
}

@Composable
private fun ProductsScreenContent(
    uiState: ProductsUiState,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.products_title)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.products_search_hint),
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )

            when (val state = uiState) {
                is ProductsUiState.Loading -> Loading()

                is ProductsUiState.Error -> ErrorState(
                    message = stringResource(R.string.products_error_loading),
                    onRetry = onRetry
                )

                is ProductsUiState.Empty -> EmptyState(
                    title = stringResource(R.string.products_empty_title),
                    message = stringResource(R.string.products_empty_description)
                )

                is ProductsUiState.Success -> {
                    val filteredProducts = remember(
                        state.products,
                        searchQuery
                    ) {
                        state.products.filter { product ->
                            product.title.contains(
                                searchQuery,
                                ignoreCase = true
                            ) || product.category.contains(
                                searchQuery,
                                ignoreCase = true
                            )
                        }
                    }

                    if (filteredProducts.isEmpty()) {
                        EmptyState(
                            title = stringResource(R.string.products_empty_title),
                            message = stringResource(
                                R.string.products_empty_description
                            )
                        )
                    } else {
                        ProductGrid(
                            products = filteredProducts,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteClick = onFavoriteClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = products,
            key = { product -> product.id }
        ) { product ->

            ProductCard(
                title = product.title,
                price = NumberFormat.getCurrencyInstance()
                    .format(product.price),
                isFavorite = product.id in favoriteIds,
                onFavoriteClick = {
                    onFavoriteClick(product.id)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onProductClick(product.id)
                    }
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}


private val previewProducts = listOf(
    Product(
        id = 1,
        title = "Samsung Galaxy Headphones",
        price = 89.99,
        description = "Wireless headphones with excellent sound.",
        category = "Electronics",
        imageUrl = "",
        rating = 4.5,
        ratingCount = 120
    ),
    Product(
        id = 2,
        title = "Classic Backpack",
        price = 49.99,
        description = "A practical everyday backpack.",
        category = "Accessories",
        imageUrl = "",
        rating = 4.2,
        ratingCount = 85
    ),
    Product(
        id = 3,
        title = "Casual T-Shirt",
        price = 19.99,
        description = "Comfortable cotton T-shirt.",
        category = "Clothing",
        imageUrl = "",
        rating = 4.8,
        ratingCount = 210
    ),
    Product(
        id = 4,
        title = "Sports Watch",
        price = 129.99,
        description = "Modern sports watch.",
        category = "Electronics",
        imageUrl = "",
        rating = 4.6,
        ratingCount = 95
    )
)

@Preview(
    name = "Products - Success",
    showBackground = true
)
@Composable
private fun ProductsSuccessPreview() {
    StoremangoTheme {
        ProductsScreenContent(
            uiState = ProductsUiState.Success(previewProducts),
            favoriteIds = setOf(1, 3),
            onProductClick = {},
            onFavoriteClick = {},
            onRetry = {}
        )
    }
}

@Preview(
    name = "Products - Loading",
    showBackground = true
)
@Composable
private fun ProductsLoadingPreview() {
    StoremangoTheme {
        ProductsScreenContent(
            uiState = ProductsUiState.Loading,
            favoriteIds = emptySet(),
            onProductClick = {},
            onFavoriteClick = {},
            onRetry = {}
        )
    }
}

@Preview(
    name = "Products - Empty",
    showBackground = true
)
@Composable
private fun ProductsEmptyPreview() {
    StoremangoTheme {
        ProductsScreenContent(
            uiState = ProductsUiState.Empty,
            favoriteIds = emptySet(),
            onProductClick = {},
            onFavoriteClick = {},
            onRetry = {}
        )
    }
}

@Preview(
    name = "Products - Error",
    showBackground = true
)
@Composable
private fun ProductsErrorPreview() {
    StoremangoTheme {
        ProductsScreenContent(
            uiState = ProductsUiState.Error,
            favoriteIds = emptySet(),
            onProductClick = {},
            onFavoriteClick = {},
            onRetry = {}
        )
    }
}
