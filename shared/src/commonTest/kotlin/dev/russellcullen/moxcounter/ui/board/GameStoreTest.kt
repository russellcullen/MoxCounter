package dev.russellcullen.moxcounter.ui.board

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.game.GameStore
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GameStoreTest {
    private class FakeGameStore(
        var game: String? = null,
    ) : GameStore {
        override fun load(): String? = game

        override fun save(game: String) {
            this.game = game
        }
    }

    @Test
    fun `game continues after relaunch`() {
        val store = FakeGameStore()
        val before =
            launch(store) {
                startNewGame(layout = PlayerLayout.SIX_SIDES)
                startNewGame(startingLife = 30)
                changeLife(playerId = 0, delta = -18)
                changeCommanderDamage(playerId = 1, fromId = 0, delta = 7)
                changeCommanderDamage(playerId = 1, fromId = 4, delta = 2)
            }

        val after = launch(store)

        assertEquals(before.tileLayout, after.tileLayout)
        assertEquals(before.players, after.players)
    }

    @Test
    fun `starting life is stored even when no player changes`() {
        val store = FakeGameStore()
        launch(store) {
            players.forEach { changeLife(it.id, delta = -20) }
        }
        launch(store) { startNewGame(startingLife = 20) }

        val after = launch(store) { startNewGame(layout = PlayerLayout.THREE) }

        assertEquals(listOf(20, 20, 20), after.players.map { it.life })
    }

    @Test
    fun `unreadable game starts a new one`() {
        val state = launch(FakeGameStore("not a game"))

        assertEquals(listOf(40, 40, 40, 40), state.players.map { it.life })
    }

    @Test
    fun `every layout is stored`() {
        PlayerLayout.entries.forEach { layout ->
            val store = FakeGameStore()
            launch(store) { startNewGame(layout = layout) }

            assertEquals(layout, launch(store).tileLayout)
        }
    }

    /** Runs the app's game state against [store], as one launch of the app. */
    private fun launch(
        store: GameStore,
        play: GameState.() -> Unit = {},
    ): GameState {
        lateinit var state: GameState
        runComposeUiTest {
            setContent { state = rememberGameState(gameStore = store) }
            runOnIdle { state.play() }
            waitForIdle()
        }
        return state
    }
}
