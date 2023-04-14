package dev.russellcullen.moxcounter.robot.player

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.BaseRobot
import dev.russellcullen.moxcounter.utils.hasOnClickLabel

internal fun iconSelectorRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: IconSelectorRobot.() -> Unit,
) = IconSelectorRobot(composeTestRule).apply(actions)

internal class IconSelectorRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {

    private val dismissBackground by lazy { onNode(hasOnClickLabel(string(R.string.icon_selector_dismiss_label))) }
    private val iconButtons by lazy { onAllNodesWithContentDescription(string(R.string.icon_selection_label)) }

    fun tapOnBackground() {
        dismissBackground.performClick()
    }

    fun tapIcon(index: Int) {
        iconButtons[index].performClick()
    }

    fun assertSelectorCount(count: Int) {
        iconButtons.assertCountEquals(count)
    }
}
