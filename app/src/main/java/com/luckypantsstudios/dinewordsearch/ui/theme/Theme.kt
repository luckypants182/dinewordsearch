package com.luckypantsstudios.dinewordsearch.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

internal val DarkColorScheme = darkColorScheme(
    primary = DarkColors.primary,
    onPrimary = DarkColors.onPrimary,
    secondary = DarkColors.accent,
    onSecondary = DarkColors.background,
    tertiary = DarkColors.coolSurface,
    onTertiary = DarkColors.foreground,
    background = DarkColors.background,
    onBackground = DarkColors.foreground,
    surface = DarkColors.background,
    onSurface = DarkColors.foreground,
    surfaceVariant = DarkColors.warmSurface,
    onSurfaceVariant = DarkColors.mutedForeground,
    outlineVariant = DarkColors.divider
)

internal val LightColorScheme = lightColorScheme(
    primary = LightColors.primary,
    onPrimary = LightColors.onPrimary,
    secondary = LightColors.accent,
    onSecondary = LightColors.background,
    tertiary = LightColors.coolSurface,
    onTertiary = LightColors.foreground,
    background = LightColors.background,
    onBackground = LightColors.foreground,
    surface = LightColors.background,
    onSurface = LightColors.foreground,
    surfaceVariant = LightColors.warmSurface,
    onSurfaceVariant = LightColors.mutedForeground,
    outlineVariant = LightColors.divider
)

@Composable
fun DineWordSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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