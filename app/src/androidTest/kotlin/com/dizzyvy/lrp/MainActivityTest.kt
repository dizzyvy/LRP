package com.dizzyvy.lrp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun lifeDashboardCanStartAndAdvanceALife() {
        composeRule.onNodeWithText("Start Life").assertIsDisplayed()
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Alex Morgan").assertIsDisplayed()
        composeRule.onNodeWithText("Advance One Year").performClick()
        composeRule.onNodeWithText("Revision: 2").assertIsDisplayed()
    }
}
