package dev.russellcullen.moxcounter.ui.board

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayerLayoutTest {
    @Test
    fun `two to six players are supported`() {
        assertEquals(listOf(2, 3, 4, 5, 6), PlayerLayout.playerCounts)
    }

    @Test
    fun `only four and six players have a choice of layout`() {
        assertEquals(listOf(4, 6), PlayerLayout.playerCounts.filter { PlayerLayout.forPlayerCount(it).size > 1 })
    }

    @Test
    fun `layout options have the requested number of players`() {
        PlayerLayout.playerCounts.forEach { count ->
            assertTrue(PlayerLayout.forPlayerCount(count).all { it.numPlayers == count })
        }
    }

    @Test
    fun `unsupported player counts have no layouts`() {
        assertEquals(emptyList(), PlayerLayout.forPlayerCount(1))
        assertEquals(emptyList(), PlayerLayout.forPlayerCount(7))
    }
}
