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
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.domain.model.Hour
import ru.kurs.atmosfera.domain.model.TemperatureUnit
import kotlin.math.roundToInt
import kotlin.math.sin

private val blue = Color.rgb(56, 114, 255)
private val amber = Color.rgb(255, 183, 51)

class RangeBar(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeWidth = resources.displayMetrics.density * 5
    }
    private var start = 0f
    private var end = 0f

    fun setRange(low: Int, high: Int, minimum: Int, maximum: Int) {
        val span = (maximum - minimum).coerceAtLeast(1)
        start = (low - minimum).toFloat() / span
        end = (high - minimum).toFloat() / span
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val y = height / 2f
        val pad = paint.strokeWidth / 2
        val length = width - 2 * pad
        paint.shader = null
        paint.color = context.getColor(R.color.tint)
        canvas.drawLine(pad, y, width - pad, y, paint)
        val x = pad + length * start
        val right = pad + length * end
        paint.shader = LinearGradient(x, y, maxOf(x + 1, right), y, Color.rgb(91, 174, 255), amber, Shader.TileMode.CLAMP)
        if (start == end) canvas.drawPoint(x, y, paint) else canvas.drawLine(x, y, right, y, paint)
    }
}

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

class DaylightArc(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var fraction: Float? = null
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        val d = resources.displayMetrics.density
        val base = height - 5 * d
        fun x(t: Float) = 10 * d + (width - 20 * d) * t
        fun y(t: Float) = base - (base - 12 * d) * sin(t * Math.PI).toFloat()
        val arc = Path().apply {
            moveTo(x(0f), base)
            for (i in 1..60) lineTo(x(i / 60f), y(i / 60f))
        }
        paint.color = context.getColor(R.color.sun_fill)
        paint.style = Paint.Style.FILL
        canvas.drawPath(arc, paint)
        paint.color = amber
        paint.strokeWidth = 2 * d
        paint.style = Paint.Style.STROKE
        canvas.drawPath(arc, paint)
        paint.style = Paint.Style.FILL
        fraction?.takeIf { it in 0f..1f }?.let { canvas.drawCircle(x(it), y(it), 7 * d, paint) }
    }
}
