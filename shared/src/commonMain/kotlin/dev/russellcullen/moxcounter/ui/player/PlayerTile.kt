package dev.russellcullen.moxcounter.ui.player

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PlayerTile(
    val id: Int,
    val life: Int,
    val color: Color,
    val heroDamageMap: Map<Int, Int> = emptyMap(),
) {
    val totalLife = life - heroDamageMap.values.sum()

    /**
     * Adds [delta] to the player's life. Losing life stops at a total of zero. Commander damage can
     * still take the total below zero, and gaining life then counts up from there.
     */
    fun changeLife(delta: Int): PlayerTile = copy(life = life + delta.coerceAtLeast(-totalLife.coerceAtLeast(0)))

    /** Adds [delta] to the commander damage dealt by player [fromId], which can't go below zero. */
    fun changeHeroDamage(
        fromId: Int,
        delta: Int,
    ): PlayerTile {
        val damage = (heroDamageMap[fromId] ?: 0) + delta
        return copy(heroDamageMap = heroDamageMap + (fromId to damage.coerceAtLeast(0)))
    }
}
