package com.chemomate.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Rose50,
    onPrimary = Color.White,
    primaryContainer = Rose90,
    onPrimaryContainer = Rose10,
    secondary = Plum40,
    onSecondary = Color.White,
    secondaryContainer = Plum90,
    onSecondaryContainer = Plum20,
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Color(0xFF2E1500),
    background = SurfaceLight,
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF534349),
    outline = Color(0xFF847378),
    outlineVariant = Color(0xFFD6C2C8)
)

private val DarkColorScheme = darkColorScheme(
    primary = Rose80,
    onPrimary = Rose20,
    primaryContainer = Rose30,
    onPrimaryContainer = Rose90,
    secondary = Plum80,
    onSecondary = Plum20,
    secondaryContainer = Plum30,
    onSecondaryContainer = Plum90,
    tertiary = Amber80,
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = Color(0xFF5F4100),
    onTertiaryContainer = Amber90,
    background = SurfaceDarkRose,
    onBackground = Color(0xFFE8E0E4),
    surface = CardDarkRose,
    onSurface = Color(0xFFE8E0E4),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFD6C2C8),
    outline = Color(0xFF9E8C92),
    outlineVariant = Color(0xFF514347)
)

@Composable
fun ChemoMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
