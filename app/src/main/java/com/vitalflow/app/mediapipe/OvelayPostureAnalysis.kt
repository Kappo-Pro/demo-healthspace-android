package com.vitalflow.app.mediapipe // Ensure this package name matches your project structure

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import android.graphics.DashPathEffect
import android.util.TypedValue

// Enum remains the same
enum class BodyLineSide {
    LEFT, RIGHT
}

class OvelayPostureAnalysis(context: Context?, attrs: AttributeSet?) : View(context, attrs) {

    // Landmark/Pose related variables
    private var results: PoseLandmarkerResult? = null
    private var scaleFactor: Float = 1f
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1
    var bodyLineSide: BodyLineSide = BodyLineSide.RIGHT
        private set

    private var isFrontCamera: Boolean = true

    private val LEFT_SIDE_INDICES = setOf(11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31)
    private val RIGHT_SIDE_INDICES = setOf(12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32)


    // --- Paints ---
    private var pointPaint = Paint()
    private var linePaint = Paint()
    private var pointBorderPaint = Paint()

    private var gridPaint = Paint()
    private var horizontalBodyLinePaint = Paint()
    private var verticalBodyLinePaint = Paint()

    // --- NEW: Paint for the shoulder center line ---
    private var shoulderCenterLinePaint = Paint()

    // Bitmap Cache for the Grid
    private var gridBitmapCache: Bitmap? = null
    private var currentOrientation: String? = null

    private var isFullBodyValid: Boolean = false

    // anti-flicker
    private var validFrameCount = 0
    private val REQUIRED_STABLE_FRAMES = 3


    // inside the class
    private val density by lazy { resources.displayMetrics.density }

