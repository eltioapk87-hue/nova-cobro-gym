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
    primary = NovaElectricBlue,
    onPrimary = Color.White,
    primaryContainer = NovaPrimaryContainerDark,
    onPrimaryContainer = NovaOnPrimaryContainerDark,
    secondary = NovaCyanGlow,
    onSecondary = NovaMidnightDark,
    secondaryContainer = NovaNavyHighlight,
    onSecondaryContainer = NovaSilverPure,
    tertiary = NovaSilverMetallic,
    onTertiary = NovaMidnightDark,
    background = NovaMidnightDark,
    onBackground = NovaTextPrimaryDark,
    surface = NovaNavySurface,
    onSurface = NovaTextPrimaryDark,
    surfaceVariant = NovaNavyCard,
    onSurfaceVariant = NovaTextSecondaryDark,
    outline = NovaNavyCardBorder,
    outlineVariant = NovaSilverBorder,
    error = NovaRed,
    onError = Color.White,
    errorContainer = NovaRedContainerDark,
    onErrorContainer = NovaRedTextDark
)

private val LightColorScheme = lightColorScheme(
    primary = NovaElectricBlue,
    onPrimary = Color.White,
    primaryContainer = NovaPrimaryContainerLight,
    onPrimaryContainer = NovaOnPrimaryContainerLight,
    secondary = NovaDeepElectric,
    onSecondary = Color.White,
    secondaryContainer = NovaLightSurfaceVariant,
    onSecondaryContainer = NovaTextPrimaryLight,
    tertiary = NovaSilverDark,
    onTertiary = Color.White,
    background = NovaLightBackground,
    onBackground = NovaTextPrimaryLight,
    surface = NovaLightSurface,
    onSurface = NovaTextPrimaryLight,
    surfaceVariant = NovaLightSurfaceVariant,
    onSurfaceVariant = NovaTextSecondaryLight,
    outline = NovaLightBorder,
    outlineVariant = NovaLightBorderSubtle,
    error = NovaRed,
    onError = Color.White,
    errorContainer = NovaRedContainerLight,
    onErrorContainer = NovaRedTextLight
)

@Composable
fun NovaCobroTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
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

// Alias for compatibility
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    NovaCobroTheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        content = content
    )
}
