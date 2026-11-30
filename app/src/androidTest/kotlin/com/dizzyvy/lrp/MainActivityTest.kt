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

    @Test
    fun lifeDashboardCanSaveAndLoadTheActiveLife() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Advance One Year").performClick()
        composeRule.onNodeWithText("Save Life").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runCatching {
                composeRule.onNodeWithText("Save: completed").assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNodeWithText("Advance One Year").performClick()
        composeRule.onNodeWithText("Revision: 3").assertIsDisplayed()
        composeRule.onNodeWithText("Load Life").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runCatching {
                composeRule.onNodeWithText("Load: completed").assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNodeWithText("Revision: 2").assertIsDisplayed()
    }

    @Test
    fun crimeSectionCanStartAndCommitAnOperation() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Crime").performClick()
        composeRule.onNodeWithText("Start Criminal Operation").performClick()
        composeRule.onNodeWithText("Neighborhood network: PLANNING  -  heat 0").assertIsDisplayed()
        composeRule.onNodeWithText("Commit Operation").performClick()
        composeRule.onNodeWithText("Neighborhood network: ACTIVE  -  heat 25").assertIsDisplayed()
    }
}
