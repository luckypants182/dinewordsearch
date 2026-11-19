package com.luckypantsstudios.dinewordsearch.ui.splash

import com.luckypantsstudios.dinewordsearch.ui.components.splash.splashHeaderTop
import org.junit.Assert.assertEquals
import org.junit.Test

class SplashContentTest {
    @Test
    fun centersHeaderAboveFittedMotif() {
        assertEquals(95, splashHeaderTop(554, 1000, 0, 600, 554f / 482f, 69))
        assertEquals(104, splashHeaderTop(554, 1000, 20, 600, 554f / 482f, 69))
    }

    @Test
    fun centersHeaderAboveWidthLimitedTabletMotif() {
        assertEquals(125, splashHeaderTop(1000, 1200, 24, 600, 554f / 482f, 88))
    }

    @Test
    fun keepsHeaderAtTopWhenSpaceAboveMotifIsTooSmall() {
        assertEquals(0, splashHeaderTop(800, 360, 24, 600, 554f / 482f, 100))
    }
}
