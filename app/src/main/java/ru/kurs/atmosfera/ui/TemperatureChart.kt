package ru.kurs.atmosfera.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.roundToInt
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.domain.model.Hour
import ru.kurs.atmosfera.domain.model.TemperatureUnit

private val amber = Color.rgb(255, 183, 51)

private val blue = Color.rgb(56, 114, 255)

class TemperatureChart(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private var values = emptyList<Pair<Int, Int>>()
    private var selected = -1

    fun render(hours: List<Hour>, unit: TemperatureUnit, active: Hour?) {
        values = hours.map { it.hour to unit.convert(it.temperature) }
        selected = hours.indexOf(active)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (values.isEmpty()) return
        val min = values.minOf { it.second }
        val max = values.maxOf { it.second }
        val pad = 22 * density
        val top = 36 * density
        val base = height - 27 * density
        val first = values.first().first
        val last = values.last().first
        fun x(i: Int) = if (last == first) width / 2f else
            pad + (width - 2 * pad) * (values[i].first - first) / (last - first)
        fun y(i: Int) = if (min == max) (base + top) / 2 else
            top + (base - top - 8 * density) * (max - values[i].second) / (max - min)
        val line = Path()
        val fill = Path()
        for (i in values.indices) {
            val a = x(i)
            val b = y(i)
            if (i == 0 || values[i].first != values[i - 1].first + 1) {
                line.moveTo(a, b)
                fill.moveTo(a, base)
                fill.lineTo(a, b)
            } else {
                val middle = (x(i - 1) + a) / 2
                line.cubicTo(middle, y(i - 1), middle, b, a, b)
                fill.cubicTo(middle, y(i - 1), middle, b, a, b)
            }
            if (i == values.lastIndex || values[i + 1].first != values[i].first + 1) {
                fill.lineTo(a, base)
                fill.close()
            }
        }
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(0f, top, 0f, base, 0x553872FF, 0x003872FF, Shader.TileMode.CLAMP)
        canvas.drawPath(fill, paint)
        paint.shader = null
        paint.color = blue
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2 * density
        canvas.drawPath(line, paint)
        paint.style = Paint.Style.FILL
        val count = minOf(values.size, (width / (55 * density)).toInt().coerceIn(2, 6))
        var previous = -100f * density
        for (k in 0 until count) {
            val i = (values.lastIndex * k.toFloat() / maxOf(1, count - 1)).roundToInt()
            val a = x(i)
            val b = y(i)
            if (a - previous < 43 * density) continue
            previous = a
            val t = values[i].second
            paint.color = context.getColor(R.color.ink)
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = 12 * density
            canvas.drawText(if (t > 0) "+$t°" else "$t°", a, b - 11 * density, paint)
            paint.color = context.getColor(R.color.muted)
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 11 * density
            canvas.drawText(context.getString(R.string.hour, values[i].first), a, height - 9 * density, paint)
            paint.color = blue
            canvas.drawCircle(a, b, 4.5f * density, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(a, b, 2.7f * density, paint)
        }
        for (i in values.indices) {
            if (i == selected || (values.getOrNull(i - 1)?.first != values[i].first - 1 &&
                        values.getOrNull(i + 1)?.first != values[i].first + 1)) {
                paint.color = if (i == selected) amber else blue
                canvas.drawCircle(x(i), y(i), (if (i == selected) 5f else 3f) * density, paint)
            }
        }
    }
}
