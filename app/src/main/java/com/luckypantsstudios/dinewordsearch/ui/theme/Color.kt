package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.ui.graphics.Color

data class ColorTheme(
    val background: Color,
    val primary: Color,
    val onPrimary: Color,
    val warmSurface: Color,
    val coolSurface: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val accent: Color,
    val divider: Color
)

// Dark Mode - Color Theme
val DarkColors = ColorTheme(
    background = Color(0xFF272B29),
    primary = Color(0xFF7BC5BE),
    onPrimary = Color(0xFF272B29),
    warmSurface = Color(0xFF3A3F3A),
    coolSurface = Color(0xFF2E403C),
    foreground = Color(0xFFF6EFE2),
    mutedForeground = Color(0xFFCCC7BC),
    accent = Color(0xFFD6B68B),
    divider = Color(0xFF4A504B)
)

// Light Mode - Color Theme
val LightColors = ColorTheme(
    background = Color(0xFFF6EFE2),
    primary = Color(0xFF176C6B),
    onPrimary = Color(0xFFF6EFE2),
    warmSurface = Color(0xFFE9D7C1),
    coolSurface = Color(0xFFDCEBE5),
    foreground = Color(0xFF272B29),
    mutedForeground = Color(0xFF625F58),
    accent = Color(0xFFA34630),
    divider = Color(0xFFDED6C8)
)

internal val DarkSplashMotifColor = Color(0xFFD9D9D9)
internal val LightSplashMotifColor = Color.Black
