package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashMotifThemeTest {
    @Test
    fun motifOpacityMatchesTheme() {
        assertEquals(0.10f, splashMotifAlpha(darkTheme = true), 0f)
        assertEquals(0.15f, splashMotifAlpha(darkTheme = false), 0f)
    }

    @Test
    fun motifColorMatchesTheme() {
        assertEquals(Color(0xFFD9D9D9), splashMotifColor(darkTheme = true))
        assertEquals(Color.Black, splashMotifColor(darkTheme = false))
    }
}
