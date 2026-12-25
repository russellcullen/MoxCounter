package dev.russellcullen.moxcounter.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class Player(
    val id: Int,
    val life: Int,
    val color: Color,
    val commanderDamage: Map<Int, Int> = emptyMap(),
) {
    val totalLife = life - commanderDamage.values.sum()

    /**
     * Adds [delta] to the player's life. Losing life stops at a total of zero. Commander damage can
     * still take the total below zero, and gaining life then counts up from there.
     */
    fun changeLife(delta: Int): Player = copy(life = life + delta.coerceAtLeast(-totalLife.coerceAtLeast(0)))

    /** Adds [delta] to the commander damage dealt by player [fromId], which can't go below zero. */
    fun changeCommanderDamage(
        fromId: Int,
        delta: Int,
    ): Player {
        val damage = (commanderDamage[fromId] ?: 0) + delta
        return copy(commanderDamage = commanderDamage + (fromId to damage.coerceAtLeast(0)))
    }
}
