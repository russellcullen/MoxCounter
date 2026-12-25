package dev.russellcullen.moxcounter.ui.board

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.russellcullen.moxcounter.ui.board.dialog.assignDamageFrom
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
                changeLayout(PlayerLayout(numPlayers = 6, endcapLayout = false))
                reset(life = 30)
                updatePlayer(players[0].copy(life = 12))
                updatePlayer(players[1].assignDamageFrom(otherId = 0, damage = 7).assignDamageFrom(otherId = 4, damage = 2))
            }

        assertNotSame(original, restored)
        assertEquals(original.tileLayout, restored.tileLayout)
        assertEquals(original.players, restored.players)
    }

    @Test
    fun `starting life is restored`() {
        val (_, restored) = saveAndRestore { reset(life = 20) }

        restored.changeLayout(PlayerLayout(numPlayers = 3))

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

    /** Only accepts simple values that also fit in an Android `Bundle`. */
    private fun canBeSaved(value: Any): Boolean = value is Int || (value is List<*> && value.all { it != null && canBeSaved(it) })
}
