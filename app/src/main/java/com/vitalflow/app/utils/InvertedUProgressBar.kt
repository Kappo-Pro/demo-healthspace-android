package com.vitalflow.app.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.vitalflow.app.R
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

class InvertedUProgressBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val rectF = RectF()
    private var currentProgress = 0f
    private var maxProgress = 100f
    private var strokeWidth = 20f
    private var backgroundColor = Color.GRAY

    init {
        paint.strokeWidth = strokeWidth
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val desiredHeight = ceil(max(width / 2f, strokeWidth)).toInt()
        val height = resolveSize(desiredHeight, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()

        val diameter = width - strokeWidth
        val radius = diameter / 2f

        val centerY = height - radius
        val top = centerY - radius
        val bottom = centerY + radius

        val left = strokeWidth / 2f
        val right = width - strokeWidth / 2f

        rectF.set(left, top, right, bottom)

        paint.color = backgroundColor
        canvas.drawArc(rectF, 180f, 180f, false, paint)

        val progressPercentage = (currentProgress / maxProgress).coerceIn(0f, 2f) //Allow up to 200% for red to fill
        val progressAngle = min(180f, progressPercentage * 180f) //Limit to 180 degrees

        val greenAngle = min(1f, 0.8f) * 180f
        val yellowAngle = min(1f, max(0f, (progressPercentage * 180f) - greenAngle))
        val redAngle = max(0f, progressAngle - greenAngle - yellowAngle)

        // Draw green part
        paint.color = ContextCompat.getColor(context, R.color.color_BDFF00) // Green
        canvas.drawArc(rectF, 180f, min(progressAngle, greenAngle), false, paint)

        // Draw yellow part
        if (progressPercentage > 0.8f) {
            paint.color = Color.YELLOW
            canvas.drawArc(rectF, 180f + greenAngle, min(yellowAngle, progressAngle - greenAngle), false, paint)
        }

        // Draw red part
        if (progressPercentage > 1f) {
            paint.color = Color.RED
            canvas.drawArc(rectF, 180f + greenAngle + yellowAngle, redAngle, false, paint)
        }
    }

    fun setProgress(value: Float) {
        currentProgress = value
        invalidate()
    }

    fun setMaxProgress(max: Float) {
        maxProgress = max
        invalidate()
    }

    fun setBackgroundBarColor(color: Int) {
        backgroundColor = color
        invalidate()
    }

    fun setStrokeWidth(width: Float) {
        strokeWidth = width
        paint.strokeWidth = width
        invalidate()
    }
}
