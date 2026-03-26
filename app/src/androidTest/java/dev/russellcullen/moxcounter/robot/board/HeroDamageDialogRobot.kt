package dev.russellcullen.moxcounter.robot.board

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.robot.BaseRobot

internal fun heroDamageDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: HeroDamageDialogRobot.() -> Unit,
) = HeroDamageDialogRobot(composeTestRule).apply(actions)

internal class HeroDamageDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {
    private val dialog by lazy { onNode(isDialog()) }
    private val clickableNodes by lazy { onAllNodes(hasClickAction()) }

    fun tapButton(index: Int) {
        clickableNodes[index].performClick()
    }

    override fun assertIsDisplayed(isDisplayed: Boolean) {
        if (isDisplayed) {
            dialog.assertIsDisplayed()
        } else {
            dialog.assertIsNotDisplayed()
        }
    }
}
