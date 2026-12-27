package dev.russellcullen.moxcounter.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** A game in progress. Every change returns an updated copy, so the rules can be tested without UI. */
@Immutable
data class Game(
    val startingLife: Int,
    val layout: PlayerLayout,
    val players: List<Player>,
) {
    /** Starts a new game with the same players. */
    fun restart(startingLife: Int): Game =
        copy(
            startingLife = startingLife,
            players = players.map { Player(id = it.id, life = startingLife, color = it.color) },
        )

    /** Changes a player's life. See [Player.changeLife]. */
    fun changeLife(
        playerId: Int,
        delta: Int,
    ): Game = updatePlayer(playerId) { it.changeLife(delta) }

    /** Changes the commander damage a player has taken. See [Player.changeCommanderDamage]. */
    fun changeCommanderDamage(
        playerId: Int,
        fromId: Int,
        delta: Int,
    ): Game = updatePlayer(playerId) { it.changeCommanderDamage(fromId, delta) }

    /** Gives a player [color]. Whoever has it gets the player's old color, so no two players match. */
    fun changeColor(
        playerId: Int,
        color: Color,
    ): Game {
        val oldColor = players.first { it.id == playerId }.color
        return copy(
            players =
                players.map {
                    when {
                        it.id == playerId -> it.copy(color = color)
                        it.color == color -> it.copy(color = oldColor)
                        else -> it
                    }
                },
        )
    }

    private fun updatePlayer(
        playerId: Int,
        update: (Player) -> Player,
    ): Game = copy(players = players.map { if (it.id == playerId) update(it) else it })

    /**
     * Encodes the game into text that [decode] can read: a `starting life,layout` row, then a
     * `id,life,color` row per player, followed by any `player id,damage` pairs of commander damage.
     */
    fun encode(): String {
        val rows = listOf(listOf(startingLife, layout.name)) + players.map { it.toRow() }
        return rows.joinToString(ROW_SEPARATOR) { it.joinToString(VALUE_SEPARATOR) }
    }

    companion object {
        private const val ROW_SEPARATOR = ";"
        private const val VALUE_SEPARATOR = ","

        /** Creates a game for [layout], with randomly assigned player colors. */
        fun new(
            layout: PlayerLayout,
            startingLife: Int,
        ): Game =
            Game(
                startingLife = startingLife,
                layout = layout,
                players =
                    PlayerColors
                        .shuffled()
                        .take(layout.numPlayers)
                        .mapIndexed { idx, color -> Player(id = idx, life = startingLife, color = color) },
            )

        /** Reads a game from [encode], or returns null if [text] isn't a valid game. */
        fun decode(text: String): Game? {
            val rows = text.split(ROW_SEPARATOR).map { it.split(VALUE_SEPARATOR) }
            val header = rows.first()
            if (header.size != 2) return null
            val startingLife = header[0].toIntOrNull() ?: return null
            val layout = PlayerLayout.entries.find { it.name == header[1] } ?: return null
            val players = rows.drop(1).map { it.toPlayer() ?: return null }
            if (players.map { it.id } != List(layout.numPlayers) { it }) return null
            return Game(startingLife, layout, players)
        }
    }
}

private fun Player.toRow(): List<Int> =
    listOf(id, life, color.toArgb()) + commanderDamage.flatMap { (fromId, damage) -> listOf(fromId, damage) }

private fun List<String>.toPlayer(): Player? {
    val values = map { it.toIntOrNull() ?: return null }
    // Three values, then pairs of commander damage.
    if (values.size < 3 || values.size % 2 == 0) return null
    val (id, life, color) = values
    return Player(
        id = id,
        life = life,
        color = Color(color).let { ReplacedColors[it] ?: it },
        commanderDamage = values.drop(3).chunked(2).associate { (fromId, damage) -> fromId to damage },
    )
}
