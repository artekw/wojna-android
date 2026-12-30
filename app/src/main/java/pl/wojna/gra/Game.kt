package pl.wojna.gra

import java.io.Serializable
import java.util.ArrayDeque
import kotlin.random.Random

/** Karta to liczba 0..51: starszeństwo = karta / 4 (0 = dwójka, 12 = as), kolor = karta % 4. */
fun rank(card: Int) = card / 4
fun rankName(card: Int) = listOf("2", "3", "4", "5", "6", "7", "8", "9", "10", "W", "D", "K", "A")[rank(card)]
fun suitName(card: Int) = "♠♥♦♣"[card % 4].toString()
fun isRed(card: Int) = card % 4 in 1..2

/** Cała logika gry, bez zależności od Androida. Gracz 0 to człowiek. */
class Game(val hands: List<ArrayDeque<Int>>) : Serializable {
    /** Karty wyłożone w bieżącej turze; pozycje nieparzyste są zakryte. Po rozstrzygnięciu zostają tylko do pokazania. */
    val laid = hands.map { ArrayList<Int>() }
    var turns = 0; private set
    var wars = 0; private set
    /** Trwa wojna: następny krok dokłada po dwie karty. */
    var war = false; private set
    var over = false; private set
    /** Kto wziął ostatni stół; null w trakcie wojny, przed startem i przy remisie. */
    var winner: Int? = null; private set
    var fighters = hands.indices.toList(); private set

    /** Jedno wyłożenie kart: początek tury albo kolejna runda wojny. */
    fun step(random: Random = Random) {
        if (over) return
        if (war) {
            val able = fighters.filter { hands[it].size >= 2 }
            fighters.forEach { p -> repeat(2) { hands[p].poll()?.let(laid[p]::add) } }
            fighters = able
        } else {
            turns++
            laid.forEach { it.clear() }
            fighters = hands.indices.filter { hands[it].isNotEmpty() }
            fighters.forEach { laid[it] += hands[it].poll()!! }
        }
        winner = null
        if (fighters.isEmpty()) { // wszystkim walczącym zabrakło kart
            val taker = hands.indices.firstOrNull { hands[it].isNotEmpty() }
            if (taker != null) take(taker, random) else { war = false; over = true }
            return
        }
        val best = fighters.maxOf { rank(laid[it].last()) }
        fighters = fighters.filter { rank(laid[it].last()) == best }
        if (fighters.size == 1) take(fighters[0], random) else { war = true; wars++ }
    }

    private fun take(player: Int, random: Random) {
        hands[player] += laid.flatten().shuffled(random)
        winner = player
        war = false
        over = hands.count { it.isNotEmpty() } == 1
    }

    companion object {
        /** Dla 3 graczy jedna karta zostaje odłożona, bo 52 nie dzieli się przez 3. */
        fun deal(players: Int, random: Random = Random): Game {
            val size = 52 / players
            return Game((0 until 52).shuffled(random).chunked(size).take(players).map { ArrayDeque(it) })
        }
    }
}
