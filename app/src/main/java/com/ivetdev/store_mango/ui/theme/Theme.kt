
package com.ivetdev.store_mango.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = White,

    secondary = Sage,
    onSecondary = White,

    tertiary = Terracotta,
    onTertiary = White,

    background = WarmCream,
    onBackground = Forest,

    surface = SoftWhite,
    onSurface = Forest,

    surfaceVariant = Sand,
    onSurfaceVariant = MutedText,

    outline = LightBorder,

    error = ErrorRed,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = Sage,
    onPrimary = DarkForest,

    secondary = Sand,
    onSecondary = DarkForest,

    tertiary = Terracotta,
    onTertiary = White,

    background = DarkForest,
    onBackground = WarmCream,

    surface = Forest,
    onSurface = WarmCream,

    surfaceVariant = Forest,
    onSurfaceVariant = Sand,

    outline = MutedText,

    error = ErrorRed,
    onError = White
)

@Composable
fun StoremangoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
