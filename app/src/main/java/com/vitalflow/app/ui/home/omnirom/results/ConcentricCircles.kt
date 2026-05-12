package com.vitalflow.app.ui.home.omnirom.results

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.vitalflow.app.R
import com.vitalflow.app.utils.getThemedColor
import kotlin.math.min

class ConcentricCircles(context: Context, attrs: AttributeSet?) :
    View(context, attrs) {

    private val paint1 = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 20f
        color = context.getThemedColor(R.attr.splashTextColor)
        isAntiAlias = true
        alpha = 50
    }

    private val paint2 = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 80f
        color = context.getThemedColor(R.attr.splashTextColor)
        isAntiAlias = true
        alpha = 50
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val maxRadius = min(width, height) / 2f

        val segments = 4
        val gap = maxRadius / segments

        canvas.drawCircle(cx, cy, gap - 20f, paint2)
        canvas.drawCircle(cx, cy, 2 * gap - 20f, paint2)
        canvas.drawCircle(cx, cy, 3 * gap - 20f, paint2)
        canvas.drawCircle(cx, cy, 4 * gap - 40f, paint1)
    }
}
