package com.wetter.ski.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Placeholder palette. The real tokens are ported from `app/common/global.colors.scss`
// (light-dark() pairs) in the design-system work package.
private val LightColors = lightColorScheme(
    primary = Color(0xFF054798),
    secondary = Color(0xFF398FF9),
    tertiary = Color(0xFFFBBB21),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC7FC),
    secondary = Color(0xFF398FF9),
    tertiary = Color(0xFFFBBB21),
)

@Composable
fun SkiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content,
    )
}
