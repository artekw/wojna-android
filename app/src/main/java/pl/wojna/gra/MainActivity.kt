package pl.wojna.gra

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private var game: Game? = null
    private val handler = Handler(Looper.getMainLooper())
    private val message by lazy { findViewById<TextView>(R.id.message) }
    private val board by lazy { findViewById<LinearLayout>(R.id.board) }
    private val auto by lazy { findViewById<Switch>(R.id.auto) }
    private val speed by lazy { findViewById<SeekBar>(R.id.speed) }

    /** Od 1,5 s (suwak w lewo) do 30 ms na wyłożenie. */
    private val delay get() = 1500L - speed.progress * 1470L / 100

    private val tick: Runnable = Runnable { step(); schedule() }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContentView(R.layout.main)
        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            findViewById<LinearLayout>(R.id.table).orientation = LinearLayout.HORIZONTAL
            for (id in listOf(R.id.board, R.id.panel)) findViewById<View>(id).layoutParams.apply {
                width = 0
                height = LinearLayout.LayoutParams.MATCH_PARENT
            }
        }
        findViewById<CardsView>(R.id.deck).apply { cards = listOf(null); setOnClickListener { step() } }
        findViewById<View>(R.id.two).setOnClickListener { start(2) }
        findViewById<View>(R.id.three).setOnClickListener { start(3) }
        findViewById<View>(R.id.again).setOnClickListener { reset() }
        findViewById<View>(R.id.restart).setOnClickListener {
            stopAuto()
            AlertDialog.Builder(this).setMessage("Przerwać tę partię i zacząć nową?")
                .setPositiveButton("Nowa gra") { _, _ -> reset() }
                .setNegativeButton("Gram dalej", null).show()
        }
        auto.setOnCheckedChangeListener { _, _ -> schedule() }
        speed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) = schedule()
            override fun onStartTrackingTouch(bar: SeekBar) {}
            override fun onStopTrackingTouch(bar: SeekBar) {}
        })
        @Suppress("DEPRECATION")
        game = state?.getSerializable("game") as Game?
        render()
    }

    // Przełącznik i suwak Android zapisuje sam.
    override fun onSaveInstanceState(state: Bundle) {
        super.onSaveInstanceState(state)
        state.putSerializable("game", game)
    }

    override fun onResume() { super.onResume(); schedule() }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }

    private fun schedule() {
        handler.removeCallbacks(tick)
        if (auto.isChecked && game?.over == false) handler.postDelayed(tick, delay)
    }

    private fun stopAuto() { auto.isChecked = false }
    private fun start(players: Int) { game = Game.deal(players); render() }
    private fun reset() { stopAuto(); game = null; render() }
    private fun step() { game?.step(); render() }

    private fun name(player: Int) = when {
        player == 0 -> "Ty"
        game!!.hands.size == 2 -> "Komputer"
        else -> "Komputer $player"
    }

    private fun render() {
        val g = game
        val playing = g != null && !g.over
        findViewById<View>(R.id.table).visibility = if (playing) View.VISIBLE else View.GONE
        findViewById<View>(R.id.menu).visibility = if (playing) View.GONE else View.VISIBLE
        for (id in listOf(R.id.two, R.id.three)) findViewById<View>(id).visibility = if (g == null) View.VISIBLE else View.GONE
        findViewById<View>(R.id.again).visibility = if (g == null) View.GONE else View.VISIBLE
        val title = findViewById<TextView>(R.id.title)
        val subtitle = findViewById<TextView>(R.id.subtitle)
        if (g == null) {
            title.text = "Wojna"
            subtitle.text = "Grasz przeciw komputerowi.\nIlu graczy przy stole?"
            return
        }
        val stats = "Tury: ${g.turns}   Wojny: ${g.wars}"
        if (g.over) {
            title.text = when (val w = g.winner) { null -> "Remis"; 0 -> "Wygrana!"; else -> "Wygrywa ${name(w)}" }
            subtitle.text = stats
            return
        }
        findViewById<TextView>(R.id.stats).text = stats

        if (board.childCount != g.hands.size) {
            board.removeAllViews()
            repeat(g.hands.size) { layoutInflater.inflate(R.layout.row, board) }
        }
        for (p in g.hands.indices) {
            val row = board.getChildAt(g.hands.size - 1 - p) // człowiek na dole
            row.setBackgroundColor(if (g.winner == p) getColor(R.color.win) else Color.TRANSPARENT)
            row.findViewById<TextView>(R.id.name).text = name(p)
            row.findViewById<TextView>(R.id.count).text =
                if (g.hands[p].isEmpty() && g.laid[p].isEmpty()) "odpada" else "Kart: ${g.hands[p].size}"
            row.findViewById<CardsView>(R.id.cards).apply {
                cards = g.laid[p].mapIndexed { i, card -> card.takeIf { i % 2 == 0 } }
                contentDescription = cards.joinToString { if (it == null) "zakryta" else rankName(it) + suitName(it) }
            }
        }

        val w = g.winner
        val pot = g.laid.sumOf { it.size }
        message.text = when {
            g.war -> "WOJNA! " + g.fighters.joinToString(" – ") { name(it) } + "\nDotknij talii, by dołożyć karty"
            g.turns == 0 -> "Dotknij talii, aby wyłożyć kartę"
            w == 0 -> "Bierzesz karty: $pot"
            else -> "${name(w!!)} bierze karty: $pot" + if (g.hands[0].isEmpty()) "\nNie masz już kart, komputery grają dalej" else ""
        }
        if (g.war) message.setTextColor(getColor(R.color.war))
        else TypedValue().let { theme.resolveAttribute(android.R.attr.textColorPrimary, it, true); message.setTextColor(getColorStateList(it.resourceId)) }
    }
}
