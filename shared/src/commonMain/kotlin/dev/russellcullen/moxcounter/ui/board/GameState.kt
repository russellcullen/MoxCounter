package dev.russellcullen.moxcounter.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.theme.PlayerColors
import kotlinx.coroutines.delay
import kotlin.random.Random

@Stable
class GameState(
    defaultPlayers: Int,
    defaultLife: Int,
    infoRowExpanded: Boolean,
) {
    private var life = defaultLife

    /** Identifies the current game. Changes whenever a new game starts. */
    var gameId: Int by mutableIntStateOf(0)
        private set

    var tileLayout: PlayerLayout by mutableStateOf(PlayerLayout(defaultPlayers, true))
        private set

    var players: List<PlayerTile> by mutableStateOf(generatePlayers(tileLayout.numPlayers))
        private set

    var dialog: GameDialog? by mutableStateOf(null)
        private set

    var infoRowExpanded: Boolean by mutableStateOf(infoRowExpanded)
        private set

    private val animationMutex = MutatorMutex()
    private val animatedIndex = Animatable(-1, Int.VectorConverter)
    private val _highlightedIdx by animatedIndex.asState()
    val highlightedIdx
        get() = _highlightedIdx % players.size

    fun updatePlayer(playerTile: PlayerTile) {
        players = players.update(playerTile)
    }

    fun reset(life: Int) {
        this.life = life
        gameId++
        players =
            players.map {
                PlayerTile(
                    id = it.id,
                    life = life,
                    color = it.color,
                )
            }
    }

    fun changeLayout(layout: PlayerLayout) {
        tileLayout = layout
        gameId++
        players = generatePlayers(layout.numPlayers)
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
    ) = animationMutex.mutateWith(animatedIndex) {
        val target = (players.size * numCycles) + Random.nextInt(players.size)
        snapTo(Random.nextInt(players.size))
        animateTo(target, animationSpec)
        delay(endDelay)
        snapTo(-1)
    }

    private fun generatePlayers(numPlayers: Int): List<PlayerTile> =
        PlayerColors
            .shuffled()
            .take(numPlayers)
            .mapIndexed { idx, color ->
                PlayerTile(idx, life, color)
            }

    private fun List<PlayerTile>.update(item: PlayerTile) = map { if (item.id == it.id) item else it }

    companion object {
        /**
         * Saves the game itself: starting life, layout and players. An open dialog, the info row
         * and a running highlight are not saved, so a restored game shows just the board.
         */
        val Saver: Saver<GameState, Any> =
            listSaver(
                save = { state ->
                    listOf(
                        listOf(state.life, state.tileLayout.numPlayers, if (state.tileLayout.endcapLayout) 1 else 0),
                    ) + state.players.map { it.toSaveable() }
                },
                restore = { saved ->
                    val (life, numPlayers, endcap) = saved.first()
                    GameState(
                        defaultPlayers = numPlayers,
                        defaultLife = life,
                        infoRowExpanded = false,
                    ).apply {
                        tileLayout = PlayerLayout(numPlayers, endcapLayout = endcap == 1)
                        players = saved.drop(1).map { it.toPlayerTile() }
                    }
                },
            )
    }
}

/** Flattens a tile to `[id, life, color, (other player id, damage)...]`. */
private fun PlayerTile.toSaveable(): List<Int> =
    listOf(id, life, color.toArgb()) + heroDamageMap.flatMap { (otherId, damage) -> listOf(otherId, damage) }

private fun List<Int>.toPlayerTile(): PlayerTile {
    val (id, life, color) = this
    return PlayerTile(
        id = id,
        life = life,
        color = Color(color),
        heroDamageMap = drop(3).chunked(2).associate { (otherId, damage) -> otherId to damage },
    )
}

@Composable
fun rememberGameState(
    initNum: Int = 4,
    initLife: Int = 40,
    infoRowExpanded: Boolean = true,
): GameState =
    rememberSaveable(initNum, initLife, infoRowExpanded, saver = GameState.Saver) {
        GameState(
            defaultLife = initLife,
            defaultPlayers = initNum,
            infoRowExpanded = infoRowExpanded,
        )
    }
