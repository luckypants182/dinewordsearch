package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.luckypantsstudios.dinewordsearch.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyTest {
    @Test
    fun fontFamiliesUseBundledResources() {
        assertEquals(FontFamily(Font(R.font.navajo_times_new_roman, FontWeight.Normal)), NavajoTimesNewRoman)
        assertEquals(FontFamily(Font(R.font.navajo_verdana, FontWeight.Normal)), NavajoVerdana)
        assertEquals(FontFamily(Font(R.font.verdana, FontWeight.Normal)), Verdana)
    }

    @Test
    fun splashStylesContainDesignTokens() {
        assertEquals(TextStyle(fontFamily = NavajoVerdana, fontWeight = FontWeight.Normal, fontSize = 72.sp, lineHeight = 80.sp), SplashWordmark)
        assertEquals(TextStyle(fontFamily = Verdana, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp), SplashHeadline)
        assertEquals(TextStyle(fontFamily = Verdana, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 3.sp), SplashSectionLabel)
        assertEquals(TextStyle(fontFamily = Verdana, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp), SplashTagline)
        assertEquals(TextStyle(fontFamily = Verdana, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp), SplashBody)
        assertEquals(SplashBody.copy(fontFamily = NavajoVerdana), SplashDescription)
        assertEquals(TextStyle(fontFamily = Verdana, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp), SplashButtonLabel)
    }

    @Test
    fun materialTypographyMapsSplashStyles() {
        assertEquals(SplashWordmark, Typography.displayLarge)
        assertEquals(SplashHeadline, Typography.headlineLarge)
        assertEquals(SplashBody, Typography.bodyLarge)
        assertEquals(SplashBody, Typography.bodyMedium)
        assertEquals(SplashTagline, Typography.labelSmall)
        assertEquals(SplashSectionLabel, Typography.labelMedium)
        assertEquals(SplashButtonLabel, Typography.labelLarge)
    }

    @Test
    fun allMaterialTypographyUsesVerdanaFamilies() {
        val styles = listOf(
            Typography.displayLarge,
            Typography.displayMedium,
            Typography.displaySmall,
            Typography.headlineLarge,
            Typography.headlineMedium,
            Typography.headlineSmall,
            Typography.titleLarge,
            Typography.titleMedium,
            Typography.titleSmall,
            Typography.bodyLarge,
            Typography.bodyMedium,
            Typography.bodySmall,
            Typography.labelLarge,
            Typography.labelMedium,
            Typography.labelSmall
        )
        styles.forEach { style ->
            assertTrue(
                "Unexpected font family: ${style.fontFamily}",
                style.fontFamily == Verdana || style.fontFamily == NavajoVerdana
            )
        }
    }
}
