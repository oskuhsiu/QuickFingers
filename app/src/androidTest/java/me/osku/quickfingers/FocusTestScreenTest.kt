package me.osku.quickfingers

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class FocusTestScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testInitialState() {
        composeTestRule.setContent {
            FocusTestScreen(onGameEnd = {})
        }

        composeTestRule.onNodeWithText("Click the square to start").assertExists()
    }

    @Test
    fun testGameFlow() {
        composeTestRule.setContent {
            FocusTestScreen(onGameEnd = {})
        }

        // Start the game
        composeTestRule.onNodeWithText("Click the square to start").performClick()

        // TODO: Add more assertions to test the game flow
    }
}