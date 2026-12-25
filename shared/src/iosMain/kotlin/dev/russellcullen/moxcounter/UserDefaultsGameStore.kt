package dev.russellcullen.moxcounter

import dev.russellcullen.moxcounter.ui.board.GameStore
import platform.Foundation.NSUserDefaults

/** Compose only keeps saved state in memory on iOS, so the game is stored in the user defaults. */
internal object UserDefaultsGameStore : GameStore {
    private const val KEY = "current_game"

    override fun load(): String? = NSUserDefaults.standardUserDefaults.stringForKey(KEY)

    override fun save(game: String) = NSUserDefaults.standardUserDefaults.setObject(game, forKey = KEY)
}
