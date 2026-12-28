package com.ivetdev.store_mango.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import com.ivetdev.store_mango.ui.theme.Terracotta
import com.ivetdev.store_mango.ui.theme.MutedText

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isFavorite) {
                Icons.Filled.Favorite
            } else {
                Icons.Outlined.FavoriteBorder
            },
            contentDescription = if (isFavorite) {
                "Remove from favorites"
            } else {
                "Add to favorites"
            },
            tint = if (isFavorite) Terracotta else MutedText
        )
    }
}

@Preview(name = "Favorite - Light", showBackground = true)
@Composable
private fun FavoriteLightPreview() {
    StoremangoTheme(darkTheme = false) {
        FavoriteButton(
            isFavorite = false,
            onClick = {}
        )
    }
}

@Preview(
    name = "Favorite - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun FavoriteDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        FavoriteButton(
            isFavorite = true,
            onClick = {}
        )
    }
}
