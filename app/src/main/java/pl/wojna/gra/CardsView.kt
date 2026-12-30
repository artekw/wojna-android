package pl.wojna.gra

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

/** Rysuje rząd kart, w razie potrzeby zachodzących na siebie; null to karta zakryta. */
class CardsView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    var cards: List<Int?> = emptyList()
        set(value) { field = value; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    override fun onDraw(canvas: Canvas) {
        if (cards.isEmpty()) return
        val room = (width - paddingLeft - paddingRight).toFloat()
        val h = minOf((height - paddingTop - paddingBottom).toFloat(), room * 1.4f, 220 * resources.displayMetrics.density)
        val w = h / 1.4f
        val shift = if (cards.size > 1) minOf(w * 1.06f, (room - w) / (cards.size - 1)) else 0f
        val left = (width - w - shift * (cards.size - 1)) / 2
        cards.forEachIndexed { i, card ->
            canvas.save()
            canvas.translate(left + i * shift, (height - h) / 2)
            canvas.scale(w / 100, w / 100) // dalej karta ma zawsze 100 x 140
            drawCard(canvas, card)
            canvas.restore()
        }
    }

    private fun drawCard(canvas: Canvas, card: Int?) {
        paint.style = Paint.Style.FILL
        paint.color = context.getColor(R.color.card)
        canvas.drawRoundRect(.5f, .5f, 99.5f, 139.5f, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = .8f
        paint.color = context.getColor(R.color.card_edge)
        canvas.drawRoundRect(.5f, .5f, 99.5f, 139.5f, 6f, 6f, paint)
        paint.style = Paint.Style.FILL
        if (card == null) {
            canvas.drawBitmap(art(R.drawable.card_back), null, RectF(5f, 5f, 95f, 135f), paint)
            return
        }

        val ink = context.getColor(if (isRed(card)) R.color.card_red else R.color.card_black)
        val pip = PIPS[card % 4]
        paint.color = ink
        repeat(2) {
            paint.textSize = 23f
            paint.textScaleX = 1f
            paint.textScaleX = minOf(1f, 16f / paint.measureText(rankName(card)))
            canvas.drawText(rankName(card), 9.5f, 20f, paint)
            drawPip(canvas, pip, 9.5f, 29f, 12f)
            canvas.rotate(180f, 50f, 70f)
        }
        when (val r = rank(card)) {
            in 0..8 -> for ((x, y) in layout(r + 2)) {
                canvas.save()
                if (y > .5f) canvas.rotate(180f, 50f, 70f)
                val up = if (y > .5f) 1 - y else y
                drawPip(canvas, pip, 50f + 20 * (if (y > .5f) -x else x), 22f + 96 * up, 20f)
                canvas.restore()
            }
            12 -> if (card % 4 == 0) canvas.drawBitmap(art(R.drawable.ace_spades), null, RectF(18.5f, 30f, 81.5f, 110f), paint)
                else drawPip(canvas, pip, 50f, 70f, 34f)
            else -> {
                val sheet = art(R.drawable.courts) // kolumny W, D, K; wiersze to kolory
                val w = sheet.width / 3
                val h = sheet.height / 4
                val x = (r - 9) * w
                val y = card % 4 * h
                val frame = RectF(18f, 18f, 82f, 122f)
                canvas.drawBitmap(sheet, Rect(x, y, x + w, y + h), frame, paint)
                paint.style = Paint.Style.STROKE
                paint.color = context.getColor(R.color.card_black)
                canvas.drawRect(frame, paint)
            }
        }
    }

    private fun drawPip(canvas: Canvas, pip: Path, x: Float, y: Float, size: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(size, size)
        canvas.drawPath(pip, paint)
        canvas.restore()
    }

    private fun art(id: Int) = ART.getOrPut(id) { BitmapFactory.decodeResource(resources, id) }

    private companion object {
        val ART = HashMap<Int, Bitmap>()

        /** Miejsca symboli na karcie: x to -1, 0, 1 (kolumna), y od 0 (góra) do 1 (dół). */
        fun layout(n: Int): List<Pair<Float, Float>> {
            val sides = when (n) { 2, 3 -> emptyList(); 4, 5 -> listOf(0f, 1f); 6, 7, 8 -> listOf(0f, .5f, 1f); else -> listOf(0f, 1 / 3f, 2 / 3f, 1f) }
            val middle = when (n) { 2 -> listOf(0f, 1f); 3 -> listOf(0f, .5f, 1f); 5, 9 -> listOf(.5f); 7 -> listOf(.25f); 8 -> listOf(.25f, .75f); 10 -> listOf(1 / 6f, 5 / 6f); else -> emptyList() }
            return sides.flatMap { listOf(-1f to it, 1f to it) } + middle.map { 0f to it }
        }

        fun stem(p: Path) = p.apply {
            moveTo(-.05f, .05f)
            quadTo(-.04f, .4f, -.2f, .5f)
            lineTo(.2f, .5f)
            quadTo(.04f, .4f, .05f, .05f)
            close()
        }

        /** ♠♥♦♣ w kwadracie od -0,5 do 0,5. */
        val PIPS = listOf(
            stem(Path().apply {
                moveTo(0f, -.5f)
                cubicTo(-.1f, -.25f, -.45f, -.1f, -.45f, .14f)
                cubicTo(-.45f, .4f, -.12f, .4f, 0f, .16f)
                cubicTo(.12f, .4f, .45f, .4f, .45f, .14f)
                cubicTo(.45f, -.1f, .1f, -.25f, 0f, -.5f)
                close()
            }),
            Path().apply {
                moveTo(0f, .5f)
                cubicTo(-.1f, .22f, -.47f, .05f, -.47f, -.22f)
                cubicTo(-.47f, -.54f, -.08f, -.54f, 0f, -.25f)
                cubicTo(.08f, -.54f, .47f, -.54f, .47f, -.22f)
                cubicTo(.47f, .05f, .1f, .22f, 0f, .5f)
                close()
            },
            Path().apply {
                moveTo(0f, -.5f)
                quadTo(.15f, -.2f, .39f, 0f)
                quadTo(.15f, .2f, 0f, .5f)
                quadTo(-.15f, .2f, -.39f, 0f)
                quadTo(-.15f, -.2f, 0f, -.5f)
                close()
            },
            stem(Path().apply {
                addCircle(0f, -.26f, .23f, Path.Direction.CCW)
                addCircle(-.25f, .1f, .23f, Path.Direction.CCW)
                addCircle(.25f, .1f, .23f, Path.Direction.CCW)
                addCircle(0f, 0f, .12f, Path.Direction.CCW)
            }),
        )
    }
}
