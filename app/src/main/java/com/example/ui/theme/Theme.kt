package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = GeoCardWhite,
    onPrimary = GeoCardBlack,
    secondary = GeoBluePrimary,
    onSecondary = GeoCardWhite,
    tertiary = SlateSteel,
    onTertiary = GeoCardWhite,
    background = Color(0xFF0F0F12),
    onBackground = GeoBackground,
    surface = Color(0xFF1E1E24),
    onSurface = GeoBackground,
    surfaceVariant = Color(0xFF2C2C35),
    onSurfaceVariant = GeoBackground
)

private val LightColorScheme = lightColorScheme(
    primary = GeoCardBlack,
    onPrimary = GeoCardWhite,
    secondary = GeoBluePrimary,
    onSecondary = GeoCardWhite,
    tertiary = SlateSteel,
    onTertiary = GeoCardWhite,
    background = GeoBackground,
    onBackground = GeoTextDark,
    surface = GeoCardWhite,
    onSurface = GeoTextDark,
    surfaceVariant = GeoBorderLight,
    onSurfaceVariant = GeoTextDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Turned off to guarantee high fidelity luxury branding
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

