package com.ivetdev.store_mango.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.ui.theme.AppSpacing
import com.ivetdev.store_mango.ui.theme.Forest
import com.ivetdev.store_mango.ui.theme.MutedText
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun EmptyState(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        Text(
            text = title,
            color = Forest,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = message,
            color = MutedText
        )
    }
}


@Preview(name = "Empty State - Light", showBackground = true)
@Composable
private fun EmptyStateLightPreview() {
    StoremangoTheme(darkTheme = false) {
        EmptyState(
            title = "No favorites yet",
            message = "Products you save will appear here."
        )
    }
}

@Preview(
    name = "Empty State - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun EmptyStateDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        EmptyState(
            title = "No favorites yet",
            message = "Products you save will appear here."
        )
    }
}