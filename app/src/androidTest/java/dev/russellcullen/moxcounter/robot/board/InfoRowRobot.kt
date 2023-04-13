package dev.russellcullen.moxcounter.robot.board

import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.BaseRobot

internal fun infoRowRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: InfoRowRobot.() -> Unit,
) = InfoRowRobot(composeTestRule).apply(actions)

internal class InfoRowRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {

    private val layoutButton by lazy { onNodeWithContentDescription(string(R.string.change_layout_label)) }
    private val refreshButton by lazy { onNodeWithContentDescription(string(R.string.reset_game_label)) }
    private val diceButton by lazy { onNodeWithContentDescription(string(R.string.roll_dice_label)) }
    private val closeButton by lazy { onNodeWithContentDescription(string(R.string.hide_info_label)) }

    fun tapLayoutButton() {
        layoutButton.performClick()
    }

    fun tapRefreshButton() {
        refreshButton.performClick()
    }

    fun tapDiceButton() {
        diceButton.performClick()
    }

    fun tapCloseButton() {
        closeButton.performClick()
    }
}
