package com.ivetdev.store_mango.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.R
import com.ivetdev.store_mango.ui.theme.Forest
import com.ivetdev.store_mango.ui.theme.MutedText
import com.ivetdev.store_mango.ui.theme.StoremangoTheme

@Composable
fun Loading(
    message: String = stringResource(R.string.common_loading)
){
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = Forest,
            strokeWidth = 3.dp
        )

        Text(
            text = message,
            color = MutedText
        )
    }
}


@Preview(name = "Loading - Light", showBackground = true)
@Composable
private fun LoadingLightPreview() {
    StoremangoTheme(darkTheme = false) {
        Loading()
    }
}

@Preview(
    name = "Loading - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun LoadingDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        Loading()
    }
}