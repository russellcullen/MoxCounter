package dev.russellcullen.moxcounter.ui.board

/** Keeps the current game between launches, on platforms that don't restore it themselves. */
interface GameStore {
    /** Returns the last saved game, or null if there is none. */
    fun load(): String?

    fun save(game: String)
}
