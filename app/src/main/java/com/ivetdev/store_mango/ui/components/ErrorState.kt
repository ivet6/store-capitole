package com.ivetdev.store_mango.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.ui.theme.AppSpacing
import com.ivetdev.store_mango.ui.theme.ErrorRed
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
    ) {
        Text(
            text = message,
            color = ErrorRed
        )

        AppButton(
            text = stringResource(R.string.common_retry),
            onClick = onRetry
        )
    }
}


@Preview(name = "Error State - Light", showBackground = true)
@Composable
private fun ErrorStateLightPreview() {
    StoremangoTheme(darkTheme = false) {
        ErrorState(
            message = "Something went wrong. Please try again.",
            onRetry = {}
        )
    }
}

@Preview(
    name = "Error State - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun ErrorStateDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        ErrorState(
            message = "Something went wrong. Please try again.",
            onRetry = {}
        )
    }
}