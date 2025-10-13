package dev.russellcullen.moxcounter.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.russellcullen.moxcounter.ui.player.PlayerTile
import dev.russellcullen.moxcounter.ui.theme.PlayerColors
import kotlinx.coroutines.delay
import kotlin.random.Random

@Stable
internal class GameState(
    defaultPlayers: Int,
    defaultLife: Int,
    infoRowExpanded: Boolean,
) {
    private var life = defaultLife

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
        numCycles: Int = 5,
        endDelay: Long = 3000,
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
}

@Immutable
internal sealed class GameDialog {
    data object ChangeLayout : GameDialog()

    data object ResetGame : GameDialog()

    data object RollDice : GameDialog()

    data class HeroDamage(
        val playerIdx: Int,
    ) : GameDialog()
}

internal sealed class LayoutItem {
    data object Info : LayoutItem()

    data class SinglePlayer(
        val flipped: Boolean,
    ) : LayoutItem()

    data object DoublePlayer : LayoutItem()
}

@Composable
internal fun rememberGameState(
    initNum: Int = 4,
    initLife: Int = 40,
    infoRowExpanded: Boolean = true,
): GameState =
    remember(initNum, initLife, infoRowExpanded) {
        GameState(
            defaultLife = initLife,
            defaultPlayers = initNum,
            infoRowExpanded = infoRowExpanded,
        )
    }
