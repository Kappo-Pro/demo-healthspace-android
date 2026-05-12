package com.vitalflow.app.mediapipe

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import com.vitalflow.app.data.model.response.AnnotationItem
import com.vitalflow.app.utils.hexToColor
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class AnnotationOverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var annotations: List<AnnotationItem?> = emptyList()
    private val paint = Paint()
    private val textPaint = Paint()
    private var imageView: ImageView? = null

    fun setAnnotations(annotations: List<AnnotationItem?>?, imageView: ImageView) {
        this.annotations = annotations ?: emptyList()
        this.imageView = imageView
        // Trigger a redraw after the layout pass
        post { invalidate() }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val imgView = imageView ?: return


        val bitmap = (imgView.drawable as? BitmapDrawable)?.bitmap
        if (bitmap == null || bitmap.width == 0 || bitmap.height == 0) {

            return
        }

        val imageMatrix = imgView.imageMatrix
        val imageRect = RectF(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
        imageMatrix.mapRect(imageRect)

        val scaleX = imageRect.width() / bitmap.width.toFloat()
        val scaleY = imageRect.height() / bitmap.height.toFloat()

        annotations.forEach { annotation ->
            annotation?.let {
                paint.color = it.color?.hexToColor() ?: Color.RED
                paint.strokeWidth = it.thickness?.toFloat() ?: 2f
                paint.style = Paint.Style.STROKE

                fun transformPoint(x: Float, y: Float): Pair<Float, Float> {
                    val drawX = x * scaleX + imageRect.left
                    val drawY = y * scaleY + imageRect.top
                    return Pair(drawX, drawY)
                }

                when (it.type) {
                    "circle" -> {
                        val points = it.points
                        if (points?.size == 1) {
                            val center = points.first()
                            if (center?.x != null && center.y != null) {
                                val (drawX, drawY) = transformPoint(center.x, center.y)
                                canvas.drawCircle(drawX, drawY, 30f, paint)
                            }
                        } else if (points?.size == 2) {
                            val p1 = points.first()
                            val p2 = points.last()
                            if (p1?.x != null && p1.y != null && p2?.x != null && p2.y != null) {
                                val (drawX1, drawY1) = transformPoint(p1.x, p1.y)
                                val (drawX2, drawY2) = transformPoint(p2.x, p2.y)
                                val centerX = (drawX1 + drawX2) / 2
                                val centerY = (drawY1 + drawY2) / 2
                                val radius = kotlin.math.hypot(drawX1 - drawX2, drawY1 - drawY2) / 2
                                canvas.drawCircle(centerX, centerY, radius, paint)
                            }
                        }
                    }
                    "arrow" -> {
                        val points = it.points
                        if (points?.size == 2) {
                            val start = points.first()
                            val end = points.last()
                            if (start?.x != null && start.y != null && end?.x != null && end.y != null) {
                                val (drawStartX, drawStartY) = transformPoint(start.x, start.y)
                                val (drawEndX, drawEndY) = transformPoint(end.x, end.y)
                                drawArrow(canvas, drawStartX, drawStartY, drawEndX, drawEndY, paint)
                            }
                        }
                    }
                    "line" -> {
                        val points = it.points
                        if (points?.size == 2) {
                            val start = points.first()
                            val end = points.last()
                            if (start?.x != null && start.y != null && end?.x != null && end.y != null) {
                                val (drawStartX, drawStartY) = transformPoint(start.x, start.y)
                                val (drawEndX, drawEndY) = transformPoint(end.x, end.y)
                                canvas.drawLine(drawStartX, drawStartY, drawEndX, drawEndY, paint)
                            }
                        }
                    }
                    "freehand" -> {
                        val points = it.points
                        if (!points.isNullOrEmpty()) {
                            val path = android.graphics.Path()
                            val firstPoint = points.first()
                            if (firstPoint?.x != null && firstPoint.y != null) {
                                val (drawX, drawY) = transformPoint(firstPoint.x, firstPoint.y)
                                path.moveTo(drawX, drawY)
                                points.subList(1, points.size).forEach { nextPoint ->
                                    if (nextPoint?.x != null && nextPoint.y != null) {
                                        val (nextDrawX, nextDrawY) = transformPoint(nextPoint.x, nextPoint.y)
                                        path.lineTo(nextDrawX, nextDrawY)
                                    }
                                }
                                canvas.drawPath(path, paint)
                            }
                        }
                    }
                    "text" -> {
                        val points = it.points
                        val text = it.text
                        val fontSize = it.fontSize
                        if (points?.size == 1 && text != null && fontSize != null) {
                            val location = points.first()
                            if (location?.x != null && location.y != null) {
                                val (drawX, drawY) = transformPoint(location.x, location.y)
                                textPaint.color = paint.color
                                textPaint.textSize = fontSize * scaleY
                                textPaint.style = Paint.Style.FILL
                                canvas.drawText(text, drawX, drawY, textPaint)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun drawArrow(canvas: Canvas, fromX: Float, fromY: Float, toX: Float, toY: Float, paint: Paint) {
        val headLength = 20f
        val angle = kotlin.math.atan2((toY - fromY).toDouble(), (toX - fromX).toDouble())
        val path = Path()
        path.moveTo(fromX, fromY)
        path.lineTo(toX, toY)

        val arrowHeadLeftX = (toX - headLength * cos(angle - Math.PI / 6)).toFloat()
        val arrowHeadLeftY = (toY - headLength * sin(angle - Math.PI / 6)).toFloat()
        val arrowHeadRightX = (toX - headLength * cos(angle + Math.PI / 6)).toFloat()
        val arrowHeadRightY = (toY - headLength * sin(angle + Math.PI / 6)).toFloat()

        path.moveTo(arrowHeadLeftX, arrowHeadLeftY)
        path.lineTo(toX, toY)
        path.lineTo(arrowHeadRightX, arrowHeadRightY)

        canvas.drawPath(path, paint)
    }
}
