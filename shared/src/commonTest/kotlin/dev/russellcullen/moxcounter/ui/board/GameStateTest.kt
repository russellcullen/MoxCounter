package dev.russellcullen.moxcounter.ui.board

import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameStateTest {
    private fun makeState(infoRowExpanded: Boolean = true) =
        GameState(
            game = Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40),
            infoRowExpanded = infoRowExpanded,
        )

    @Test
    fun `info row can be shown and hidden`() {
        val state = makeState(infoRowExpanded = false)
        assertFalse(state.infoRowExpanded)

        state.showInfoRow()
        assertTrue(state.infoRowExpanded)

        state.hideInfoRow()
        assertFalse(state.infoRowExpanded)
    }

    @Test
    fun `dialog can be opened and closed`() {
        val state = makeState()
        assertNull(state.dialog)

        state.openDialog(GameDialog.CommanderDamage(playerId = 2))
        assertEquals(GameDialog.CommanderDamage(playerId = 2), state.dialog)

        state.closeDialog()
        assertNull(state.dialog)
    }

    @Test
    fun `quick changes to one player add up`() {
        val state = makeState()

        state.changeLife(playerId = 0, delta = -1)
        state.changeLife(playerId = 0, delta = -1)
        state.changeCommanderDamage(playerId = 0, fromId = 1, delta = 3)

        assertEquals(listOf(35, 40, 40, 40), state.players.map { it.totalLife })
    }

    @Test
    fun `restarting keeps the players`() {
        val state = makeState()
        val (gameId, players) = state.gameId to state.players

        state.startNewGame(startingLife = 20)

        assertNotEquals(gameId, state.gameId)
        assertEquals(players.map { it.copy(life = 20) }, state.players)
    }

    @Test
    fun `changing the layout starts a new game with the same starting life`() {
        val state = makeState()
        state.startNewGame(startingLife = 20)
        val gameId = state.gameId

        state.startNewGame(layout = PlayerLayout.THREE)

        assertNotEquals(gameId, state.gameId)
        assertEquals(PlayerLayout.THREE, state.tileLayout)
        assertEquals(listOf(20, 20, 20), state.players.map { it.totalLife })
    }

    @Test
    fun `no player is highlighted at first`() {
        assertNull(makeState().highlightedPlayerId)
    }
}
