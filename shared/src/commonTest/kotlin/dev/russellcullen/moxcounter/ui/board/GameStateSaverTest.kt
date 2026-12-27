package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class GameStateSaverTest {
    @Test
    fun `game in progress is restored`() {
        val (original, restored) =
            saveAndRestore {
                startNewGame(layout = PlayerLayout.SIX_SIDES)
                startNewGame(startingLife = 30)
                changeLife(playerId = 0, delta = -18)
                changeCommanderDamage(playerId = 1, fromId = 0, delta = 7)
                changeCommanderDamage(playerId = 1, fromId = 4, delta = 2)
            }

        assertNotSame(original, restored)
        assertEquals(original.tileLayout, restored.tileLayout)
        assertEquals(original.players, restored.players)
    }

    @Test
    fun `starting life is restored`() {
        val (_, restored) = saveAndRestore { startNewGame(startingLife = 20) }

        restored.startNewGame(layout = PlayerLayout.THREE)

        assertEquals(listOf(20, 20, 20), restored.players.map { it.life })
    }

    @Test
    fun `restored game shows just the board`() {
        val (_, restored) =
            saveAndRestore {
                showInfoRow()
                openDialog(GameDialog.RollDice)
            }

        assertNull(restored.dialog)
        assertFalse(restored.infoRowExpanded)
    }

    /** Recreates [rememberGameState] from saved state, the way Android recreates an activity. */
    private fun saveAndRestore(play: GameState.() -> Unit): Pair<GameState, GameState> {
        lateinit var original: GameState
        lateinit var restored: GameState
        runComposeUiTest {
            var registry by mutableStateOf(SaveableStateRegistry(null, ::canBeSaved))
            var visible by mutableStateOf(true)
            var current: GameState? = null
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    if (visible) current = rememberGameState()
                }
            }

            runOnIdle {
                original = checkNotNull(current)
                original.play()
            }
            runOnIdle {
                registry = SaveableStateRegistry(registry.performSave(), ::canBeSaved)
                visible = false
            }
            runOnIdle { visible = true }
            runOnIdle { restored = checkNotNull(current) }
        }
        return original to restored
    }

    /** Only accepts text, which also fits in an Android `Bundle`. */
    private fun canBeSaved(value: Any): Boolean = value is String
}
