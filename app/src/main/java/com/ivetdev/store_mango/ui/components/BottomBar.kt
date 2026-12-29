
package com.ivetdev.store_mango.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.feature.navigation.Screen
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun BottomBar(
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    val items = listOf(
        Triple(
            Screen.Products.route,
            Icons.Outlined.Home,
            stringResource(R.string.navigation_products)
        ),
        Triple(
            Screen.Favorites.route,
            Icons.Outlined.FavoriteBorder,
            stringResource(R.string.navigation_favorites)
        ),
        Triple(
            "profile",
            Icons.Outlined.PersonOutline,
            stringResource(R.string.navigation_profile)
        )
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = selectedItem == route,
                onClick = { onItemSelected(route) },
                enabled = route != "profile",
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview(name = "BottomBar - Light", showBackground = true)
@Composable
private fun BottomBarLightPreview() {
    StoremangoTheme(darkTheme = false) {
        BottomBar(
            selectedItem = "Products",
            onItemSelected = {}
        )
    }
}

@Preview(
    name = "BottomBar - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun BottomBarDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        BottomBar(
            selectedItem = "Favorites",
            onItemSelected = {}
        )
    }
}
