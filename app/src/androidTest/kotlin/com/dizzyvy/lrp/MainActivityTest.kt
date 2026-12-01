package com.dizzyvy.lrp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test

class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun nesShellDisplaysThePixelLifeHeader() {
        composeRule.onNodeWithText("LRP // LIFE SYSTEM").assertIsDisplayed()
    }

    @Test
    fun lifeDashboardCanStartAndAdvanceALife() {
        composeRule.onNodeWithText("Start Life").assertIsDisplayed()
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Alex Morgan").assertIsDisplayed()
        composeRule.onNodeWithText("Advance One Year").performClick()
        composeRule.onNodeWithText("Revision: 2").assertIsDisplayed()
    }

    @Test
    fun profileCanUpdatePlayableIdentity() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Profile").performScrollTo()
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Alex Morgan").performTextReplacement("Jordan Morgan")
        composeRule.onNodeWithText("Sample City").performTextReplacement("Northfield")
        composeRule.onNodeWithText("Save Identity").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Northfield").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Northfield").onFirst().assertIsDisplayed()
    }

    @Test
    fun profileCanStartBasicEducationAndEmployment() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Profile").performScrollTo()
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Complete Basic Education").performScrollTo()
        composeRule.onNodeWithText("Complete Basic Education").performClick()
        composeRule.onNodeWithText("Start Basic Employment").performScrollTo()
        composeRule.onNodeWithText("Start Basic Employment").performClick()
        composeRule.onNodeWithText("Education: COMPLETED").assertIsDisplayed()
        composeRule.onNodeWithText("Employment: EMPLOYED").assertIsDisplayed()
    }

    @Test
    fun familyViewDisplaysDerivedMemberAgesAfterAdvancement() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Advance One Year").performClick()
        composeRule.onNodeWithText("Family").performScrollTo()
        composeRule.onNodeWithText("Family").performClick()
        composeRule.onNodeWithText("Playable Character - Age 1").assertIsDisplayed()
        composeRule.onNodeWithText("Parent 1 - Age 26").assertIsDisplayed()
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
        composeRule.waitUntil(timeoutMillis = 15_000) {
            runCatching {
                composeRule.onNodeWithText("History entries: 2").assertIsDisplayed()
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
        composeRule.onNodeWithText("Crime").performScrollTo()
        composeRule.onNodeWithText("Crime").performClick()
        composeRule.onNodeWithText("Start Criminal Operation").performClick()
        composeRule.onNodeWithText("Neighborhood network: PLANNING  -  heat 0").assertIsDisplayed()
        composeRule.onNodeWithText("Commit Operation").performClick()
        composeRule.onNodeWithText("Neighborhood network: ACTIVE  -  heat 25").assertIsDisplayed()
    }

    @Test
    fun worldSectionCanPlanTravelExpeditionAndSuccessor() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("World").performScrollTo()
        composeRule.onNodeWithText("World").performClick()
        composeRule.onNodeWithText("Plan Travel").performScrollTo()
        composeRule.onNodeWithText("Plan Travel").performClick()
        composeRule.onNodeWithText("Travel plans: 1").performScrollTo()
        composeRule.onNodeWithText("Travel plans: 1").assertIsDisplayed()
        composeRule.onNodeWithText("Plan Expedition").performScrollTo()
        composeRule.onNodeWithText("Plan Expedition").performClick()
        composeRule.onNodeWithText("Expeditions: 1").performScrollTo()
        composeRule.onNodeWithText("Expeditions: 1").assertIsDisplayed()
        composeRule.onNodeWithText("Select Successor").performScrollTo()
        composeRule.onNodeWithText("Select Successor").performClick()
        composeRule.onNodeWithText("Succession selections: 1").performScrollTo()
        composeRule.onNodeWithText("Succession selections: 1").assertIsDisplayed()
    }

    @Test
    fun worldSectionCanCompleteTravelAndExpedition() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("World").performScrollTo()
        composeRule.onNodeWithText("World").performClick()
        composeRule.onNodeWithText("Plan Travel").performClick()
        composeRule.onNodeWithText("Complete Travel").performScrollTo()
        composeRule.onNodeWithText("Complete Travel").performClick()
        composeRule.onNodeWithText("Sample destination: COMPLETED").assertIsDisplayed()
        composeRule.onNodeWithText("Plan Expedition").performClick()
        composeRule.onNodeWithText("Complete Expedition").performScrollTo()
        composeRule.onNodeWithText("Complete Expedition").performClick()
        composeRule.onNodeWithText("Mountain route: RETURNED").assertIsDisplayed()
    }

    @Test
    fun financesSectionCanStartAndOperateABusiness() {
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Finances").performScrollTo()
        composeRule.onNodeWithText("Finances").performClick()
        composeRule.onNodeWithText("Start Business").performClick()
        composeRule.onNodeWithText("Morgan Workshop: PLANNING").assertIsDisplayed()
        composeRule.onNodeWithText("Run Business Cycle").performClick()
        composeRule.onNodeWithText("Morgan Workshop: OPERATING").assertIsDisplayed()
    }

    @Test
    fun newLifeCanChooseHouseholdComposition() {
        composeRule.onNodeWithText("Parents: 2").assertIsDisplayed()
        composeRule.onNodeWithText("- Parent").performClick()
        composeRule.onNodeWithText("Parents: 1").assertIsDisplayed()
        composeRule.onNodeWithText("+ Sibling").performClick()
        composeRule.onNodeWithText("Siblings: 1").assertIsDisplayed()
        composeRule.onNodeWithText("Start Life").performClick()
        composeRule.onNodeWithText("Alex Morgan").assertIsDisplayed()
        composeRule.onNodeWithText("Family").performScrollTo()
        composeRule.onNodeWithText("Family").performClick()
        composeRule.onNodeWithText("Family members: 3").assertIsDisplayed()
    }
}
