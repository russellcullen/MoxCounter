package dev.russellcullen.moxcounter.ui.board

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.robot.board.rollDiceDialogRobot
import dev.russellcullen.moxcounter.ui.board.dialog.RollDiceDialog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [RollDiceDialog].
 */
@RunWith(AndroidJUnit4::class)
class RollDiceDialogTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun test_dialog_is_displayed() {
        composeTestRule.setContent {
            RollDiceDialog(onDismissRequest = {})
        }

        rollDiceDialogRobot(composeTestRule) {
            assertIsDisplayed(true)
        }
    }

    @Test
    fun test_roll_button_is_disabled_before_die_selection() {
        composeTestRule.setContent {
            RollDiceDialog(onDismissRequest = {})
        }

        rollDiceDialogRobot(composeTestRule) {
            assertRollButtonEnabled(false)
        }
    }

    @Test
    fun test_roll_button_is_enabled_after_selecting_a_die() {
        composeTestRule.setContent {
            RollDiceDialog(onDismissRequest = {})
        }

        rollDiceDialogRobot(composeTestRule) {
            tapDie(20)
            assertRollButtonEnabled(true)
        }
    }

    @Test
    fun test_rolling_shows_result_dialog() {
        composeTestRule.setContent {
            RollDiceDialog(onDismissRequest = {})
        }

        rollDiceDialogRobot(composeTestRule) {
            tapDie(6)
            tapRoll()
        }

        assert(composeTestRule.onAllNodes(isDialog()).fetchSemanticsNodes().size >= 2) {
            "Expected a result dialog to appear after rolling"
        }
    }

    @Test
    fun test_all_standard_die_options_are_visible() {
        composeTestRule.setContent {
            RollDiceDialog(onDismissRequest = {})
        }

        listOf(2, 4, 6, 8, 10, 12, 20).forEach { sides ->
            composeTestRule.onNodeWithText(sides.toString()).assertIsDisplayed()
        }
    }
}
