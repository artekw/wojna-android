package pl.wojna.gra

import java.util.ArrayDeque
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private fun simulate(players: Int, turns: IntRange, wars: ClosedRange<Double>) {
        val random = Random(1)
        val n = 4000
        val wins = IntArray(players)
        val games = List(n) {
            val g = Game.deal(players, random)
            val deck = g.hands.flatten().sorted()
            assertEquals(52 / players * players, deck.distinct().size)
            while (!g.over) {
                g.step(random)
                val table = if (g.winner == null) g.laid.flatten() else emptyList()
                assertEquals(deck, (g.hands.flatten() + table).sorted())
                assertTrue("partia się zapętla", g.turns < 50_000)
            }
            g.winner?.let { wins[it]++ }
            g
        }
        val t = games.map { it.turns }.sorted()[n / 2]
        val w = games.map { it.wars }.average()
        println("$players graczy: mediana tur $t, średnia wojen $w, wygrane ${wins.toList()}")
        assertTrue("tury $t", t in turns)
        assertTrue("wojny $w", w in wars)
        wins.forEach { assertEquals(1.0 / players, it.toDouble() / n, 0.04) }
    }

    @Test fun manyGames() {
        simulate(2, 290..370, 25.0..31.0)
        simulate(3, 300..380, 27.0..33.0)
    }

    private fun game(vararg hands: List<Int>) = Game(hands.map { ArrayDeque(it.map { r -> r * 4 }) })

    @Test fun warRules() {
        // Wojna 0 z 1; zwycięzca bierze też kartę gracza 2.
        val g = game(listOf(9, 1, 5, 2), listOf(9, 1, 4, 2), listOf(3, 3))
        g.step(); assertTrue(g.war); assertEquals(listOf(0, 1), g.fighters)
        g.step(); assertEquals(0, g.winner); assertEquals(listOf(8, 1, 1), g.hands.map { it.size })
        // Komu brakuje kart, ten przegrywa wojnę, nawet gdy zakrył ostatnią.
        val short = game(listOf(9, 12), listOf(9, 1, 0))
        short.step(); short.step()
        assertEquals(1, short.winner); assertTrue(short.over); assertEquals(5, short.hands[1].size)
        // Brakuje wszystkim walczącym: bierze trzeci gracz.
        val third = game(listOf(9), listOf(9, 1), listOf(3, 3))
        third.step(); third.step()
        assertEquals(2, third.winner); assertTrue(third.over); assertEquals(5, third.hands[2].size)
        // Nikt nie ma kart: remis.
        val draw = game(listOf(9), listOf(9))
        draw.step(); draw.step()
        assertEquals(null, draw.winner); assertTrue(draw.over)
    }
}
