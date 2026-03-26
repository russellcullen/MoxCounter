package dev.russellcullen.moxcounter.ui.board

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.board.chooseLayoutDialogRobot
import dev.russellcullen.moxcounter.ui.board.dialog.ChooseLayoutDialog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for [ChooseLayoutDialog].
 */
@RunWith(AndroidJUnit4::class)
class ChooseLayoutDialogTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun test_player_count_dialog_is_displayed() {
        composeTestRule.setContent {
            ChooseLayoutDialog(onDismissRequest = {}, onLayoutSelect = {})
        }

        chooseLayoutDialogRobot(composeTestRule) {
            assertIsDisplayed(true)
        }
    }

    @Test
    fun test_selecting_two_players_invokes_callback_immediately() {
        var selectedLayout: PlayerLayout? = null
        composeTestRule.setContent {
            ChooseLayoutDialog(
                onDismissRequest = {},
                onLayoutSelect = { selectedLayout = it },
            )
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(2)
        }

        assert(selectedLayout?.numPlayers == 2) {
            "Expected numPlayers == 2, but was ${selectedLayout?.numPlayers}"
        }
    }

    @Test
    fun test_selecting_three_players_invokes_callback_immediately() {
        var selectedLayout: PlayerLayout? = null
        composeTestRule.setContent {
            ChooseLayoutDialog(
                onDismissRequest = {},
                onLayoutSelect = { selectedLayout = it },
            )
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(3)
        }

        assert(selectedLayout?.numPlayers == 3) {
            "Expected numPlayers == 3, but was ${selectedLayout?.numPlayers}"
        }
    }

    @Test
    fun test_selecting_four_players_shows_layout_selection_dialog() {
        composeTestRule.setContent {
            ChooseLayoutDialog(onDismissRequest = {}, onLayoutSelect = {})
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(4)
        }

        val layoutTitle = composeTestRule.activity.getString(R.string.layout_title)
        composeTestRule.onNodeWithText(layoutTitle).assertIsDisplayed()
    }

    @Test
    fun test_selecting_four_players_with_alternate_layout_invokes_callback() {
        var selectedLayout: PlayerLayout? = null
        composeTestRule.setContent {
            ChooseLayoutDialog(
                onDismissRequest = {},
                onLayoutSelect = { selectedLayout = it },
            )
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(4)
            tapLayoutOption(0)
        }

        assert(selectedLayout?.numPlayers == 4) {
            "Expected numPlayers == 4, but was ${selectedLayout?.numPlayers}"
        }
    }

    @Test
    fun test_selecting_six_players_shows_layout_selection_dialog() {
        composeTestRule.setContent {
            ChooseLayoutDialog(onDismissRequest = {}, onLayoutSelect = {})
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(6)
        }

        val layoutTitle = composeTestRule.activity.getString(R.string.layout_title)
        composeTestRule.onNodeWithText(layoutTitle).assertIsDisplayed()
    }

    @Test
    fun test_dismiss_is_called_after_selecting_two_players() {
        var dismissCount = 0
        composeTestRule.setContent {
            ChooseLayoutDialog(
                onDismissRequest = { dismissCount++ },
                onLayoutSelect = {},
            )
        }

        chooseLayoutDialogRobot(composeTestRule) {
            tapPlayerCount(2)
        }

        assert(dismissCount == 1) { "Expected dismiss to be called once, but was $dismissCount" }
    }

    @Test
    fun test_all_player_counts_are_shown() {
        composeTestRule.setContent {
            ChooseLayoutDialog(onDismissRequest = {}, onLayoutSelect = {})
        }

        (PlayerLayout.PLAYERS_MIN..PlayerLayout.PLAYERS_MAX).forEach { count ->
            composeTestRule.onNodeWithText(count.toString()).assertIsDisplayed()
        }
    }
}
