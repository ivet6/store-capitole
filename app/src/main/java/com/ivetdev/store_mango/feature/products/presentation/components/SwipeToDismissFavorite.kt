
package com.ivetdev.store_mango.feature.products.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

/**
 * Allows a favorite product to be dismissed by swiping it to the left.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDismissFavorite(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier .clip(RoundedCornerShape(16.dp)),
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove favorite",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        },
        content = {
            content()
        }
    )
}

@Preview(name = "Swipe to Dismiss - Light", showBackground = true)
@Composable
private fun SwipeToDismissFavoriteLightPreview() {
    StoremangoTheme(darkTheme = false) {
        SwipeToDismissFavorite(
            onDismiss = {},
            modifier = Modifier.padding(16.dp)
        ) {
            PreviewFavoriteContent()
        }
    }
}

@Preview(
    name = "Swipe to Dismiss - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun SwipeToDismissFavoriteDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        SwipeToDismissFavorite(
            onDismiss = {},
            modifier = Modifier.padding(16.dp)
        ) {
            PreviewFavoriteContent()
        }
    }
}

@Composable
private fun PreviewFavoriteContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
