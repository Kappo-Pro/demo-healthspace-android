package com.vitalflow.app.mediapipe

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.vitalflow.app.R
import com.vitalflow.app.ui.home.omnirom.screenshot.ExpandedScreenshotViewModel

class ScreenshotOverlayView(
    context: Context,
    attrs: AttributeSet?
) : View(context, attrs) {

    private var pointPaint = Paint()
    private var pointBorderPaint = Paint()
    private var linePaint = Paint()

    companion object {
        private const val LANDMARK_STROKE_WIDTH = 4F
    }

    init {
        initPaints()
    }

    private fun initPaints() {
        linePaint = Paint().apply {
            color = ContextCompat.getColor(context!!, R.color.color_f0f0f0)
            strokeWidth = LANDMARK_STROKE_WIDTH
            style = Paint.Style.STROKE
            isAntiAlias = true
            strokeCap = Paint.Cap.SQUARE

            pathEffect = DashPathEffect(
                floatArrayOf(6f, 6f),
                0f
            )
        }

        // Border (white stroke)
        pointBorderPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }

        // Fill (purple)
        pointPaint = Paint().apply {
            color = ContextCompat.getColor(context!!, R.color.color_8A74C7)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
    }


    private var coordinates: List<ExpandedScreenshotViewModel.Coordinate>? = null
    private var imageView: ImageView? = null

//    /* ===================== Paints ===================== */
//
//    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.YELLOW
//        style = Paint.Style.FILL
//    }
//
//    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = ContextCompat.getColor(context, R.color.color_e9d7fe)
//        strokeWidth = 12f
//        style = Paint.Style.STROKE
//        strokeCap = Paint.Cap.ROUND
//        strokeJoin = Paint.Join.ROUND
//    }

    /* ===================== Constants ===================== */

    private val PRESENCE_THRESHOLD = 0.25f
    private val Z_DEPTH_THRESHOLD = 0.2f

    private val LEFT_SIDE_INDICES = setOf(11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31)
    private val RIGHT_SIDE_INDICES = setOf(12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32)

    /* ===================== Public APIs ===================== */

    /** Call once after ImageView bitmap is set */
    fun setImageView(iv: ImageView) {
        imageView = iv
    }

    fun setLandmarkData(data: List<ExpandedScreenshotViewModel.Coordinate>) {
        coordinates = data
        invalidate()
    }

    fun clear() {
        coordinates = null
        invalidate()
    }

    /* ===================== Drawing ===================== */

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val landmarks = coordinates ?: return
        val iv = imageView ?: return
        val drawable = iv.drawable ?: return

        val imageRect = getImageDisplayRect(iv, drawable) ?: return
        val excludedByRotation = getRotationExcludedIndices(landmarks)

        canvas.save()
        canvas.clipRect(imageRect)

        PoseLandmarker.POSE_LANDMARKS.forEach { connection ->
            val startIdx = connection.start()
            val endIdx = connection.end()

            // Skip face landmarks
            if (isLandmarkExcluded(startIdx) || isLandmarkExcluded(endIdx)) return@forEach

            // Skip occluded side due to rotation
            if (excludedByRotation.contains(startIdx) || excludedByRotation.contains(endIdx)) return@forEach

            val start = landmarks.getOrNull(startIdx)
            val end = landmarks.getOrNull(endIdx)
            if (start == null || end == null) return@forEach

            if (!isValidLandmark(start) || !isValidLandmark(end)) return@forEach

            val startX = imageRect.left + start.x!! * imageRect.width()
            val startY = imageRect.top  + start.y!! * imageRect.height()
            val endX   = imageRect.left + end.x!!   * imageRect.width()
            val endY   = imageRect.top  + end.y!!   * imageRect.height()

            canvas.drawLine(startX, startY, endX, endY, linePaint)
            drawLandmarkPoint(canvas, startX, startY)
            drawLandmarkPoint(canvas, endX, endY)
        }

        canvas.restore()
    }

    /* ===================== Validation ===================== */

    private fun isValidLandmark(c: ExpandedScreenshotViewModel.Coordinate): Boolean {
        val x = c.x ?: return false
        val y = c.y ?: return false

        // Must be inside normalized bounds
        if (x < 0f || x > 1f || y < 0f || y > 1f) return false

        // Presence / confidence
        val presence = c.visibility ?: 1f
        if (presence < PRESENCE_THRESHOLD) return false

        return true
    }

    private fun isLandmarkExcluded(index: Int): Boolean {
        return index in 0..10
    }

    /* ===================== Rotation Handling (Z-Depth) ===================== */

    private fun getRotationExcludedIndices(
        landmarks: List<ExpandedScreenshotViewModel.Coordinate>
    ): Set<Int> {

        val leftShoulder = landmarks.getOrNull(11)
        val rightShoulder = landmarks.getOrNull(12)

        val leftZ = leftShoulder?.z
        val rightZ = rightShoulder?.z

        if (leftZ == null || rightZ == null) return emptySet()

        val zDiff = leftZ - rightZ

        return when {
            zDiff > Z_DEPTH_THRESHOLD -> LEFT_SIDE_INDICES
            zDiff < -Z_DEPTH_THRESHOLD -> RIGHT_SIDE_INDICES
            else -> emptySet()
        }
    }

    /* ===================== Image Rect Mapping ===================== */

    private fun getImageDisplayRect(
        iv: ImageView,
        drawable: Drawable
    ): RectF? {
        val matrix = iv.imageMatrix
        val values = FloatArray(9)
        matrix.getValues(values)

        val scaleX = values[Matrix.MSCALE_X]
        val scaleY = values[Matrix.MSCALE_Y]
        val transX = values[Matrix.MTRANS_X]
        val transY = values[Matrix.MTRANS_Y]

        val displayedWidth = drawable.intrinsicWidth * scaleX
        val displayedHeight = drawable.intrinsicHeight * scaleY

        return RectF(
            transX,
            transY,
            transX + displayedWidth,
            transY + displayedHeight
        )
    }

    private fun drawLandmarkPoint(canvas: Canvas, x: Float, y: Float) {
        val outerRadius = 8f
        val innerRadius = 6f

        // White border
        canvas.drawCircle(x, y, outerRadius, pointBorderPaint)

        // Purple fill
        canvas.drawCircle(x, y, innerRadius, pointPaint)
    }
}

