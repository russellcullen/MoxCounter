package dev.russellcullen.moxcounter.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import dev.russellcullen.moxcounter.game.Game
import dev.russellcullen.moxcounter.game.GameStore
import dev.russellcullen.moxcounter.game.Player
import dev.russellcullen.moxcounter.game.PlayerLayout
import kotlinx.coroutines.delay
import kotlin.random.Random

@Stable
class GameState(
    game: Game,
    infoRowExpanded: Boolean,
) {
    var game: Game by mutableStateOf(game)
        private set

    /** Identifies the current game. Changes whenever a new game starts. */
    var gameId: Int by mutableIntStateOf(0)
        private set

    val tileLayout: PlayerLayout
        get() = game.layout

    val players: List<Player>
        get() = game.players

    var dialog: GameDialog? by mutableStateOf(null)
        private set

    var infoRowExpanded: Boolean by mutableStateOf(infoRowExpanded)
        private set

    private val animationMutex = MutatorMutex()

    // Counts up while the highlight moves from player to player. Negative when nothing is highlighted.
    private val highlightAnimation = Animatable(-1, Int.VectorConverter)
    private val highlightStep by highlightAnimation.asState()

    /** The player currently highlighted by [animatePlayerHighlight], if any. */
    val highlightedPlayerId: Int?
        get() = if (highlightStep < 0) null else players[highlightStep % players.size].id

    fun changeColor(
        playerId: Int,
        color: Color,
    ) {
        game = game.changeColor(playerId, color)
    }

    fun changeLife(
        playerId: Int,
        delta: Int,
    ) {
        game = game.changeLife(playerId, delta)
    }

    fun changeCommanderDamage(
        playerId: Int,
        fromId: Int,
        delta: Int,
    ) {
        game = game.changeCommanderDamage(playerId, fromId, delta)
    }

    /** Starts a new game. Players keep their colors unless the [layout] changes. */
    fun startNewGame(
        layout: PlayerLayout = game.layout,
        startingLife: Int = game.startingLife,
    ) {
        game = if (layout == game.layout) game.restart(startingLife) else Game.new(layout, startingLife)
        gameId++
    }

    fun showInfoRow() {
        infoRowExpanded = true
    }

    fun hideInfoRow() {
        infoRowExpanded = false
    }

    fun openDialog(dialog: GameDialog) {
        this.dialog = dialog
    }

    fun closeDialog() {
        dialog = null
    }

    suspend fun animatePlayerHighlight(
        animationSpec: AnimationSpec<Int> =
            tween(
                durationMillis = 5000,
                easing = LinearOutSlowInEasing,
            ),
        numCycles: Int = 6,
        endDelay: Long = 4000,
    ) = animationMutex.mutateWith(highlightAnimation) {
        val target = (players.size * numCycles) + Random.nextInt(players.size)
        snapTo(Random.nextInt(players.size))
        animateTo(target, animationSpec)
        delay(endDelay)
        snapTo(-1)
    }

    companion object {
        /**
         * Saves only the [Game]. An open dialog, the info row and a running highlight are not saved,
         * so a restored game shows just the board.
         */
        val Saver: Saver<GameState, String> =
            Saver(
                save = { it.game.encode() },
                restore = { text -> Game.decode(text)?.let { GameState(it, infoRowExpanded = false) } },
            )
    }
}

/**
 * Remembers a [GameState] that survives Android recreating the activity. With a [gameStore], the
 * game also continues from the stored one on launch, and every change is written back.
 */
@Composable
fun rememberGameState(
    initLayout: PlayerLayout = PlayerLayout.FOUR_ENDS,
    initLife: Int = 40,
    infoRowExpanded: Boolean = true,
    gameStore: GameStore? = null,
): GameState {
    val state =
        rememberSaveable(initLayout, initLife, infoRowExpanded, saver = GameState.Saver) {
            GameState(
                game = gameStore?.load()?.let { Game.decode(it) } ?: Game.new(initLayout, initLife),
                infoRowExpanded = infoRowExpanded,
            )
        }
    if (gameStore != null) {
        LaunchedEffect(state, gameStore) {
            snapshotFlow { state.game }.collect { gameStore.save(it.encode()) }
        }
    }
    return state
}
