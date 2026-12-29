
package com.ivetdev.store_mango.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.ui.theme.AppSpacing
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showSearch: Boolean = false,
    onSearchClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = AppSpacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (showSearch) {
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.common_search),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Preview(name = "TopBar - Light", showBackground = true)
@Composable
private fun AppTopBarLightPreview() {
    StoremangoTheme(darkTheme = false) {
        AppTopBar(
            title = stringResource(R.string.products_title),
            showSearch = true
        )
    }
}

@Preview(
    name = "TopBar - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun AppTopBarDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        AppTopBar(
            title = stringResource(R.string.products_title),
            showSearch = true
        )
    }
}
