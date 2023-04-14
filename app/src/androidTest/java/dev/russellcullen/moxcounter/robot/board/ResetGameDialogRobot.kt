package dev.russellcullen.moxcounter.robot.board

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.robot.BaseRobot
import dev.russellcullen.moxcounter.utils.hasRole

internal fun resetGameDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: ResetGameDialogRobot.() -> Unit,
) = ResetGameDialogRobot(composeTestRule).apply(actions)

internal class ResetGameDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {

    private val dialog by lazy { onNode(isDialog()) }
    private val buttons by lazy { onAllNodes(hasRole(Role.Button)) }

    fun tapLife(index: Int) {
        buttons[index].performClick()
    }

    override fun assertIsDisplayed(isDisplayed: Boolean) {
        if (isDisplayed) {
            dialog.assertIsDisplayed()
        } else {
            dialog.assertIsNotDisplayed()
        }
    }
}
