package dev.russellcullen.moxcounter.robot.board

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.BaseRobot

internal fun rollDiceDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: RollDiceDialogRobot.() -> Unit,
) = RollDiceDialogRobot(composeTestRule).apply(actions)

internal class RollDiceDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {
    private val dialog by lazy { onNode(isDialog()) }
    private val rollButton by lazy { onNodeWithText(string(R.string.roll_cta)) }

    fun tapDie(sides: Int) {
        onNodeWithText(sides.toString()).performClick()
    }

    fun tapRoll() {
        rollButton.performClick()
    }

    fun assertRollButtonEnabled(enabled: Boolean) {
        if (enabled) rollButton.assertIsEnabled() else rollButton.assertIsNotEnabled()
    }

    override fun assertIsDisplayed(isDisplayed: Boolean) {
        if (isDisplayed) {
            dialog.assertIsDisplayed()
        } else {
            dialog.assertIsNotDisplayed()
        }
    }
}
