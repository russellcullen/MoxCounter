package dev.russellcullen.moxcounter.ui.board

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.ui.board.dialog.assignDamageFrom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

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
                changeLayout(PlayerLayout.SIX_SIDES)
                reset(life = 30)
                updatePlayer(players[0].copy(life = 12))
                updatePlayer(players[1].assignDamageFrom(otherId = 0, damage = 7).assignDamageFrom(otherId = 4, damage = 2))
            }

        val after = launch(store)

        assertEquals(before.tileLayout, after.tileLayout)
        assertEquals(before.players, after.players)
    }

    @Test
    fun `starting life is stored even when no player changes`() {
        val store = FakeGameStore()
        launch(store) {
            players.forEach { updatePlayer(it.copy(life = 20)) }
        }
        launch(store) { reset(life = 20) }

        val after = launch(store) { changeLayout(PlayerLayout.THREE) }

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
            launch(store) { changeLayout(layout) }

            assertEquals(layout, launch(store).tileLayout)
        }
    }

    @Test
    fun `decode rejects invalid games`() {
        val player = "40,-1"
        val valid = "40,2,0;0,$player;1,$player,0,5"

        assertNotNull(GameState.decode(valid))
        listOf(
            "",
            "40,2",
            "40,1,0;0,$player",
            "40,3,0;0,$player;1,$player",
            "40,2,0;0,$player;0,$player",
            "40,2,0;0,$player;1,$player,0",
            "40,2,0;0,$player;1,40,red",
        ).forEach { assertNull(GameState.decode(it), "Expected \"$it\" to be rejected") }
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
