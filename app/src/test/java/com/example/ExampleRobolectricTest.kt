package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@Ignore("Robolectric android-all-instrumented jar download requires external Maven access unavailable in this offline test sandbox")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches MatchIQ AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MatchIQ AI", appName)
    }

    @Test
    fun `home dashboard renders and bottom tabs navigate cleanly`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Quantitative Football Intelligence").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_matches").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Matches & Fixtures Explorer").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_analysis").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Quantitative Analysis Workspace").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_assistant").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("MatchIQ AI Assistant").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_tab_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Platform Settings & Providers").assertIsDisplayed()
    }
}
