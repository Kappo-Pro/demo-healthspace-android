package com.vitalflow.app.mediapipe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.R
import kotlin.math.max
import kotlin.math.min

class OverlayView(context: Context?, attrs: AttributeSet?) : View(context, attrs) {

    private var results: PoseLandmarkerResult? = null
    private var pointPaint = Paint()
    private var pointBorderPaint = Paint()
    private var linePaint = Paint()

    private var scaleFactor: Float = 1f
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1
    private var isFrontCamera: Boolean = false
    private var requiredPoints: List<Int>? = null

    // Minimum presence threshold to consider a landmark "visible"
    private val PRESENCE_THRESHOLD = 0.25f
    private val VISIBILITY_THRESHOLD = 0.6f

    // 1. Define sets of indices for Left and Right sides of the body
    // Odd numbers are usually Left, Even numbers are usually Right in MediaPipe
    private val LEFT_SIDE_INDICES = setOf(11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31)
    private val RIGHT_SIDE_INDICES = setOf(12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32)

    // 2. Depth threshold to determine if a turn has occurred (adjust sensitivity here)
    // 0.2 is a common baseline. Lower (0.1) makes it more sensitive, Higher (0.3) requires a deeper turn.
    private val Z_DEPTH_THRESHOLD = 0.2f

    init {
        initPaints()
    }

    fun clear() {
        results = null
        invalidate()
    }

