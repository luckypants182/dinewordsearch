package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorThemeTest {
    @Test
    fun darkPaletteContainsDesignTokens() {
        assertEquals(
            ColorTheme(
                background = Color(0xFF272B29),
                primary = Color(0xFF7BC5BE),
                onPrimary = Color(0xFF272B29),
                warmSurface = Color(0xFF3A3F3A),
                coolSurface = Color(0xFF2E403C),
                foreground = Color(0xFFF6EFE2),
                mutedForeground = Color(0xFFCCC7BC),
                accent = Color(0xFFD6B68B),
                divider = Color(0xFF4A504B)
            ),
            DarkColors
        )
    }

    @Test
    fun lightPaletteContainsDesignTokens() {
        assertEquals(
            ColorTheme(
                background = Color(0xFFF6EFE2),
                primary = Color(0xFF176C6B),
                onPrimary = Color(0xFFF6EFE2),
                warmSurface = Color(0xFFE9D7C1),
                coolSurface = Color(0xFFDCEBE5),
                foreground = Color(0xFF272B29),
                mutedForeground = Color(0xFF625F58),
                accent = Color(0xFFA34630),
                divider = Color(0xFFDED6C8)
            ),
            LightColors
        )
    }

    @Test
    fun materialSchemesMapPaletteRoles() {
        assertSchemeMapsPalette(DarkColors, DarkColorScheme)
        assertSchemeMapsPalette(LightColors, LightColorScheme)
    }

    private fun assertSchemeMapsPalette(palette: ColorTheme, scheme: ColorScheme) {
        assertEquals(palette.primary, scheme.primary)
        assertEquals(palette.onPrimary, scheme.onPrimary)
        assertEquals(palette.accent, scheme.secondary)
        assertEquals(palette.background, scheme.onSecondary)
        assertEquals(palette.coolSurface, scheme.tertiary)
        assertEquals(palette.background, scheme.background)
        assertEquals(palette.foreground, scheme.onBackground)
        assertEquals(palette.background, scheme.surface)
        assertEquals(palette.foreground, scheme.onSurface)
        assertEquals(palette.warmSurface, scheme.surfaceVariant)
        assertEquals(palette.mutedForeground, scheme.onSurfaceVariant)
        assertEquals(palette.divider, scheme.outlineVariant)
    }
}
