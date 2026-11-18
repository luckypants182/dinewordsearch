package com.luckypantsstudios.dinewordsearch.ui.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorContrastTest {
    @Test
    fun lightMutedForegroundHasSufficientContrastOnWarmSurface() {
        val foreground = LightColors.mutedForeground.luminance()
        val background = LightColors.warmSurface.luminance()
        val contrast = (maxOf(foreground, background) + 0.05f) /
            (minOf(foreground, background) + 0.05f)

        assertTrue("Expected at least 4.5:1 contrast, got $contrast:1", contrast >= 4.5f)
    }
}
