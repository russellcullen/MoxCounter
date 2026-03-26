package dev.russellcullen.moxcounter.ui.board

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerLayoutTest {

    @Test
    fun `default endcapLayout is false`() {
        val layout = PlayerLayout(numPlayers = 4)

        assertFalse(layout.endcapLayout)
    }

    @Test
    fun `endcapLayout is stored correctly when set to true`() {
        val layout = PlayerLayout(numPlayers = 4, endcapLayout = true)

        assertTrue(layout.endcapLayout)
    }

    @Test
    fun `two layouts with same values are equal`() {
        val a = PlayerLayout(numPlayers = 4, endcapLayout = true)
        val b = PlayerLayout(numPlayers = 4, endcapLayout = true)

        assertEquals(a, b)
    }

    @Test
    fun `two layouts differ when numPlayers differs`() {
        val a = PlayerLayout(numPlayers = 4)
        val b = PlayerLayout(numPlayers = 6)

        assertNotEquals(a, b)
    }

    @Test
    fun `two layouts differ when endcapLayout differs`() {
        val a = PlayerLayout(numPlayers = 4, endcapLayout = false)
        val b = PlayerLayout(numPlayers = 4, endcapLayout = true)

        assertNotEquals(a, b)
    }

    @Test
    fun `copy produces independent instance with changed numPlayers`() {
        val original = PlayerLayout(numPlayers = 4, endcapLayout = true)

        val copy = original.copy(numPlayers = 6)

        assertEquals(6, copy.numPlayers)
        assertTrue(copy.endcapLayout)
        assertEquals(4, original.numPlayers)
    }
}
