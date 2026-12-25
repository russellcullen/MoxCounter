package dev.russellcullen.moxcounter.ui.board

/**
 * The ways players can be seated around the board.
 *
 * @property rows Rows of seats, from the top of the board to the bottom.
 */
enum class PlayerLayout(
    vararg rows: SeatRow,
) {
    TWO(SeatRow.TOP_END, SeatRow.BOTTOM_END),
    THREE(SeatRow.SIDES, SeatRow.BOTTOM_END),
    FOUR_SIDES(SeatRow.SIDES, SeatRow.SIDES),
    FOUR_ENDS(SeatRow.TOP_END, SeatRow.SIDES, SeatRow.BOTTOM_END),
    FIVE(SeatRow.SIDES, SeatRow.SIDES, SeatRow.BOTTOM_END),
    SIX_SIDES(SeatRow.SIDES, SeatRow.SIDES, SeatRow.SIDES),
    SIX_ENDS(SeatRow.TOP_END, SeatRow.SIDES, SeatRow.SIDES, SeatRow.BOTTOM_END),
    ;

    val rows: List<SeatRow> = rows.toList()

    val numPlayers: Int = rows.sumOf { it.seats }

    companion object {
        /** Every supported number of players, in ascending order. */
        val playerCounts: List<Int> = entries.map { it.numPlayers }.distinct().sorted()

        /** Returns the layouts to choose from for [numPlayers], or an empty list if unsupported. */
        fun forPlayerCount(numPlayers: Int): List<PlayerLayout> = entries.filter { it.numPlayers == numPlayers }
    }
}

/** A row of seats on the board. */
enum class SeatRow(
    val seats: Int,
) {
    /** One player at the top end of the board, facing down. */
    TOP_END(1),

    /** Two players facing each other from the left and right sides. */
    SIDES(2),

    /** One player at the bottom end of the board, facing up. */
    BOTTOM_END(1),
}
