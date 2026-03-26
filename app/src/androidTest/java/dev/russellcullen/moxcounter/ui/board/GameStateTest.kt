package dev.russellcullen.moxcounter.ui.board

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameStateTest {
    private fun makeState(
        numPlayers: Int = 4,
        life: Int = 40,
        infoRowExpanded: Boolean = true,
    ): GameState =
        GameState(
            defaultPlayers = numPlayers,
            defaultLife = life,
            infoRowExpanded = infoRowExpanded,
        )

    @Test
    fun test_initial_player_count_matches_default() {
        val state = makeState(numPlayers = 4)

        assert(state.players.size == 4) {
            "Expected 4 players, got ${state.players.size}"
        }
    }

    @Test
    fun test_initial_player_life_matches_default() {
        val state = makeState(life = 20)

        state.players.forEach { player ->
            assert(player.life == 20) {
                "Expected life == 20, but player ${player.id} has life ${player.life}"
            }
        }
    }

    @Test
    fun test_initial_infoRowExpanded_matches_default() {
        val state = makeState(infoRowExpanded = false)

        assert(!state.infoRowExpanded) { "Expected infoRowExpanded == false" }
    }

    @Test
    fun test_showInfoRow_sets_infoRowExpanded_true() {
        val state = makeState(infoRowExpanded = false)

        state.showInfoRow()

        assert(state.infoRowExpanded) { "Expected infoRowExpanded to be true after showInfoRow()" }
    }

    @Test
    fun test_hideInfoRow_sets_infoRowExpanded_false() {
        val state = makeState(infoRowExpanded = true)

        state.hideInfoRow()

        assert(!state.infoRowExpanded) { "Expected infoRowExpanded to be false after hideInfoRow()" }
    }

    @Test
    fun test_openDialog_sets_dialog() {
        val state = makeState()

        state.openDialog(GameDialog.ResetGame)

        assert(state.dialog == GameDialog.ResetGame) {
            "Expected dialog to be ResetGame, but was ${state.dialog}"
        }
    }

    @Test
    fun test_closeDialog_clears_dialog() {
        val state = makeState()
        state.openDialog(GameDialog.RollDice)

        state.closeDialog()

        assert(state.dialog == null) { "Expected dialog to be null after closeDialog()" }
    }

    @Test
    fun test_openDialog_heroDamage_stores_playerIdx() {
        val state = makeState(numPlayers = 4)

        state.openDialog(GameDialog.HeroDamage(playerIdx = 2))

        val dialog = state.dialog
        assert(dialog is GameDialog.HeroDamage && dialog.playerIdx == 2) {
            "Expected HeroDamage(2), but was $dialog"
        }
    }

    @Test
    fun test_updatePlayer_replaces_matching_player_by_id() {
        val state = makeState(numPlayers = 4, life = 40)
        val original = state.players.first()
        val updated = original.copy(life = 20)

        state.updatePlayer(updated)

        val found = state.players.find { it.id == original.id }
        assert(found?.life == 20) {
            "Expected life == 20, but was ${found?.life}"
        }
    }

    @Test
    fun test_updatePlayer_does_not_affect_other_players() {
        val state = makeState(numPlayers = 4, life = 40)
        val target = state.players.first()
        val others = state.players.drop(1)

        state.updatePlayer(target.copy(life = 1))

        others.forEach { other ->
            val found = state.players.find { it.id == other.id }
            assert(found?.life == 40) {
                "Expected player ${other.id} life to remain 40, but was ${found?.life}"
            }
        }
    }

    @Test
    fun test_reset_sets_all_player_life_to_new_value() {
        val state = makeState(numPlayers = 4, life = 40)

        state.reset(life = 20)

        state.players.forEach { player ->
            assert(player.life == 20) {
                "Expected player ${player.id} life == 20, but was ${player.life}"
            }
        }
    }

    @Test
    fun test_reset_preserves_player_ids_and_colors() {
        val state = makeState(numPlayers = 4, life = 40)
        val before = state.players.map { it.id to it.color }

        state.reset(life = 20)

        val after = state.players.map { it.id to it.color }
        assert(before == after) {
            "Expected player ids and colors to be preserved after reset"
        }
    }

    @Test
    fun test_changeLayout_updates_tileLayout() {
        val state = makeState(numPlayers = 4)
        val newLayout = PlayerLayout(numPlayers = 2, endcapLayout = false)

        state.changeLayout(newLayout)

        assert(state.tileLayout == newLayout) {
            "Expected tileLayout == $newLayout, but was ${state.tileLayout}"
        }
    }

    @Test
    fun test_changeLayout_generates_new_player_list_with_correct_count() {
        val state = makeState(numPlayers = 4)

        state.changeLayout(PlayerLayout(numPlayers = 3))

        assert(state.players.size == 3) {
            "Expected 3 players after layout change, got ${state.players.size}"
        }
    }

    @Test
    fun test_all_players_have_unique_ids_on_creation() {
        val state = makeState(numPlayers = 6)

        val ids = state.players.map { it.id }
        assert(ids.toSet().size == ids.size) {
            "Expected all player IDs to be unique, but got $ids"
        }
    }

    @Test
    fun test_initial_dialog_is_null() {
        val state = makeState()

        assert(state.dialog == null) { "Expected initial dialog to be null" }
    }
}
