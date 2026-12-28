package com.ivetdev.store_mango.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivetdev.store_mango.ui.theme.Forest
import com.ivetdev.store_mango.ui.theme.StoremangoTheme
import com.ivetdev.store_mango.ui.theme.White

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Forest,
            contentColor = White
        )
    ) {
        Text(text = text)
    }
}

@Preview(name = "Button - Light", showBackground = true)
@Composable
private fun AppButtonLightPreview() {
    StoremangoTheme(darkTheme = false) {
        AppButton(
            text = "Explore products",
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(
    name = "Button - Dark",
    showBackground = true,
    backgroundColor = 0xFF1D2922
)
@Composable
private fun AppButtonDarkPreview() {
    StoremangoTheme(darkTheme = true) {
        AppButton(
            text = "Explore products",
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}