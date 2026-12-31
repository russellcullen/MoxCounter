package dev.russellcullen.moxcounter.ui.board.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class NewGameSheetTest {
    private val started = mutableListOf<Pair<PlayerLayout, Int>>()
    private var dismissCount = 0
    private val openedLinks = mutableListOf<String>()
    private val uriHandler =
        object : UriHandler {
            override fun openUri(uri: String) {
                openedLinks += uri
            }
        }

    @Test
    fun `current settings are selected and can be started right away`() =
        runSheetTest(PlayerLayout.FOUR_SIDES, startingLife = 30) {
            listOf("4", "Everyone on the sides", "30").forEach { onNodeWithText(it).assertIsSelected() }

            start()

            assertEquals(listOf(PlayerLayout.FOUR_SIDES to 30), started)
            assertEquals(1, dismissCount)
        }

    @Test
    fun `nothing starts until the button is tapped`() =
        runSheetTest {
            onNodeWithText("6").performClick()
            onNodeWithText("20").performClick()
            waitForIdle()
            assertEquals(emptyList(), started)

            start()

            assertEquals(listOf(PlayerLayout.SIX_ENDS to 20), started)
        }

    @Test
    fun `every layout can be chosen`() {
        val each = "One player at each end"
        val sides = "Everyone on the sides"
        val one = "One player at the end"
        val choices =
            mapOf(
                PlayerLayout.TWO to each,
                PlayerLayout.THREE to one,
                PlayerLayout.FOUR_SIDES to sides,
                PlayerLayout.FOUR_ENDS to each,
                PlayerLayout.FIVE to one,
                PlayerLayout.SIX_SIDES to sides,
                PlayerLayout.SIX_ENDS to each,
            )
        assertEquals(PlayerLayout.entries.toSet(), choices.keys)
        choices.forEach { (layout, seats) ->
            started.clear()
            runSheetTest {
                onNodeWithText("${layout.numPlayers}").performClick()
                onNodeWithText(seats).performClick()

                start()

                assertEquals(listOf(layout to 40), started)
            }
        }
    }

    @Test
    fun `choosing the current player count keeps the seats`() =
        runSheetTest(PlayerLayout.SIX_SIDES) {
            onNodeWithText("6").performClick()

            onNodeWithText("Everyone on the sides").assertIsSelected()
        }

    @Test
    fun `game can be started in a short window`() =
        // Doubling the density halves the space available, to 384 dp high.
        runSheetTest(density = 2f) {
            start()

            assertEquals(1, started.size)
        }

    @Test
    fun `privacy policy opens without starting a game`() =
        runSheetTest {
            onNodeWithText("Privacy policy").performScrollTo().performClick()
            waitForIdle()

            assertEquals(listOf("https://github.com/russellcullen/MoxCounter/blob/main/PRIVACY.md"), openedLinks)
            assertEquals(emptyList(), started)
        }

    private suspend fun ComposeUiTest.start() {
        onNodeWithText("Start new game").performScrollTo().performClick()
        waitForIdle()
    }

    private fun runSheetTest(
        layout: PlayerLayout = PlayerLayout.FOUR_ENDS,
        startingLife: Int = 40,
        density: Float = 1f,
        test: suspend ComposeUiTest.() -> Unit,
    ) = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density), LocalUriHandler provides uriHandler) {
                NewGameSheet(
                    layout = layout,
                    startingLife = startingLife,
                    onDismissRequest = { dismissCount++ },
                    onGameStart = { newLayout, life -> started += newLayout to life },
                )
            }
        }
        test()
    }
}
