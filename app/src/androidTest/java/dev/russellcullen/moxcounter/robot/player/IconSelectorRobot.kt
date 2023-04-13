package dev.russellcullen.moxcounter.robot.player

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import dev.russellcullen.moxcounter.R
import dev.russellcullen.moxcounter.robot.BaseRobot
import dev.russellcullen.moxcounter.utils.hasOnClickLabel
import dev.russellcullen.moxcounter.utils.hasRole

internal fun iconSelectorRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
    actions: IconSelectorRobot.() -> Unit,
) = IconSelectorRobot(composeTestRule).apply(actions)

internal class IconSelectorRobot(
    composeTestRule: AndroidComposeTestRule<*, *>,
) : BaseRobot(composeTestRule) {

    private val dismissBackground by lazy {
        onNode(hasOnClickLabel(string(R.string.icon_selector_dismiss_label)))
    }

    fun tapOnBackground() {
        dismissBackground.performClick()
    }

    fun tapIcon(index: Int) {
        onAllNodes(hasRole(Role.Button))[index]
            .performClick()
    }

    fun assertSelectorCount(count: Int) {
        onAllNodes(hasRole(Role.Button))
            .assertCountEquals(count)
    }

    fun assertSelectorVisibility(isVisible: Boolean) {
        assert(onRoot().onChildren().fetchSemanticsNodes().isNotEmpty() == isVisible)
    }
}
