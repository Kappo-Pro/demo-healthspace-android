package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View


class SpeedometerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0f // Value between 0 and 1
    private val paint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 20f
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = width / 2f
        val centerX = width / 2f
        val centerY = height / 2f

        // Draw background arc
        paint.color = Color.LTGRAY
        canvas.drawArc(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius,
            180f,
            180f,
            false,
            paint
        )

        // Draw progress arc
        paint.color = Color.GREEN
        canvas.drawArc(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius,
            180f,
            progress * 180f,
            false,
            paint
        )
    }

    fun setProgress(value: Float) {
        progress = value.coerceIn(0f, 1f)
        invalidate() // Redraw the view
    }
}
