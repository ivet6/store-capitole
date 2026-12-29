package com.ivetdev.store_mango.feature.products.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ivetdev.store_mango.feature.products.domain.model.Product
import com.ivetdev.store_mango.ui.theme.AppShapes
import com.ivetdev.store_mango.ui.theme.AppSpacing
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import java.util.Locale

/**
 * Displays a favorite product in a horizontal card.
 */

@Composable
fun FavoriteProductItem(
    product: Product,
    price: String,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    SwipeToDismissFavorite(
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = AppShapes.l,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(AppSpacing.s),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    modifier = Modifier.size(104.dp),
                    contentScale = ContentScale.Fit
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )

                    Text(
                        text = price,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )

                    Text(
                        text = "★ ${String.format(Locale.ROOT, "%.1f", product.rating)} (${product.ratingCount})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Preview(name = "Favorite Product - Light", showBackground = true)
@Composable
private fun FavoriteProductItemLightPreview() {
    StoremangoTheme(darkTheme = false) {
        FavoriteProductItem(
            product = Product(
                id = 1,
                title = "Minimal ceramic vase",
                price = 29.99,
                description = "A beautiful minimalist ceramic vase for your home.",
                category = "Home & Decor",
                imageUrl = "",
                rating = 4.5,
                ratingCount = 120
            ),
            price = "€29.99",
            onClick = {},
            modifier = Modifier.padding(AppSpacing.m),
            onDismiss = {}
        )
    }
}

@Preview(
    name = "Favorite Product - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun FavoriteProductItemDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        FavoriteProductItem(
            product = Product(
                id = 1,
                title = "Minimal ceramic vase",
                price = 29.99,
                description = "A beautiful minimalist ceramic vase for your home.",
                category = "Home & Decor",
                imageUrl = "",
                rating = 4.5,
                ratingCount = 120
            ),
            price = "€29.99",
            onClick = {},
            modifier = Modifier.padding(AppSpacing.m),
            onDismiss = {}
        )
    }
}