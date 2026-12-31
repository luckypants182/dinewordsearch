package com.luckypantsstudios.dinewordsearch.ui

import android.content.ComponentName
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luckypantsstudios.dinewordsearch.MainActivity
import com.luckypantsstudios.dinewordsearch.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launcherActivityRequestsPortraitOrientation() {
        val activityInfo = composeRule.activity.packageManager.getActivityInfo(
            ComponentName(composeRule.activity, MainActivity::class.java),
            PackageManager.GET_META_DATA
        )

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, activityInfo.screenOrientation)
    }

    @Test
    fun splashSpacingRespectsSystemBarsAndCentersMessage() {
        val resources = composeRule.activity.resources
        val insets = ViewCompat.getRootWindowInsets(composeRule.activity.window.decorView)
        requireNotNull(insets)
        val safeArea = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val windowHeight = composeRule.activity.window.decorView.height
        val header = composeRule.onNodeWithText(resources.getString(R.string.splash_brand_tagline))
            .fetchSemanticsNode().boundsInRoot
        val motif = composeRule.onNodeWithTag("splash_motif").fetchSemanticsNode().boundsInRoot
        val message = composeRule.onNodeWithTag("splash_message").fetchSemanticsNode().boundsInRoot
        val button = composeRule.onNodeWithText(resources.getString(R.string.splash_get_started))
            .fetchSemanticsNode().boundsInRoot
        val minimumHeaderSpacing = with(composeRule.density) { 24.dp.toPx() }

        assertTrue("Header is too close to the system bar", header.top >= safeArea.top + minimumHeaderSpacing - 1f)
        assertEquals((motif.bottom + button.top) / 2f, message.center.y, 1f)
        assertTrue("Button overlaps the system bar", button.bottom <= windowHeight - safeArea.bottom)
    }

    @Test
    fun getStartedOpensMainMenuAndBackReturnsToSplash() {
        val resources = composeRule.activity.resources

        composeRule.onNodeWithText(resources.getString(R.string.splash_get_started)).performClick()
        composeRule.onNodeWithText(resources.getString(R.string.main_menu_title)).assertIsDisplayed()
        // The puzzle loads in the background.
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("daily_discovery_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daily_discovery_card").assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.daily_discovery_play_action)).performClick()
        composeRule.onNodeWithText(resources.getString(R.string.puzzle_launch_back)).assertIsDisplayed()
        composeRule.onNodeWithText(resources.getString(R.string.puzzle_launch_back)).performClick()
        composeRule.onNodeWithTag("daily_discovery_card").assertIsDisplayed()
    }
}
