package com.example.carenest.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = CareBlue,
    onPrimary = Color.White,
    primaryContainer = CareBlueContainer,
    onPrimaryContainer = OnCareBlueContainer,
    secondary = CareTeal,
    onSecondary = Color.White,
    secondaryContainer = CareTealContainer,
    background = CareBackground,
    onBackground = CareOnSurface,
    surface = CareSurface,
    onSurface = CareOnSurface,
    onSurfaceVariant = CareOnSurfaceVariant,
    outline = CareOutline,
    error = CareError,
)

private val DarkColorScheme = darkColorScheme(
    primary = CareBlueDark,
    primaryContainer = CareBlueContainerDark,
    secondary = CareTealDark,
    background = CareBackgroundDark,
    onBackground = CareOnSurfaceDark,
    surface = CareSurfaceDark,
    onSurface = CareOnSurfaceDark,
    onSurfaceVariant = CareOnSurfaceVariantDark,
)

@Composable
fun CareNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is off by default: wallpaper-based palettes can reduce
    // contrast, and a consistent look is easier for older users to learn.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
