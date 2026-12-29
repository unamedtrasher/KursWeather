package ru.kurs.atmosfera.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin
import ru.kurs.atmosfera.R

private val amber = Color.rgb(255, 183, 51)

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
