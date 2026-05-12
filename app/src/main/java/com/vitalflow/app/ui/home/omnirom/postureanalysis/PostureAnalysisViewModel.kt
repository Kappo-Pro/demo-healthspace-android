package com.vitalflow.app.ui.home.omnirom.postureanalysis

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.media.MediaPlayer
import android.util.Base64
import android.util.Log
import androidx.camera.view.PreviewView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.PostureAnalysisCreateSessionBeam
import com.vitalflow.app.data.model.response.PostureAnalyticsResponse
import com.vitalflow.app.data.repository.OmniRomRepository
import com.vitalflow.app.data.repository.STRRepository
import com.vitalflow.app.mediapipe.OvelayPostureAnalysis
import com.vitalflow.app.mediapipe.PoseLandmarkerHelper
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.LEFT
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.math.acos
import kotlin.math.sqrt
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.vitalflow.app.data.model.beam.PostureAnaylsisResultsBeam
import com.vitalflow.app.data.model.response.PostureAnalysisCreateSessionResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.utils.Constants.BACK
import com.vitalflow.app.utils.Constants.LEFT_ANKLE_POINT
import com.vitalflow.app.utils.Constants.LEFT_EAR_POINT
import com.vitalflow.app.utils.Constants.LEFT_ELBOW_POINT
import com.vitalflow.app.utils.Constants.LEFT_HIP_POINT
import com.vitalflow.app.utils.Constants.LEFT_KNEE_POINT
import com.vitalflow.app.utils.Constants.LEFT_SHOULDER_POINT
import com.vitalflow.app.utils.Constants.NOSE_POINT
import com.vitalflow.app.utils.Constants.RIGHT
import com.vitalflow.app.utils.Constants.RIGHT_ANKLE_POINT
import com.vitalflow.app.utils.Constants.RIGHT_EAR_POINT
import com.vitalflow.app.utils.Constants.RIGHT_ELBOW_POINT
import com.vitalflow.app.utils.Constants.RIGHT_HIP_POINT
import com.vitalflow.app.utils.Constants.RIGHT_KNEE_POINT
import com.vitalflow.app.utils.Constants.RIGHT_SHOULDER_POINT
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.*
@HiltViewModel
class PostureAnalysisViewModel  @Inject constructor(
    private val application: Application,
    private val repository: OmniRomRepository,
    private val strRepository:STRRepository
) : BaseViewModel() {

    private var _delegate: Int = PoseLandmarkerHelper.DELEGATE_CPU

    private var _minPoseDetectionConfidence: Float =
        PoseLandmarkerHelper.DEFAULT_POSE_DETECTION_CONFIDENCE

    private var _minPoseTrackingConfidence: Float = PoseLandmarkerHelper
        .DEFAULT_POSE_TRACKING_CONFIDENCE

    private var _minPosePresenceConfidence: Float = PoseLandmarkerHelper
        .DEFAULT_POSE_PRESENCE_CONFIDENCE

    val currentDelegate: Int get() = _delegate

    val currentMinPoseDetectionConfidence: Float
        get() =
            _minPoseDetectionConfidence
    val currentMinPoseTrackingConfidence: Float
        get() =
            _minPoseTrackingConfidence
    val currentMinPosePresenceConfidence: Float
        get() =
            _minPosePresenceConfidence

  private  val _title = MutableLiveData<String?>()
    val title: LiveData<String?> = _title

    val _shouldOpenMediaPipe = MutableLiveData(false)
    val shouldOpenMediaPipe: LiveData<Boolean> get() = _shouldOpenMediaPipe

    val _isTimerCompleted = MutableLiveData<Boolean?>(false)
    val isTimerCompleted: LiveData<Boolean?> = _isTimerCompleted

    private val _videoUrl = MutableLiveData<String?>(null)
    val videoUrl: LiveData<String?> = _videoUrl

    var userResponse = SelectedUserDetails()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    var postureAnalytisData = mutableListOf<PostureAnalyticsResponse.PostureData?>()
    var selectedPostureAnalyticsData: PostureAnalyticsResponse.PostureData? = null

    val postureAnalyticsCOmpletedIdList = mutableListOf<Int?>()
    var patientResultBeam = PostureAnaylsisResultsBeam()
    var analyticsSession : PostureAnalysisCreateSessionResponse ?=null

    val _sessionCompleted = MutableLiveData(false)
    val sessionCompleted: LiveData<Boolean> get() = _sessionCompleted

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    val noNetworkConnection = MutableLiveData(false)


    private val _isFrontCam = MutableLiveData<Boolean>(null)
    val isFrontCam: LiveData<Boolean> get() = _isFrontCam


    // Below are related to the timer on OmniROM Fragment

    private val _timerSeconds = MutableLiveData("0")
    val timerSeconds: LiveData<String> get() = _timerSeconds
    var timeRemaining: Long = 0
    private val _timerSecondsRequired = MutableLiveData<Long?>()
    var isTimerRunning: Boolean = false
    var isLoadingNext = false
    var isDataSaving = false

    init {
        viewModelScope.launch {
            launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                    val userDetails =
                        Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                    userResponse = userDetails
                    createPostureAnalysisSessions()
                }
            }
            launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                    val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                    userResponse = userDetails
                    val isFrontCam = userPreferencesManager.getCameraType()
                    _isFrontCam.postValue(isFrontCam)
                    Log.d("cameraType","cameraTypeROm2 $isFrontCam")
                    hideProgress()
                }
            }
        }
        loadIntakeValues()
    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
        }
    }


    private fun createPostureAnalysisSessions() {
        val postureAnaylsisResultsBeam = PostureAnalysisCreateSessionBeam()
        postureAnaylsisResultsBeam.userId = userResponse.id

        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.postureAnalysisCreateSession(postureAnaylsisResultsBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        analyticsSession = response.data
                        getPostureAnalyticsData()
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                        if (response.code==-1){
                            noNetworkConnection.postValue(true)
                        }
                    }
                }
            }
        }
    }

    private fun getPostureAnalyticsData() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { strRepository.getPostureAnalytics() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        if ( response.data.data!=null){
                            val postureAnalyticsList = response.data.data.toMutableList()
                            val desiredOrder = listOf("front", "left", "right", "back")
                            val sortedList = postureAnalyticsList.sortedBy {
                                desiredOrder.indexOf(it.view)
                            }
                            postureAnalytisData = sortedList.toMutableList()
                            Log.d("getPostureAnalyticsData","getPostureAnalyticsData ${response.data.data}")
                            operatePositionWisePostureAnalytics()
                        }

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    private fun operatePositionWisePostureAnalytics() {
        isDataSaving = false
        val remainingAnalytics = postureAnalytisData.filter { analysis ->
            analysis != null && !postureAnalyticsCOmpletedIdList.contains(analysis.id)
        }

        selectedPostureAnalyticsData = remainingAnalytics.firstOrNull()

        if (selectedPostureAnalyticsData != null) {
            Log.i(
                "operatePosture",
                "Next exercise selected: ID=${selectedPostureAnalyticsData?.id}, View=${selectedPostureAnalyticsData?.view}"
            )
            val currentIndex = postureAnalytisData.indexOf(selectedPostureAnalyticsData) + 1
            val displayTitle =
                "$currentIndex/${postureAnalytisData.size} ${selectedPostureAnalyticsData?.view}"
            _title.postValue(displayTitle)
            setVideoUrl(selectedPostureAnalyticsData?.video?.url)
        } else {
            showMessage("Posture analysis complete!")
            intakeValues.value?.first?.let { saveIntakeValues(it, "POSTURE_ANALYTICS", true) }
        }
    }

    fun setVideoUrl(url: String?) {
        isLoadingNext = false
        if (url.isNullOrEmpty()) {
            Log.d("checkvideo", "checkvideoUrl called url empty")
            onVideoCompleted()
        } else {
            _videoUrl.value = url
        }
    }


    fun playSound(activity: Activity) {
        val mediaPlayer = MediaPlayer.create(activity, R.raw.screenshot_sound)
        mediaPlayer.start()
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
    }


    val LANDMARK_SWAP_MAP: Map<Int, Int> = mapOf(
        // Shoulders
        11 to 12, 12 to 11,
        // Elbows
        13 to 14, 14 to 13,
        // Wrists
        15 to 16, 16 to 15,
        // Hips
        23 to 24, 24 to 23,
        // Knees
        25 to 26, 26 to 25,
        // Ankles


        27 to 28, 28 to 27,
        // Heels
        29 to 30, 30 to 29,
        // Foot Index
        31 to 32, 32 to 31,
//        // Eyes
//        1 to 4, 4 to 1, // Inner eyes
//        2 to 5, 5 to 2, // Outer eyes
//        // Ears
        //3 to 6, 6 to 3
        7 to 8, 8 to 7
        // Note: Central landmarks like Nose (0), Mouth (9, 10) are not swapped
    )
    fun calculateValues(
        result: PoseLandmarkerResult,
        frontCamera: Boolean,
        previewViewSize: Pair<Float, Float>
    ) {
        isDataSaving = true
        val originalLandmarks = result.landmarks()[0]
        val postureDetectData: List<NormalizedLandmark>
        if (frontCamera) {
            Log.d("PostureCalc", "Front camera detected. Preparing swapped landmark list.")
            val swappedLandmarks = MutableList<NormalizedLandmark?>(originalLandmarks.size) { null }

            for (targetIndex in originalLandmarks.indices) {
                val sourceIndex = LANDMARK_SWAP_MAP.getOrDefault(targetIndex, targetIndex)
                if (sourceIndex >= 0 && sourceIndex < originalLandmarks.size) {
                    swappedLandmarks[targetIndex] = originalLandmarks[sourceIndex]
                } else {
                    Log.e("PostureCalc", "Invalid sourceIndex $sourceIndex derived from targetIndex $targetIndex in swap map.")
                    if (targetIndex >= 0 && targetIndex < originalLandmarks.size) {
                        swappedLandmarks[targetIndex] = originalLandmarks[targetIndex]
                    }
                }
            }
            postureDetectData = swappedLandmarks.mapNotNull { it }
            if (postureDetectData.size != originalLandmarks.size) {
                Log.e("PostureCalc", "Swapped landmark list size mismatch. Expected ${originalLandmarks.size}, got ${postureDetectData.size}")
            }

        } else {
            Log.d("PostureCalc", "Back camera detected. Using original landmark list.")
            postureDetectData = originalLandmarks
        }
      //  val postureDetectData = result.landmarks().get(0)
        if (selectedPostureAnalyticsData?.view?.equals(LEFT, ignoreCase = true) == true){
            // ear
            patientResultBeam.ear = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[LEFT_EAR_POINT],postureDetectData[LEFT_SHOULDER_POINT],
                postureDetectData[LEFT_ANKLE_POINT],previewViewSize)

            // shoulder
            patientResultBeam.shoulder = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[LEFT_SHOULDER_POINT],postureDetectData[LEFT_ELBOW_POINT],
                postureDetectData[LEFT_ANKLE_POINT],previewViewSize)

            // elbow
            patientResultBeam.elbow = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[LEFT_ELBOW_POINT],postureDetectData[LEFT_HIP_POINT],
                postureDetectData[LEFT_ANKLE_POINT],previewViewSize)

            // hip
            patientResultBeam.hip = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[LEFT_HIP_POINT],postureDetectData[LEFT_KNEE_POINT],
                postureDetectData[LEFT_ANKLE_POINT],previewViewSize)

            // knee
            patientResultBeam.knee = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[LEFT_KNEE_POINT],postureDetectData[LEFT_ANKLE_POINT],
                postureDetectData[LEFT_ANKLE_POINT],previewViewSize)

        }
        else   if (selectedPostureAnalyticsData?.view?.equals(RIGHT, ignoreCase = true) == true){
            // ear
            patientResultBeam.ear = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[RIGHT_EAR_POINT],postureDetectData[RIGHT_SHOULDER_POINT],
                postureDetectData[RIGHT_ANKLE_POINT],previewViewSize)

            // shoulder
            patientResultBeam.shoulder = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[RIGHT_SHOULDER_POINT],postureDetectData[RIGHT_ELBOW_POINT],
                postureDetectData[RIGHT_ANKLE_POINT],previewViewSize)

            // elbow
            patientResultBeam.elbow = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[RIGHT_ELBOW_POINT],postureDetectData[RIGHT_HIP_POINT],
                postureDetectData[RIGHT_ANKLE_POINT],previewViewSize)

            // hip
            patientResultBeam.hip = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[RIGHT_HIP_POINT],postureDetectData[RIGHT_KNEE_POINT],
                postureDetectData[RIGHT_ANKLE_POINT],previewViewSize)

            // knee
            patientResultBeam.knee = drawAngleMeasurementVerticalLeftAndRight(
                postureDetectData[RIGHT_KNEE_POINT],postureDetectData[RIGHT_ANKLE_POINT],
                postureDetectData[RIGHT_ANKLE_POINT],previewViewSize)

        } else {
        // this is for front and back

        // HEAD
            patientResultBeam.head = drawAngleMeasurementVerticalFrontAndBack(
                postureDetectData[RIGHT_SHOULDER_POINT],postureDetectData[LEFT_SHOULDER_POINT],
                postureDetectData[NOSE_POINT],previewViewSize)

            // ear
            patientResultBeam.ear = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_EAR_POINT],postureDetectData[LEFT_EAR_POINT],previewViewSize)

            // shoulder
            patientResultBeam.shoulder = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_SHOULDER_POINT],postureDetectData[LEFT_SHOULDER_POINT],previewViewSize)

            // elbow
            patientResultBeam.elbow = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_ELBOW_POINT],postureDetectData[LEFT_ELBOW_POINT],previewViewSize)

            // hip
            patientResultBeam.hip = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_HIP_POINT],postureDetectData[LEFT_HIP_POINT],previewViewSize)

            // knee
            patientResultBeam.knee = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_KNEE_POINT],postureDetectData[LEFT_KNEE_POINT],previewViewSize)

            // ankle
            patientResultBeam.ankle = drawAngleMeasurementHorizontalFrontAndBack(
                postureDetectData[RIGHT_ANKLE_POINT],postureDetectData[LEFT_ANKLE_POINT],previewViewSize)


        }
        val newCoordinates = postureDetectData.map { resultsLandmark ->
            PostureAnaylsisResultsBeam.Coordinate(
                x = resultsLandmark.x(),
                y = resultsLandmark.y(),
                z = resultsLandmark.z(),
                visibility = resultsLandmark.visibility().orElse(0f) // Default to 0f instead of null
            )
        }

        // Ensure patientResultBeam.coordinates is initialized
        patientResultBeam.coordinates = newCoordinates.toMutableList()
        patientResultBeam.view = selectedPostureAnalyticsData?.view
        patientResultBeam.userId = userResponse.id
        patientResultBeam.postureAnalyticsSessionId = analyticsSession?.id

        savePostureAnalyticsResults()
    }
    private fun savePostureAnalyticsResults() {
        if (isLoadingNext) return   // safety against double calls
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.postureAnalysisResult(patientResultBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()

                        postureAnalyticsCOmpletedIdList.add(selectedPostureAnalyticsData?.id)
                        reset()
                        // 🔥 AUTO LOAD NEXT VIDEO
                        isLoadingNext = true

                        if(patientResultBeam.view != BACK) {
                            operatePositionWisePostureAnalytics()
                        } else {
                            showMessage("Posture analysis complete!")
                            intakeValues.value?.first?.let { saveIntakeValues(it, "POSTURE_ANALYTICS", true) }
                        }
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }


    fun reset() {
        cancelTimer()
        patientResultBeam = PostureAnaylsisResultsBeam()
        selectedPostureAnalyticsData = PostureAnalyticsResponse.PostureData()

        _shouldOpenMediaPipe.postValue(false)
        _isTimerCompleted.postValue(false)
        _videoUrl.postValue(null)

        _timerSeconds.postValue("0")
        _timerSecondsRequired.postValue(null)
    }

    fun takeScreenshot(
        activity: Activity,
        viewFinder: PreviewView,
        overlay: OvelayPostureAnalysis
    ) {

        val compressedBitmap = compressBitmap(captureScreenshot(viewFinder, overlay), 80)
        patientResultBeam.screenshot = "data:image/png;base64,${bitmapToBase64(compressedBitmap)}"


    }
    private fun captureScreenshot(viewFinder: PreviewView, overlay: OvelayPostureAnalysis): Bitmap {
        val cameraBitmap =
            viewFinder.bitmap ?: return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)


        val combinedBitmap = Bitmap.createBitmap(cameraBitmap.width, cameraBitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(combinedBitmap)

        canvas.drawBitmap(cameraBitmap, Matrix(), null)

        overlay.draw(canvas)

        return combinedBitmap
    }
    fun compressBitmap(bitmap: Bitmap, quality: Int ): Bitmap {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, quality, outputStream)
        val byteArray = outputStream.toByteArray()
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
    }
    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }


    fun drawAngleMeasurementVerticalFrontAndBack(
        A: NormalizedLandmark,
        B: NormalizedLandmark,
        C: NormalizedLandmark,
        videoSize: Pair<Float, Float>
    ): Int {
        // --- Calculation Logic remains the same ---
        // Create intermediate points using the official class properties (x(), y())
        // Note: MediaPipe's NormalizedLandmark might use functions like x() and y() instead of direct properties
        val newAx = (A.x() + B.x()) / 2
        val newAy = (A.y() + B.y()) / 2
        val newBx = (A.x() + B.x()) / 2
        val newBy = 0f // y is 0 for the vertical reference

        val AB = Pair(newBx - newAx, newBy - newAy)
        val CA = Pair(C.x() - newAx, C.y() - newAy) // Use C's coordinates

        val abVector = floatArrayOf(AB.first * videoSize.first, AB.second * videoSize.second)
        val caVector = floatArrayOf(CA.first * videoSize.first, CA.second * videoSize.second)
        val angle = vectorAngle(abVector, caVector) * (180 / PI.toFloat())

        // Condition uses the calculated intermediate point's y-coordinate
        return angle.toInt().let {
            if (newBy > newAy) -it else it // Check if newB is 'below' newA in the calculated frame
        }
    }


    fun drawAngleMeasurementHorizontalFrontAndBack(
        A: NormalizedLandmark,
        B: NormalizedLandmark,
        videoSize: Pair<Float, Float>
    ): Int {
        // Create point C using official class properties
        val Cx = B.x()
        val Cy = A.y()

        // Calculate vectors AB and CA using official class properties
        val AB = Pair(B.x() - A.x(), B.y() - A.y())
        val CA = Pair(Cx - A.x(), Cy - A.y()) // Use C's calculated coordinates

        // Compute the angle
        val abVector = floatArrayOf(AB.first * videoSize.first, AB.second * videoSize.second)
        val caVector = floatArrayOf(CA.first * videoSize.first, CA.second * videoSize.second)
        val angle = vectorAngle(abVector, caVector) * (180 / PI.toFloat())

        // Apply invertSignal based on original B and A y-coordinates
        return angle.toInt().let {
            if (B.y() > A.y()) -it else it
        }
    }

    fun drawAngleMeasurementVerticalLeftAndRight(
        A:NormalizedLandmark,
        B: NormalizedLandmark,
        lineBase: NormalizedLandmark,
        videoSize: Pair<Float, Float>
    ): Int {
        // Create points C and D using official class properties
        val Cx = lineBase.x()
        val Cy = A.y()
        val Dx = lineBase.x()
        val Dy = B.y()


        // Calculate vectors AD and DC using official/calculated coordinates
        val AD = Pair(Dx - A.x(), Dy - A.y())
        val DC = Pair(Cx - Dx, Cy - Dy)

        // Compute the angle
        val adVector = floatArrayOf(AD.first * videoSize.first, AD.second * videoSize.second)
        val dcVector = floatArrayOf(DC.first * videoSize.first, DC.second * videoSize.second)
        val angle = vectorAngle(adVector, dcVector) * (180 / PI.toFloat())

        // Calculate the result based on A.x and calculated C.x
        val result = if (A.x() < Cx) angle - 180 else 180 - angle

        // Return the truncated result
        return result.toInt()
    }



    fun hypot(vector: FloatArray): Float {
        // Calculate the sum of squares of the elements
        val sumOfSquares = vector.fold(0.0f) { acc, value -> acc + value * value }
        // Return the square root of the sum of squares
        return sqrt(sumOfSquares)
    }


    fun vectorAngle(x: FloatArray, y: FloatArray): Float {
        // Ensure vectors are not zero to avoid division by zero
        if (x.all { it == 0f } || y.all { it == 0f }) {
            // Handle zero vector case, e.g., return 0 or throw an exception
            return 0f // Or Float.NaN, or throw IllegalArgumentException
        }
        // Calculate the dot product
        // zip combines elements pairwise, map multiplies them, sum adds them up
        val dotProduct = x.zip(y).sumOf { (a, b) -> (a * b).toDouble() }.toFloat()


        // Calculate the magnitude (Euclidean norm) of vector x
        val magnitudeX = hypot(x)
        // Calculate the magnitude (Euclidean norm) of vector y
        val magnitudeY = hypot(y)


        // Calculate the cosine of the angle using the dot product formula
        // Clamp the value between -1.0 and 1.0 to handle potential floating-point inaccuracies
        val cosTheta = (dotProduct / (magnitudeX * magnitudeY)).coerceIn(-1.0f, 1.0f)


        // Return the angle in radians using the arccosine function
        return acos(cosTheta)
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("ViewModel", "PostureAnalysisViewModel cleared, TTS shut down.")
        cancelTimer() // Ensure timer is cancelled
    }
     fun validatePoseLandmarks(
        result: PoseLandmarkerResult,
        isFrontCamera: Boolean
    ): Boolean {
         val view = selectedPostureAnalyticsData?.view
        val landmarks = result.landmarks().firstOrNull() ?: return false

        // Safe bounds check (X and Y must be between 0 and 1)
        fun isVisible(index: Int): Boolean {
            val lm = landmarks.getOrNull(index) ?: return false
            return lm.x() in 0.0..1.0 && lm.y() in 0.0..1.0
        }

        // MediaPipe Pose landmark indices
        val LEFT_ANKLE = 27
        val RIGHT_ANKLE = 28
        val LEFT_EAR = 7
        val RIGHT_EAR = 8
        val NOSE = 0

        // Swap left/right if front camera (mirror)
        val (leftAnkle, rightAnkle, leftEar, rightEar) = if (isFrontCamera) {
            arrayOf(RIGHT_ANKLE, LEFT_ANKLE, RIGHT_EAR, LEFT_EAR)
        } else {
            arrayOf(LEFT_ANKLE, RIGHT_ANKLE, LEFT_EAR, RIGHT_EAR)
        }

        return when (view?.uppercase()) {
            "FRONT" -> isVisible(NOSE) && isVisible(leftAnkle) && isVisible(rightAnkle)
            "BACK" -> isVisible(leftEar) && isVisible(rightEar) && isVisible(leftAnkle) && isVisible(rightAnkle)
            "LEFT" -> isVisible(leftEar) && isVisible(leftAnkle)
            "RIGHT" -> isVisible(rightEar) && isVisible(rightAnkle)
            else -> false
        }
    }

    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,
    ) {
        if (intakeValues.value?.third != true) {
            viewModelScope.launch {
                userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
                _sessionCompleted.postValue(true)
            }
        } else {
            _sessionCompleted.postValue(true)
        }
    }

    fun onVideoCompleted() {
        _shouldOpenMediaPipe.postValue(true)
    }

    private suspend fun runCountdown(scope: CoroutineScope) {
        isTimerRunning = true
        _isTimerCompleted.postValue(false)
        var remaining = 5000L

        while (remaining >= 0 && scope.isActive) {
            val seconds = (remaining / 1000).toString()
            timeRemaining = remaining
            _timerSeconds.postValue(seconds)

            delay(1000)
            remaining -= 1000
        }

        isTimerRunning = false
        timeRemaining = 0
        _isTimerCompleted.postValue(true)
    }

    private var timerJob: Job? = null
    fun startTimer() {
        // Cancel any previous timer
        timerJob?.cancel()

        // Launch a new coroutine for the timer
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            runCountdown(this)
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        isTimerRunning = false
        timeRemaining = 0
    }
}
