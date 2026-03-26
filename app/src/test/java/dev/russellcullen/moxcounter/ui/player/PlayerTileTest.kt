package dev.russellcullen.moxcounter.ui.player

import androidx.compose.ui.graphics.Color
import dev.russellcullen.moxcounter.ui.board.dialog.assignDamageFrom
import org.junit.Assert.assertEquals
import org.junit.Test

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
    fun `assignDamageFrom adds new entry when no prior damage from that player`() {
        val tile = tile()

        val updated = tile.assignDamageFrom(otherId = 1, damage = 7)

        assertEquals(7, updated.heroDamageMap[1])
    }

    @Test
    fun `assignDamageFrom overwrites existing entry for same player`() {
        val tile = tile(heroDamageMap = mapOf(1 to 3))

        val updated = tile.assignDamageFrom(otherId = 1, damage = 8)

        assertEquals(8, updated.heroDamageMap[1])
    }

    @Test
    fun `assignDamageFrom preserves damage entries from other players`() {
        val tile = tile(heroDamageMap = mapOf(2 to 5))

        val updated = tile.assignDamageFrom(otherId = 1, damage = 3)

        assertEquals(5, updated.heroDamageMap[2])
        assertEquals(3, updated.heroDamageMap[1])
    }

    @Test
    fun `assignDamageFrom does not mutate the original tile`() {
        val tile = tile(heroDamageMap = mapOf(1 to 2))

        tile.assignDamageFrom(otherId = 1, damage = 99)

        assertEquals(2, tile.heroDamageMap[1])
    }
}
