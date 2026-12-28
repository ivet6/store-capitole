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
import androidx.compose.ui.tooling.preview.Preview
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun BottomBar(
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    val items = listOf(
        Triple("Products", Icons.Outlined.Home, "Products"),
        Triple("Favorites", Icons.Outlined.FavoriteBorder, "Favorites"),
        Triple("Profile", Icons.Outlined.PersonOutline, "Profile")
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { (label, icon, route) ->
            NavigationBarItem(
                selected = selectedItem == route,
                onClick = { onItemSelected(route) },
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
