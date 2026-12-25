package dev.russellcullen.moxcounter.ui.board

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class InfoRowTest {
    @Test
    fun `each button calls its own action`() =
        runComposeUiTest {
            val actions = mutableListOf<String>()
            setContent {
                InfoRow(
                    onRowClose = { actions += "close" },
                    onGameReset = { actions += "reset" },
                    onLayoutChange = { actions += "layout" },
                    onDiceClick = { actions += "dice" },
                )
            }

            listOf("hide settings", "reset game", "change players", "roll dice").forEach {
                onNodeWithContentDescription(it).performClick()
            }

            runOnIdle { assertEquals(listOf("close", "reset", "layout", "dice"), actions) }
        }
}
