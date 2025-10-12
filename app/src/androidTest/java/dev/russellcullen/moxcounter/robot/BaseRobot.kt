package dev.russellcullen.moxcounter.robot

import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onRoot

internal open class BaseRobot(
    private val composeTestRule: AndroidComposeTestRule<*, *>,
) : SemanticsNodeInteractionsProvider by composeTestRule {
    protected fun string(
        @StringRes resId: Int,
    ) = composeTestRule.activity.getString(resId)

    open fun assertIsDisplayed(isDisplayed: Boolean) {
        assert(onRoot().onChildren().fetchSemanticsNodes().isNotEmpty() == isDisplayed)
    }
}
