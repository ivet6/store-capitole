package com.ivetdev.store.feature.products.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivetdev.store.R
import com.ivetdev.store.feature.products.domain.model.Product
import com.ivetdev.store.feature.products.presentation.components.FavoriteProductItem
import com.ivetdev.store.ui.components.AppTopBar
import com.ivetdev.store.ui.components.EmptyState
import com.ivetdev.store.ui.components.Loading
import com.ivetdev.store.ui.components.SearchBar
import com.ivetdev.store.ui.theme.AppSpacing
import com.ivetdev.store.ui.theme.StoreTheme
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Displays the user's favorite products.
 *
 * Supports real-time search, product navigation and swipe-to-remove
 * with an undo action.
 */
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onProductClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val snackbarJob = remember {
        androidx.compose.runtime.mutableStateOf<kotlinx.coroutines.Job?>(null)
    }

    val removedMessage = stringResource(R.string.favorite_removed)
    val undoLabel = stringResource(R.string.undo)

    // Box allows the Snackbar to be positioned at the bottom.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AppTopBar(
                title = stringResource(R.string.favorites_title)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.m)
                    .padding(top = AppSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = stringResource(R.string.favorites_search_placeholder)
                )

                when (val state = uiState) {
                    FavoritesUiState.Loading -> {
                        Loading(
                            message = stringResource(R.string.favorites_loading)
                        )
                    }

                    FavoritesUiState.Empty -> {
                        EmptyState(
                            title = stringResource(R.string.favorites_empty_title),
                            message = stringResource(R.string.favorites_empty_message)
                        )
                    }

                    FavoritesUiState.Error -> {
                        Text(
                            text = stringResource(R.string.favorites_error),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    is FavoritesUiState.Success -> {
                        if (state.products.isEmpty()) {
                            EmptyState(
                                title = stringResource(R.string.favorites_no_results_title),
                                message = stringResource(R.string.favorites_no_results_message)
                            )
                        } else {
                            FavoriteProductsList(
                                products = state.products,
                                onProductClick = onProductClick,
                                onRemoveFavorite = { product ->
                                    // Cancel the previous Snackbar.
                                    snackbarJob.value?.cancel()

                                    // Remove the selected favorite.
                                    viewModel.removeFavorite(product)

                                    // Show a new Snackbar for this removal.
                                    snackbarJob.value = coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = removedMessage,
                                            actionLabel = undoLabel,
                                            withDismissAction = true,
                                            duration = SnackbarDuration.Short
                                        )

                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.undoRemoval()
                                        } else {
                                            viewModel.clearPendingRemoval()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Snackbar positioned at the bottom
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.m)
                .padding(bottom = AppSpacing.xs)
        )
    }
}

/**
 * Displays favorite products in a vertically scrolling list.
 */
@Composable
private fun ColumnScope.FavoriteProductsList(
    products: List<Product>,
    onProductClick: (Int) -> Unit,
    onRemoveFavorite: (Product) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        contentPadding = PaddingValues(bottom = AppSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
    ) {
        items(
            items = products,
            key = { product -> product.id }
        ) { product ->
            FavoriteProductItem(
                product = product,
                price = String.format(
                    Locale.ROOT,
                    "€%.2f",
                    product.price
                ),
                onClick = {
                    onProductClick(product.id)
                },
                onDismiss = {
                    onRemoveFavorite(product)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "Favorites Screen - Light", showBackground = true)
@Composable
private fun FavoritesScreenLightPreview() {
    StoreTheme(darkTheme = false) {
        FavoritesPreviewContent()
    }
}

@Preview(
    name = "Favorites Screen - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun FavoritesScreenDarkPreview() {
    StoreTheme(darkTheme = true) {
        FavoritesPreviewContent()
    }
}

@Composable
private fun FavoritesPreviewContent() {
    val products = listOf(
        Product(
            id = 1,
            title = "Minimal ceramic vase",
            price = 29.99,
            description = "A beautiful minimalist ceramic vase for your home.",
            category = "Home & Decor",
            imageUrl = "",
            rating = 4.5,
            ratingCount = 120
        ),
        Product(
            id = 2,
            title = "Wireless Bluetooth headphones",
            price = 59.99,
            description = "Comfortable headphones with excellent sound quality.",
            category = "Electronics",
            imageUrl = "",
            rating = 4.8,
            ratingCount = 250
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = AppSpacing.m)
            .padding(top = AppSpacing.s),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
    ) {
        Text(
            text = "My favorites",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        SearchBar(
            query = "",
            onQueryChange = {},
            placeholder = "Search favorites..."
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
        ) {
            items(products, key = { it.id }) { product ->
                FavoriteProductItem(
                    product = product,
                    price = String.format(
                        Locale.ROOT,
                        "€%.2f",
                        product.price
                    ),
                    onClick = {},
                    onDismiss = {}
                )
            }
        }
    }
}