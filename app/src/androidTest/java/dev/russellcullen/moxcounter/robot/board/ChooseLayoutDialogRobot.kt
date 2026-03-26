package dev.russellcullen.moxcounter.robot.board

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.BaseRobot

internal fun chooseLayoutDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: ChooseLayoutDialogRobot.() -> Unit,
) = ChooseLayoutDialogRobot(composeTestRule).apply(actions)

internal class ChooseLayoutDialogRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {
    private val dialog by lazy { onNode(isDialog()) }
    private val layoutOptions by lazy {
        onAllNodes(hasContentDescription(string(R.string.layout_selection_label)))
    }

    fun tapPlayerCount(count: Int) {
        onNodeWithText(count.toString()).performClick()
    }

    fun tapLayoutOption(index: Int) {
        layoutOptions[index].performClick()
    }

    override fun assertIsDisplayed(isDisplayed: Boolean) {
        if (isDisplayed) {
            dialog.assertIsDisplayed()
        } else {
            dialog.assertIsNotDisplayed()
        }
    }
}
