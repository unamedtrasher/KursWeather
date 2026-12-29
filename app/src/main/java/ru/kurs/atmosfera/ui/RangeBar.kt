package ru.kurs.atmosfera.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import ru.kurs.atmosfera.R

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
