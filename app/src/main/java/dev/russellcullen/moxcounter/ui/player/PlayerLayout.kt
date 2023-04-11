package dev.russellcullen.moxcounter.ui.player

/**
 * Represents a board layout of players.
 *
 * @property numPlayers Number of players on the board. Must be 2 or greater.
 * @property endcapLayout Whether to use an 'endcap' layout. Has no effect if numPlayers is 2 or odd.
 */
data class PlayerLayout(
    val numPlayers: Int,
    val endcapLayout: Boolean = false,
)