    private fun dpToPx(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        )
    }

    init {
        initPaints()
    }

    fun setBodyLineSide(side: BodyLineSide) {
        if (bodyLineSide != side) {
            bodyLineSide = side
            invalidate()
        }
    }

    fun setIsFrontCamera(isFront: Boolean) {
        if (this.isFrontCamera != isFront) {
            this.isFrontCamera = isFront
            // invalidate() // Usually not needed here, setResults will trigger it
        }
    }


    fun clear() {
        results = null
        invalidate()
    }

    private fun initPaints() {
        // base stroke widths (use dp -> px)
        val landmarkStroke = dpToPx(4f) // adjust as desired
        val bodyLineStroke = dpToPx(3f)
        val gridStroke = dpToPx(1f)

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

        // Grid lines (solid)
        gridPaint.color = ContextCompat.getColor(context!!, R.color.color_5E3336)
        gridPaint.strokeWidth = gridStroke
        gridPaint.style = Paint.Style.STROKE
        gridPaint.isAntiAlias = true

        // Horizontal body alignment lines - make dotted
        horizontalBodyLinePaint.color = Color.GREEN
        horizontalBodyLinePaint.strokeWidth = bodyLineStroke
        horizontalBodyLinePaint.style = Paint.Style.STROKE
        horizontalBodyLinePaint.isAntiAlias = true
        horizontalBodyLinePaint.strokeCap = Paint.Cap.ROUND
        horizontalBodyLinePaint.pathEffect = DashPathEffect(
            floatArrayOf(dpToPx(6f), dpToPx(6f)), // on, off
            0f
        )

        // Vertical body line - make dotted
        verticalBodyLinePaint.color = Color.RED
        verticalBodyLinePaint.strokeWidth = bodyLineStroke
        verticalBodyLinePaint.style = Paint.Style.STROKE
        verticalBodyLinePaint.isAntiAlias = true
        verticalBodyLinePaint.strokeCap = Paint.Cap.ROUND
        verticalBodyLinePaint.pathEffect = DashPathEffect(
            floatArrayOf(dpToPx(6f), dpToPx(6f)),
            0f
        )

        // Shoulder center line - dotted but narrower pattern
        shoulderCenterLinePaint.color = Color.BLUE
        shoulderCenterLinePaint.strokeWidth = bodyLineStroke
        shoulderCenterLinePaint.style = Paint.Style.STROKE
        shoulderCenterLinePaint.isAntiAlias = true
        shoulderCenterLinePaint.strokeCap = Paint.Cap.ROUND
        shoulderCenterLinePaint.pathEffect = DashPathEffect(
            floatArrayOf(dpToPx(4f), dpToPx(8f)),
            0f
        )
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        createOrUpdateGridCache(w, h)
    }

    private fun createOrUpdateGridCache(w: Int, h: Int) {
        // ... cache creation remains the same ...
        if (w <= 0 || h <= 0) {
            gridBitmapCache?.recycle()
            gridBitmapCache = null
            return
        }
        gridBitmapCache?.recycle()
        gridBitmapCache = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cacheCanvas = Canvas(gridBitmapCache!!)
        cacheCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        val viewWidth = w.toFloat()
        val viewHeight = h.toFloat()
        if (DESIRED_HORIZONTAL_SQUARES > 0) {
            val actualSquareSize = viewWidth / DESIRED_HORIZONTAL_SQUARES
            gridPaint.color = ContextCompat.getColor(context!!, R.color.color_5E3336)
            for (i in 0..DESIRED_HORIZONTAL_SQUARES) {
                val x = i * actualSquareSize
                val clampedX = min(x, viewWidth)
                cacheCanvas.drawLine(clampedX, 0f, clampedX, viewHeight, gridPaint)
            }
            var y = 0f
            var lastYdrawn = -1f
            while (y < viewHeight) {
                cacheCanvas.drawLine(0f, y, viewWidth, y, gridPaint)
                lastYdrawn = y
                if (actualSquareSize <= 0) break
                y += actualSquareSize
            }
            val bottomThreshold = GRID_LINE_STROKE_WIDTH / 2.0f
            if (viewHeight > 0 && (viewHeight - lastYdrawn > bottomThreshold)) {
                cacheCanvas.drawLine(0f, viewHeight, viewWidth, viewHeight, gridPaint)
            }
        }
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        val excludedIndices: Set<Int> = when (currentOrientation) {
            "left" -> RIGHT_SIDE_INDICES   // user facing left → right side is hidden
            "right" -> LEFT_SIDE_INDICES   // user facing right → left side is hidden
            "front", "back" -> emptySet()
            else -> setOf(0) // or emptySet(), or return
        }

        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()

        // --- 1. Draw the Cached Grid ---
        gridBitmapCache?.let {
            if (!it.isRecycled) {
                canvas.drawBitmap(it, 0f, 0f, null)
            }
        }


        // --- 2. Draw Dynamic Elements (Body Lines, Landmarks) ---
        results?.let { poseLandmarkerResult ->

            // 🚨 If full body is not valid, do not draw skeleton or posture lines
            if (!isFullBodyValid) {
                return@let
            }
            // Ensure dynamic paints have the correct colors for this draw pass
            horizontalBodyLinePaint.color = Color.GREEN
            verticalBodyLinePaint.color = Color.RED
            shoulderCenterLinePaint.color = Color.BLUE
//            linePaint.color = ContextCompat.getColor(context!!, R.color.color_e9d7fe)
//            pointPaint.color = Color.YELLOW

            if (poseLandmarkerResult.landmarks().isNotEmpty()) {
                val landmarks = poseLandmarkerResult.landmarks().get(0)

//                if (isFrontCamera) {
//                canvas.scale(-1f, 1f, canvas.width / 2f, canvas.height / 2f)
//                 }

                val orientation = this.currentOrientation

                // --- Corrected Logic for Vertical Red Line ---
                val verticalLineLandmark = when (orientation) {
                    "left" -> landmarks.getOrNull(LEFT_EAR_INDEX)
                    "right" -> landmarks.getOrNull(RIGHT_EAR_INDEX)
                    "front", "back" -> landmarks.getOrNull(NOSE_INDEX)
                    else -> null // For "unknown" or other states
                }

                if (areLandmarksVisible(verticalLineLandmark)) {
                    // Use !! because areLandmarksVisible ensures it's not null
                    val landmarkX = verticalLineLandmark!!.x() * imageWidth * scaleFactor
                    canvas.drawLine(landmarkX, 0f, landmarkX, viewHeight, verticalBodyLinePaint)
                }
                // --- End of Vertical Red Line Logic ---

                // --- Draw Vertical Shoulder Center Line (Blue) ---
                val leftShoulderLandmark = landmarks.getOrNull(LEFT_SHOULDER_INDEX)
                val rightShoulderLandmark = landmarks.getOrNull(RIGHT_SHOULDER_INDEX)

                if (orientation != null && (orientation.equals(
                        "front",
                        ignoreCase = true
                    ) || orientation.equals("back", ignoreCase = true))
                ) {

                    // Check if *both* shoulders are visible
                    if (areLandmarksVisible(leftShoulderLandmark, rightShoulderLandmark)) {
                        // Calculate the midpoint X between shoulders
                        val midShoulderXNormalized =
                            (leftShoulderLandmark!!.x() + rightShoulderLandmark!!.x()) / 2f
                        // Scale to view coordinates
                        val midShoulderX = midShoulderXNormalized * imageWidth * scaleFactor
                        // Draw the blue line
                        canvas.drawLine(
                            midShoulderX,
                            0f,
                            midShoulderX,
                            viewHeight,
                            shoulderCenterLinePaint
                        )
                    }

                    // New Logic: Draw horizontal lines for front/back view
                    /* if (orientation.equals("front", ignoreCase = true) || orientation.equals("back", ignoreCase = true)) {
                        OvelayPostureAnalysis.HORIZONTAL_LINE_PAIRS.forEach { pair ->
                            val leftLandmark = landmarks.getOrNull(pair.first)
                            val rightLandmark = landmarks.getOrNull(pair.second)
                            if (areLandmarksVisible(leftLandmark, rightLandmark)) {
                                val leftX = leftLandmark!!.x() * imageWidth * scaleFactor
                                val leftY = leftLandmark.y() * imageHeight * scaleFactor
                                val rightX = rightLandmark!!.x() * imageWidth * scaleFactor
                                val rightY = rightLandmark.y() * imageHeight * scaleFactor
                                // Draw a single horizontal line connecting the two landmarks
                                canvas.drawLine(leftX, leftY, rightX, rightY, horizontalBodyLinePaint)
                            }
                        }
                    }*/
                }


                // --- Corrected Logic for Side Views ---
                // If the user is facing to the side, we draw a single horizontal line
                // for the visible side of the body.
                /*val horizontalLineIndices = when (orientation) {
                    "left" -> LEFT_SIDE_HORIZONTAL_INDICES
                    "right" -> RIGHT_SIDE_HORIZONTAL_INDICES
                    else -> null // No horizontal lines for front/back or unknown
                }
                horizontalLineIndices?.forEach { index ->
                    val landmark = landmarks.getOrNull(index)
                    if (areLandmarksVisible(landmark)) {
                        val landmarkY = landmark!!.y() * imageHeight * scaleFactor
                        canvas.drawLine(0f, landmarkY, viewWidth, landmarkY, horizontalBodyLinePaint)
                    }
                }*/


//                // --- Draw Pose Skeleton ---
//                PoseLandmarker.POSE_LANDMARKS.forEach { connection ->
//                    val startLandmarkIndex = connection?.start() ?: return@forEach
//                    val endLandmarkIndex = connection.end()
//                    val startLandmark = landmarks.getOrNull(startLandmarkIndex)
//                    val endLandmark = landmarks.getOrNull(endLandmarkIndex)
//
//                    if (!isLandmarkExcluded(startLandmarkIndex) && !isLandmarkExcluded(endLandmarkIndex)
//                        && areLandmarksVisible(startLandmark, endLandmark))
//                    {
//                        val startX = startLandmark!!.x() * imageWidth * scaleFactor
//                        val startY = startLandmark.y() * imageHeight * scaleFactor
//                        val endX = endLandmark!!.x() * imageWidth * scaleFactor
//                        val endY = endLandmark.y() * imageHeight * scaleFactor
//
//                        canvas.drawLine(startX, startY, endX, endY, linePaint)
//                        drawLandmarkPoint(canvas, startX, startY)
//                        drawLandmarkPoint(canvas, endX, endY)
//                    }
//                }

                // --- Draw Pose Skeleton (Front = full, Side = only one side) ---
                PoseLandmarker.POSE_LANDMARKS.forEach { connection ->
                    val startLandmarkIndex = connection?.start() ?: return@forEach
                    val endLandmarkIndex = connection.end()

                    // Skip face etc
                    if (isLandmarkExcluded(startLandmarkIndex) || isLandmarkExcluded(
                            endLandmarkIndex
                        )
                    ) return@forEach

                    // Skip hidden side
                    if (excludedIndices.contains(startLandmarkIndex) || excludedIndices.contains(
                            endLandmarkIndex
                        )
                    ) return@forEach

                    val startLandmark = landmarks.getOrNull(startLandmarkIndex)
                    val endLandmark = landmarks.getOrNull(endLandmarkIndex)

                    if (!areLandmarksVisible(startLandmark, endLandmark)) return@forEach

                    val startX = startLandmark!!.x() * imageWidth * scaleFactor
                    val startY = startLandmark.y() * imageHeight * scaleFactor
                    val endX = endLandmark!!.x() * imageWidth * scaleFactor
                    val endY = endLandmark.y() * imageHeight * scaleFactor

                    canvas.drawLine(startX, startY, endX, endY, linePaint)
                    drawLandmarkPoint(canvas, startX, startY, startLandmarkIndex)
                    drawLandmarkPoint(canvas, endX, endY, endLandmarkIndex)
                }
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        gridBitmapCache?.recycle()
        gridBitmapCache = null
    }

    // areLandmarksVisible function remains the same
    private fun areLandmarksVisible(
        vararg landmarks: NormalizedLandmark?,
        minVisibility: Float = 0.1f
    ): Boolean {
        // If any landmark in the vararg list is null, return false immediately
        if (landmarks.any { it == null }) {
            return false
        }
        // If none are null, check visibility. Use filterNotNull although we know none are null now.
        // The !! assertion is safe here because of the null check above.
        return landmarks.all { (it!!.visibility().orElse(0f)) > minVisibility }
    }


    // isLandmarkExcluded remains the same
    private fun isLandmarkExcluded(index: Int): Boolean {
        return index in 1..10 // Excludes face landmarks except nose(0), ears(7,8)
    }

    // setResults remains the same - added shoulder paint color setting for consistency
//    fun setResults(
//        poseLandmarkerResults: PoseLandmarkerResult,
//        imageHeight: Int,
//        imageWidth: Int,
//        runningMode: RunningMode = RunningMode.IMAGE
//    ) {
//        results = poseLandmarkerResults
//        this.imageHeight = imageHeight
//        this.imageWidth = imageWidth
//
//        // Ensure dynamic paints are set correctly when results change
//        horizontalBodyLinePaint.color = Color.GREEN
//        verticalBodyLinePaint.color = Color.RED
//        shoulderCenterLinePaint.color = Color.BLUE // Ensure blue color here too
//
//        scaleFactor = when (runningMode) {
//            RunningMode.IMAGE,
//            RunningMode.VIDEO -> min(width * 1f / imageWidth, height * 1f / imageHeight)
//            RunningMode.LIVE_STREAM -> max(width * 1f / imageWidth, height * 1f / imageHeight)
//        }
//        invalidate() // Request redraw
//    }

    fun setResults(
        poseLandmarkerResults: PoseLandmarkerResult,
        imageHeight: Int,
        imageWidth: Int,
        runningMode: RunningMode = RunningMode.IMAGE
    ) {
        results = poseLandmarkerResults
        this.imageHeight = imageHeight
        this.imageWidth = imageWidth

        scaleFactor = when (runningMode) {
            RunningMode.IMAGE,
            RunningMode.VIDEO -> min(width * 1f / imageWidth, height * 1f / imageHeight)

            RunningMode.LIVE_STREAM -> max(width * 1f / imageWidth, height * 1f / imageHeight)
        }

        // -------------------------------
        // ✅ FULL BODY VALIDATION
        // -------------------------------
        var validNow = false

        if (poseLandmarkerResults.landmarks().isNotEmpty()) {
            val landmarks = poseLandmarkerResults.landmarks()[0]

            validNow = BodyVisibilityValidator.isBodyVisibleAndNotBlocked(
                landmarks = landmarks,
                expectedView = currentOrientation
            )
        }

        // ---- stability filter ----
        if (validNow) {
            validFrameCount++
        } else {
            validFrameCount = 0
        }

        isFullBodyValid = validFrameCount >= REQUIRED_STABLE_FRAMES

        invalidate()
    }


    // determineUserOrientation function remains the same
    /*fun determineUserOrientation(
        landmarks: List<NormalizedLandmark>,
        mirror: Boolean = false // Keep the parameter, even if mirroring logic is commented out
    ): String {
        val leftEar = landmarks.getOrNull(LEFT_EAR_INDEX)
        val rightEar = landmarks.getOrNull(RIGHT_EAR_INDEX)
        val nose = landmarks.getOrNull(NOSE_INDEX)

        // Check visibility before accessing coordinates
        if (!areLandmarksVisible(leftEar, rightEar, nose)) {
            // Consider returning a distinct state like "indeterminate" or "occluded"
            return "back" // Or "unknown" might be better if ears/nose aren't visible
        }

        // Safe to use !! because areLandmarksVisible checked for nulls
        val leftEarX = leftEar!!.x()
        val rightEarX = rightEar!!.x()
        val noseX = nose!!.x()

        // Simple Front Check: Nose roughly centered. Adjust multiplier for tolerance.
        val centerToleranceFactor = 1.3f // How much closer can nose be to one ear than the other
        if (abs(noseX - leftEarX) < abs(noseX - rightEarX) * centerToleranceFactor &&
            abs(noseX - rightEarX) < abs(noseX - leftEarX) * centerToleranceFactor) {
            return "front"
        }

        // Side Check: Which ear is closer to the nose?
        // Corrected logic based on user perspective (not camera perspective initially)
        val rawOrientation = if (abs(noseX - leftEarX) < abs(rightEarX - noseX)) {
            // Nose is closer to LEFT ear landmark.
            // If NOT mirrored: user is looking towards the RIGHT side of the frame.
            // If mirrored: user is looking towards the LEFT side of the frame.
            "right" // User is facing roughly right relative to the camera's view
        } else {
            // Nose is closer to RIGHT ear landmark.
            // If NOT mirrored: user is looking towards the LEFT side of the frame.
            // If mirrored: user is looking towards the RIGHT side of the frame.
            "left" // User is facing roughly left relative to the camera's view
        }

        // Mirroring logic (currently commented out in original code)
        *//* return if (mirror) {
              when (rawOrientation) {
                  "left" -> "right"
                  "right" -> "left"
                  else -> rawOrientation // "front" or "back"
              }
          } else {
              rawOrientation
          }*//*
        // Return the raw orientation based on landmark positions
        userOrientation = rawOrientation
        return rawOrientation
    }*/

    fun determineUserOrientation(
        landmarks: List<NormalizedLandmark>,
        mirror: Boolean = false // Keep parameter, make sure it's passed correctly
    ): String {
        val leftEar = landmarks.getOrNull(LEFT_EAR_INDEX)
        val rightEar = landmarks.getOrNull(RIGHT_EAR_INDEX)
        val nose = landmarks.getOrNull(NOSE_INDEX)
        val leftShoulder = landmarks.getOrNull(LEFT_SHOULDER_INDEX)
        val rightShoulder = landmarks.getOrNull(RIGHT_SHOULDER_INDEX)

        // Check visibility of key landmarks
        val earsVisible = areLandmarksVisible(leftEar, rightEar)
        val noseVisible = areLandmarksVisible(nose)
        // Check shoulder visibility individually and together
        val leftShoulderVisible = areLandmarksVisible(leftShoulder)
        val rightShoulderVisible = areLandmarksVisible(rightShoulder)
        val bothShouldersVisible =
            leftShoulderVisible && rightShoulderVisible // Simplified from areLandmarksVisible(leftShoulder, rightShoulder) for clarity

        // --- Back Check ---
        // A strong indicator for back view: Shoulders visible, but face (nose/ears) not.
        if ((leftShoulderVisible || rightShoulderVisible) && !noseVisible && !earsVisible) {
            Log.d("OrientationDebug", "Detected: Back (Shoulders visible, face not)")
            return "back"
        }

        // --- Occlusion/Indeterminate Check ---
        // If critical face landmarks are missing, we can't be sure.
        if (!earsVisible || !noseVisible) {
            Log.d("OrientationDebug", "Detected: Unknown (Essential face landmarks occluded)")
            return "unknown" // Return a distinct state for occlusion
        }

        // --- Front/Side Check (Proceed only if ears and nose are visible) ---
        // Safe to use !! because visibility is checked above
        val leftEarX = leftEar!!.x()
        val rightEarX = rightEar!!.x()
        val noseX = nose!!.x()

        // --- Front Check ---
        // Use the centered nose logic, but add shoulder visibility as a strong hint.
        val centerToleranceFactor = 1.3f // Adjust as needed
        val isNoseCentered =
            abs(noseX - leftEarX) < abs(noseX - rightEarX) * centerToleranceFactor &&
                    abs(noseX - rightEarX) < abs(noseX - leftEarX) * centerToleranceFactor

        if (isNoseCentered && bothShouldersVisible) {
            // Nose centered AND both shoulders visible is a strong indicator for "front"
            Log.d("OrientationDebug", "Detected: Front (Nose centered, both shoulders visible)")
            return "front"
        }
        // Optional: Consider a less strict front check if needed, but might conflict with side views
        // else if (isNoseCentered) {
        //     Log.d("OrientationDebug", "Detected: Front (Nose centered, shoulder visibility ambiguous)")
        //     return "front" // Less confident front view
        // }


        // --- Side Check ---
        // Determine raw orientation based on which ear is closer to the nose in the frame
        var rawOrientation = if (abs(noseX - leftEarX) < abs(rightEarX - noseX)) {
            "right" // Nose closer to LEFT ear landmark -> looking towards RIGHT of frame
        } else {
            "left" // Nose closer to RIGHT ear landmark -> looking towards LEFT of frame
        }
        Log.d(
            "OrientationDebug",
            "Raw Side Check: $rawOrientation (Nose closer to ${if (rawOrientation == "right") "Left" else "Right"} Ear Landmark)"
        )


        // --- Apply Mirroring ---
        // This is CRUCIAL for front camera to get user's perspective
        var finalOrientation = if (mirror) {
            when (rawOrientation) {
                "left" -> "right" // Mirrored: Left side of frame corresponds to user's right
                "right" -> "left"  // Mirrored: Right side of frame corresponds to user's left
                else -> rawOrientation // Should not happen here
            }
        } else {
            rawOrientation // For back camera, raw orientation is user's orientation
        }
        Log.d("OrientationDebug", "After Mirroring ($mirror): $finalOrientation")


        // --- Refine Side View with Shoulder Visibility (Optional but Recommended) ---
        // If only one shoulder is visible, it reinforces the side view classification.
        if (finalOrientation == "left" && !leftShoulderVisible && rightShoulderVisible) {
            Log.d("OrientationDebug", "Confidence Boost: Left (Right shoulder visible, Left not)")
            // Confidence high for "left"
        } else if (finalOrientation == "right" && leftShoulderVisible && !rightShoulderVisible) {
            Log.d("OrientationDebug", "Confidence Boost: Right (Left shoulder visible, Right not)")
            // Confidence high for "right"
        } else if ((finalOrientation == "left" || finalOrientation == "right") && !leftShoulderVisible && !rightShoulderVisible) {
            Log.d(
                "OrientationDebug",
                "Warning: Side view ($finalOrientation) but no shoulders visible?"
            )
            // Side view detected, but shoulders occluded? Could be less reliable.
        } else if ((finalOrientation == "left" || finalOrientation == "right") && bothShouldersVisible) {
            Log.d(
                "OrientationDebug",
                "Warning: Side view ($finalOrientation) but BOTH shoulders visible? (Could be turning or slight angle)"
            )
            // Both shoulders visible might indicate the user is not fully turned side-on.
        }


        return finalOrientation
    }

    fun setCurrentOrientation(orientation: String?) {
        if (this.currentOrientation != orientation) {
            this.currentOrientation = orientation
            // Invalidate might be needed if setResults isn't called every frame
            // invalidate()
            Log.d("OverlayState", "Orientation set to: $currentOrientation")
        }
    }

    // Companion object remains the same
    companion object {
        private const val LANDMARK_STROKE_WIDTH = 7F
        private const val GRID_LINE_STROKE_WIDTH = 2F
        private const val BODY_LINE_STROKE_WIDTH = 5F
        private const val DESIRED_HORIZONTAL_SQUARES = 8

        // Landmark Indices
        private const val NOSE_INDEX = 0
        private const val LEFT_EAR_INDEX = 7
        private const val RIGHT_EAR_INDEX = 8
        private const val LEFT_SHOULDER_INDEX = 11
        private const val RIGHT_SHOULDER_INDEX = 12
        private const val LEFT_ELBOW_INDEX = 13
        private const val RIGHT_ELBOW_INDEX = 14
        private const val LEFT_HIP_INDEX = 23
        private const val RIGHT_HIP_INDEX = 24
        private const val LEFT_KNEE_INDEX = 25
        private const val RIGHT_KNEE_INDEX = 26
        private const val LEFT_ANKLE_INDEX = 27
        private const val RIGHT_ANKLE_INDEX = 28

        // Landmark Groups for Horizontal Lines
        val LEFT_SIDE_HORIZONTAL_INDICES = listOf(
            LEFT_EAR_INDEX, LEFT_SHOULDER_INDEX, LEFT_ELBOW_INDEX,
            LEFT_HIP_INDEX, LEFT_KNEE_INDEX
        )
        val RIGHT_SIDE_HORIZONTAL_INDICES = listOf(
            RIGHT_EAR_INDEX, RIGHT_SHOULDER_INDEX, RIGHT_ELBOW_INDEX,
            RIGHT_HIP_INDEX, RIGHT_KNEE_INDEX
        )

        val HORIZONTAL_LINE_PAIRS = listOf(
            Pair(LEFT_EAR_INDEX, RIGHT_EAR_INDEX),
            Pair(LEFT_SHOULDER_INDEX, RIGHT_SHOULDER_INDEX),
            Pair(LEFT_ELBOW_INDEX, RIGHT_ELBOW_INDEX),
            //  Pair(LEFT_WRIST_INDEX, RIGHT_WRIST_INDEX), // Include wrists if desired
            Pair(LEFT_HIP_INDEX, RIGHT_HIP_INDEX),
            Pair(LEFT_KNEE_INDEX, RIGHT_KNEE_INDEX),
            Pair(LEFT_ANKLE_INDEX, RIGHT_ANKLE_INDEX) // Include ankles if desired
        )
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
        // Left fingers
        17, 19, 21,
        // Right fingers
        18, 20, 22
    )

}
