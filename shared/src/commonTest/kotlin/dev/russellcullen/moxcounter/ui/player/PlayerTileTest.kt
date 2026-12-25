package dev.russellcullen.moxcounter.ui.player

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayerTileTest {
    private fun tile(
        life: Int = 40,
        heroDamageMap: Map<Int, Int> = emptyMap(),
    ) = PlayerTile(id = 0, life = life, color = Color.Red, heroDamageMap = heroDamageMap)

    @Test
    fun `totalLife equals life when no hero damage has been assigned`() {
        val tile = tile(life = 40)

        assertEquals(40, tile.totalLife)
    }

    @Test
    fun `totalLife subtracts sum of all hero damage entries`() {
        val tile = tile(life = 40, heroDamageMap = mapOf(1 to 10, 2 to 5))

        assertEquals(25, tile.totalLife)
    }

    @Test
    fun `totalLife can go negative when hero damage exceeds life total`() {
        val tile = tile(life = 20, heroDamageMap = mapOf(1 to 21))

        assertEquals(-1, tile.totalLife)
    }

    @Test
    fun `totalLife is zero when hero damage exactly equals life`() {
        val tile = tile(life = 21, heroDamageMap = mapOf(1 to 21))

        assertEquals(0, tile.totalLife)
    }

    @Test
    fun `losing life stops at zero`() {
        assertEquals(0, tile(life = 3).changeLife(-5).totalLife)
    }

    @Test
    fun `losing life stops at zero with commander damage`() {
        val tile = tile(life = 40, heroDamageMap = mapOf(1 to 37))

        assertEquals(0, tile.changeLife(-5).totalLife)
    }

    @Test
    fun `losing life below zero changes nothing`() {
        val tile = tile(life = 20, heroDamageMap = mapOf(1 to 23))

        assertEquals(-3, tile.changeLife(-1).totalLife)
    }

    @Test
    fun `gaining life counts up from below zero`() {
        val tile = tile(life = 20, heroDamageMap = mapOf(1 to 23))

        assertEquals(-2, tile.changeLife(1).totalLife)
    }

    @Test
    fun `commander damage adds up per player`() {
        val tile = tile(heroDamageMap = mapOf(2 to 5)).changeHeroDamage(fromId = 1, delta = 7).changeHeroDamage(fromId = 1, delta = -1)

        assertEquals(mapOf(2 to 5, 1 to 6), tile.heroDamageMap)
        assertEquals(29, tile.totalLife)
    }

    @Test
    fun `commander damage stops at zero`() {
        assertEquals(0, tile().changeHeroDamage(fromId = 1, delta = -1).heroDamageMap[1])
    }
}
