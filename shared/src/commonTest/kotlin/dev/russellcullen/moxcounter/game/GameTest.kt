package dev.russellcullen.moxcounter.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GameTest {
    private val game = Game.new(PlayerLayout.FOUR_ENDS, startingLife = 40)

    @Test
    fun `new game has distinct players at starting life`() {
        PlayerLayout.entries.forEach { layout ->
            val players = Game.new(layout, startingLife = 30).players

            assertEquals(layout.numPlayers, players.map { it.id }.toSet().size)
            assertEquals(layout.numPlayers, players.map { it.color }.toSet().size)
            assertEquals(setOf(30), players.map { it.totalLife }.toSet())
        }
    }

    @Test
    fun `changes only affect the given player`() {
        val changed = game.changeLife(playerId = 1, delta = -5).changeCommanderDamage(playerId = 2, fromId = 0, delta = 3)

        assertEquals(listOf(40, 35, 37, 40), changed.players.map { it.totalLife })
    }

    @Test
    fun `changing to a color nobody has only affects the given player`() {
        val unused = PlayerColors.first { color -> game.players.none { it.color == color } }

        val changed = game.changeColor(playerId = 1, color = unused)

        assertEquals(game.players.map { if (it.id == 1) it.copy(color = unused) else it }, changed.players)
    }

    @Test
    fun `changing to another player's color trades with them`() {
        val (first, second, third, fourth) = game.players.map { it.color }

        val changed = game.changeColor(playerId = 1, color = fourth)

        assertEquals(listOf(first, fourth, third, second), changed.players.map { it.color })
    }

    @Test
    fun `restart clears life and damage but keeps the players`() {
        val restarted =
            game
                .changeLife(playerId = 1, delta = -5)
                .changeCommanderDamage(playerId = 2, fromId = 0, delta = 3)
                .restart(startingLife = 20)

        assertEquals(20, restarted.startingLife)
        assertEquals(listOf(20, 20, 20, 20), restarted.players.map { it.totalLife })
        assertEquals(game.players.map { it.id to it.color }, restarted.players.map { it.id to it.color })
    }

    @Test
    fun `game is encoded in a stable format`() {
        val text = "30,FOUR_ENDS;0,12,-1;1,30,-2,0,7,3,2;2,30,-3;3,30,-4"

        val decoded = Game.decode(text)

        assertEquals(PlayerLayout.FOUR_ENDS, decoded?.layout)
        assertEquals(listOf(12, 21, 30, 30), decoded?.players?.map { it.totalLife })
        assertEquals(text, decoded?.encode())
    }

    @Test
    fun `games saved with replaced colors get the new shades`() {
        val oldColors = listOf(0xFFEA580C, 0xFFCA8A04, 0xFF16A34A, 0xFF06B6D4, 0xFF1D4ED8, 0xFF9333EA)
        val players = oldColors.mapIndexed { id, color -> "$id,40,${color.toInt()}" }

        val decoded = Game.decode("40,SIX_ENDS;" + players.joinToString(";"))

        assertEquals(listOf(Orange, Yellow, Green, Cyan, Blue, Purple), decoded?.players?.map { it.color })
    }

    @Test
    fun `decode rejects invalid games`() {
        val player = "40,-1"
        assertNotNull(Game.decode("40,TWO;0,$player;1,$player,0,5"))

        listOf(
            "",
            "40",
            "40,SEVEN;0,$player;1,$player",
            "40,THREE;0,$player;1,$player",
            "40,TWO;0,$player;0,$player",
            "40,TWO;0,$player;1,$player,0",
            "40,TWO;0,$player;1,40,red",
            // The format before layouts were saved by name.
            "40,2,0;0,$player;1,$player",
        ).forEach { assertNull(Game.decode(it), "Expected \"$it\" to be rejected") }
    }
}
