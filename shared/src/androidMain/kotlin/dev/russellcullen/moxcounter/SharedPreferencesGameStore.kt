package dev.russellcullen.moxcounter

import android.content.Context
import dev.russellcullen.moxcounter.ui.board.GameStore

/** Android discards saved state when the app is swiped away, so the game is stored in shared preferences. */
class SharedPreferencesGameStore(
    context: Context,
) : GameStore {
    private val preferences = context.applicationContext.getSharedPreferences("game", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY, null)

    override fun save(game: String) = preferences.edit().putString(KEY, game).apply()

    private companion object {
        const val KEY = "current_game"
    }
}
