package dev.russellcullen.moxcounter.game

/** Keeps the current game between launches. */
interface GameStore {
    /** Returns the last saved game, or null if there is none. */
    fun load(): String?

    fun save(game: String)
}
