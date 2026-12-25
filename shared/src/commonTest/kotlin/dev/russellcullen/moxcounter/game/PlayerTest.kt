package dev.russellcullen.moxcounter.game

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayerTest {
    private fun tile(
        life: Int = 40,
        commanderDamage: Map<Int, Int> = emptyMap(),
    ) = Player(id = 0, life = life, color = Color.Red, commanderDamage = commanderDamage)

    @Test
    fun `totalLife equals life when no commander damage has been assigned`() {
        val tile = tile(life = 40)

        assertEquals(40, tile.totalLife)
    }

    @Test
    fun `totalLife subtracts sum of all commander damage entries`() {
        val tile = tile(life = 40, commanderDamage = mapOf(1 to 10, 2 to 5))

        assertEquals(25, tile.totalLife)
    }

    @Test
    fun `totalLife can go negative when commander damage exceeds life total`() {
        val tile = tile(life = 20, commanderDamage = mapOf(1 to 21))

        assertEquals(-1, tile.totalLife)
    }

    @Test
    fun `totalLife is zero when commander damage exactly equals life`() {
        val tile = tile(life = 21, commanderDamage = mapOf(1 to 21))

        assertEquals(0, tile.totalLife)
    }

    @Test
    fun `losing life stops at zero`() {
        assertEquals(0, tile(life = 3).changeLife(-5).totalLife)
    }

    @Test
    fun `losing life stops at zero with commander damage`() {
        val tile = tile(life = 40, commanderDamage = mapOf(1 to 37))

        assertEquals(0, tile.changeLife(-5).totalLife)
    }

    @Test
    fun `losing life below zero changes nothing`() {
        val tile = tile(life = 20, commanderDamage = mapOf(1 to 23))

        assertEquals(-3, tile.changeLife(-1).totalLife)
    }

    @Test
    fun `gaining life counts up from below zero`() {
        val tile = tile(life = 20, commanderDamage = mapOf(1 to 23))

        assertEquals(-2, tile.changeLife(1).totalLife)
    }

    @Test
    fun `commander damage adds up per player`() {
        val tile =
            tile(commanderDamage = mapOf(2 to 5)).changeCommanderDamage(fromId = 1, delta = 7).changeCommanderDamage(fromId = 1, delta = -1)

        assertEquals(mapOf(2 to 5, 1 to 6), tile.commanderDamage)
        assertEquals(29, tile.totalLife)
    }

    @Test
    fun `commander damage stops at zero`() {
        assertEquals(0, tile().changeCommanderDamage(fromId = 1, delta = -1).commanderDamage[1])
    }
}
