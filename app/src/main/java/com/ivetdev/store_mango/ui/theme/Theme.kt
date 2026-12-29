
package com.ivetdev.store_mango.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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

    surfaceVariant = Color(0xFF35463B),
    onSurfaceVariant = Color(0xFFD0D8CD),

    outline = Color(0xFF66776A),

    error = Color(0xFFEF9A9A),
    onError = DarkForest
)

@Composable
fun StoremangoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
