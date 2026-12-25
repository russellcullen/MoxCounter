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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.theme.PlayerColors
import kotlinx.coroutines.delay
import kotlin.random.Random

@Stable
class GameState(
    defaultLayout: PlayerLayout,
    defaultLife: Int,
    infoRowExpanded: Boolean,
) {
    // Snapshot state so that observers of encode() see every change.
    private var life by mutableIntStateOf(defaultLife)

    /** Identifies the current game. Changes whenever a new game starts. */
    var gameId: Int by mutableIntStateOf(0)
        private set

    var tileLayout: PlayerLayout by mutableStateOf(defaultLayout)
        private set

    var players: List<PlayerTile> by mutableStateOf(generatePlayers(tileLayout.numPlayers))
        private set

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
    ) = animationMutex.mutateWith(highlightAnimation) {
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

    /** Encodes the same parts of the game as [Saver] into text for a [GameStore]. */
    fun encode(): String = toRows().joinToString(ROW_SEPARATOR) { it.joinToString(VALUE_SEPARATOR) }

    /** Flattens the game to a `[starting life, player count, endcap]` row, then one row per player. */
    private fun toRows(): List<List<Int>> =
        listOf(
            listOf(life, tileLayout.numPlayers, if (SeatRow.TOP_END in tileLayout.rows) 1 else 0),
        ) + players.map { it.toRow() }

    companion object {
        private const val ROW_SEPARATOR = ";"
        private const val VALUE_SEPARATOR = ","

        /**
         * Saves the game itself: starting life, layout and players. An open dialog, the info row
         * and a running highlight are not saved, so a restored game shows just the board.
         */
        val Saver: Saver<GameState, Any> =
            listSaver(
                save = { it.toRows() },
                restore = { fromRows(it, infoRowExpanded = false) },
            )

        /** Restores a game from [encode], or returns null if [text] isn't a valid game. */
        fun decode(
            text: String,
            infoRowExpanded: Boolean = false,
        ): GameState? {
            val rows =
                text.split(ROW_SEPARATOR).map { row ->
                    row.split(VALUE_SEPARATOR).map { it.toIntOrNull() ?: return null }
                }
            return if (rows.isValidGame()) fromRows(rows, infoRowExpanded) else null
        }

        private fun fromRows(
            rows: List<List<Int>>,
            infoRowExpanded: Boolean,
        ): GameState {
            val (life, numPlayers, endcap) = rows.first()
            val layouts = PlayerLayout.forPlayerCount(numPlayers)
            return GameState(
                defaultLayout =
                    layouts.singleOrNull()
                        ?: layouts.first { (SeatRow.TOP_END in it.rows) == (endcap == 1) },
                defaultLife = life,
                infoRowExpanded = infoRowExpanded,
            ).apply {
                players = rows.drop(1).map { it.toPlayerTile() }
            }
        }

        private fun List<List<Int>>.isValidGame(): Boolean {
            val game = first()
            val playerRows = drop(1)
            return game.size == 3 &&
                game[1] in PlayerLayout.playerCounts &&
                playerRows.size == game[1] &&
                // Three values, then pairs of commander damage.
                playerRows.all { it.size >= 3 && it.size % 2 == 1 } &&
                playerRows.map { it.first() } == playerRows.indices.toList()
        }
    }
}

/** Flattens a tile to `[id, life, color, (other player id, damage)...]`. */
private fun PlayerTile.toRow(): List<Int> =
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
            gameStore?.load()?.let { GameState.decode(it, infoRowExpanded) }
                ?: GameState(
                    defaultLife = initLife,
                    defaultLayout = initLayout,
                    infoRowExpanded = infoRowExpanded,
                )
        }
    if (gameStore != null) {
        LaunchedEffect(state, gameStore) {
            snapshotFlow { state.encode() }.collect { gameStore.save(it) }
        }
    }
    return state
}