    private fun initPaints() {
        linePaint = Paint().apply {
            color = ContextCompat.getColor(context!!, R.color.color_f0f0f0)
            strokeWidth = LANDMARK_STROKE_WIDTH
            style = Paint.Style.STROKE
            isAntiAlias = true
            strokeCap = Paint.Cap.SQUARE

            pathEffect = android.graphics.DashPathEffect(
                floatArrayOf(16f, 16f),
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

    override fun draw(canvas: Canvas) {
        super.draw(canvas)

        results?.let { poseLandmarkerResult ->
            if (poseLandmarkerResult.landmarks().isNotEmpty()) {
                val landmarks = poseLandmarkerResult.landmarks()[0]

                // 3. Calculate Orientation
                // Get Z values (Negative is closer to camera, Positive is further)
                val leftShoulderZ = landmarks[11].z()
                val rightShoulderZ = landmarks[12].z()
                val zDifference = leftShoulderZ - rightShoulderZ

                // Determine which indices to hide based on rotation
                val excludedIndices = when {
                    // Left shoulder is much further away (z is higher) -> User turned Left away -> Hide Left
                    zDifference > Z_DEPTH_THRESHOLD -> LEFT_SIDE_INDICES

                    // Right shoulder is much further away (z is higher) -> User turned Right away -> Hide Right
                    zDifference < -Z_DEPTH_THRESHOLD -> RIGHT_SIDE_INDICES

                    // Facing front/back (difference is small) -> Show everything
                    else -> emptySet()
                }

                canvas.save()
                canvas.scale(-1f, 1f, canvas.width / 2f, canvas.height / 2f)

                // If requiredPoints provided -> draw only visible points from that ordered list
                requiredPoints?.let { req ->
                    val visibleOrdered = req.filter { idx ->
                        // 4. Check exclusion list here
                        val isVisible = !excludedIndices.contains(idx)
                        val isPresent = idx < landmarks.size && landmarks[idx].presence()
                            .orElse(0.0f) >= PRESENCE_THRESHOLD
                        isVisible && isPresent
                    }

                    if (visibleOrdered.size >= 2) {
                        for (i in 0 until visibleOrdered.size - 1) {
                            val startIdx = visibleOrdered[i]
                            val endIdx = visibleOrdered[i + 1]

                            // IMPORTANT: In a specific point list, if we skipped a middle point due to hiding,
                            // visibleOrdered might connect Shoulder directly to Hand (skipping elbow).
                            // If you want to break the line completely if the middle part is hidden,
                            // you rely on the filter above.

                            // However, simply filtering the list connects the remaining dots.
                            if (excludedIndices.contains(startIdx) || excludedIndices.contains(
                                    endIdx
                                )
                            ) {
                                // Do not draw this segment
                            } else {
                                val startX = landmarks[startIdx].x() * imageWidth * scaleFactor
                                val startY = landmarks[startIdx].y() * imageHeight * scaleFactor
                                val endX = landmarks[endIdx].x() * imageWidth * scaleFactor
                                val endY = landmarks[endIdx].y() * imageHeight * scaleFactor

                                canvas.drawLine(startX, startY, endX, endY, linePaint)
                                drawLandmarkPoint(canvas, startX, startY, startIdx)
                                drawLandmarkPoint(canvas, endX, endY, endIdx)

                            }
                        }
                    } else if (visibleOrdered.size == 1) {
                        val idx = visibleOrdered[0]
                        if (!excludedIndices.contains(idx)) {
                            val x = landmarks[idx].x() * imageWidth * scaleFactor
                            val y = landmarks[idx].y() * imageHeight * scaleFactor
                            drawLandmarkPoint(canvas, x, y, idx)

                        }
                    }
                } ?: run {
                    // Fallback: draw full skeleton
                    PoseLandmarker.POSE_LANDMARKS.forEach { connection ->
                        val startIdx = connection?.start() ?: return@forEach
                        val endIdx = connection.end()

                        if (isLandmarkExcluded(startIdx) || isLandmarkExcluded(endIdx)) return@forEach
                        if (startIdx >= landmarks.size || endIdx >= landmarks.size) return@forEach

                        // 5. Apply the rotation exclusion here as well
                        if (excludedIndices.contains(startIdx) || excludedIndices.contains(endIdx)) return@forEach

                        val startPresence = landmarks[startIdx].presence().orElse(0.0f)
                        val endPresence = landmarks[endIdx].presence().orElse(0.0f)
                        val startVisibility = landmarks[startIdx].visibility().orElse(0.0f)
                        val endVisibility = landmarks[endIdx].visibility().orElse(0.0f)

                        if (startPresence >= PRESENCE_THRESHOLD && endPresence >= PRESENCE_THRESHOLD) {
                            val startX = landmarks[startIdx].x() * imageWidth * scaleFactor
                            val startY = landmarks[startIdx].y() * imageHeight * scaleFactor
                            val endX = landmarks[endIdx].x() * imageWidth * scaleFactor
                            val endY = landmarks[endIdx].y() * imageHeight * scaleFactor

                            if (startVisibility >= VISIBILITY_THRESHOLD && endVisibility >= VISIBILITY_THRESHOLD) {
                                canvas.drawLine(startX, startY, endX, endY, linePaint)
                                drawLandmarkPoint(canvas, startX, startY, startIdx)
                                drawLandmarkPoint(canvas, endX, endY, endIdx)
                            }
                        }
                    }
                }

                canvas.restore()
            }
        }
    }

    private fun isLandmarkExcluded(index: Int): Boolean {
        return index in 0..10
    }

    private fun isInsideViewport(x: Float, y: Float): Boolean {
        return x >= 0f &&
                y >= 0f &&
                x <= imageWidth * scaleFactor &&
                y <= imageHeight * scaleFactor
    }

    fun setResults(
        poseLandmarkerResults: PoseLandmarkerResult,
        imageHeight: Int,
        imageWidth: Int,
        runningMode: RunningMode = RunningMode.IMAGE,
        isFrontCamera: Boolean,
        requiredLandmarkIndices: List<Int>? = null
    ) {
        results = poseLandmarkerResults
        this.imageHeight = imageHeight
        this.imageWidth = imageWidth
        this.isFrontCamera = isFrontCamera

        // Save required points (optional)
        this.requiredPoints = requiredLandmarkIndices

        scaleFactor = when (runningMode) {
            RunningMode.IMAGE,
            RunningMode.VIDEO -> min(width * 1f / imageWidth, height * 1f / imageHeight)

            RunningMode.LIVE_STREAM -> max(width * 1f / imageWidth, height * 1f / imageHeight)
        }

        invalidate()
    }

    fun setRequiredLandmarkIndices(indices: List<Int>?) {
        requiredPoints = indices
    }

    companion object {
        private const val LANDMARK_STROKE_WIDTH = 7F
    }

    private fun drawLandmarkPoint(canvas: Canvas, x: Float, y: Float, index: Int) {
        val isSmall = SMALL_LANDMARKS.contains(index)

        val outerRadius = if (isSmall) 4f else 18f
        val innerRadius = if (isSmall) 2f else 16f

        // White border
        canvas.drawCircle(x, y, outerRadius, pointBorderPaint)

        // Purple fill
        canvas.drawCircle(x, y, innerRadius, pointPaint)
    }


    // Small landmarks (fingers & toes) to avoid overlap
    private val SMALL_LANDMARKS = setOf(
        // Left arm
        17, 19, 21,
        // Right arm
        18, 20, 22,
    )


}

