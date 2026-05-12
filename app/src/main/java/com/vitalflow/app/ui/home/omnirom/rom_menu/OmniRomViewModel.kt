package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.media.MediaPlayer
import android.os.CountDownTimer
import android.util.Log
import androidx.camera.view.PreviewView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.model.beam.PatientResultsBeam
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.mediapipe.OverlayView
import com.vitalflow.app.mediapipe.PoseLandmarkerHelper
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import android.util.Base64
import androidx.lifecycle.MediatorLiveData


import com.vitalflow.app.data.model.response.ProgramResponse.Exercise
import com.vitalflow.app.data.model.response.SelectedUserDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import java.io.File
import java.io.FileOutputStream


@HiltViewModel
class OmniRomViewModel  @Inject constructor(
    private val application :Application,
    ) : BaseViewModel() {


    private val _ttsInitialized = MutableLiveData<Boolean>(true)
    val ttsInitialized: LiveData<Boolean> = _ttsInitialized

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _videoUrl = MutableLiveData<String?>(null)
    val videoUrl: LiveData<String?> = _videoUrl

    private val _programResponse = MutableLiveData<ProgramResponse?>()
    val programResponse: LiveData<ProgramResponse?> = _programResponse

     val _shouldOpenMediaPipe = MutableLiveData(false)
    val shouldOpenMediaPipe: LiveData<Boolean> get() = _shouldOpenMediaPipe


    val _isTimerCompleted = MutableLiveData<Boolean?>(false)
    val isTimerCompleted: LiveData<Boolean?> = _isTimerCompleted

    private var _model = PoseLandmarkerHelper.MODEL_POSE_LANDMARKER_FULL
    private var _delegate: Int = PoseLandmarkerHelper.DELEGATE_CPU

    private var _minPoseDetectionConfidence: Float =
        PoseLandmarkerHelper.DEFAULT_POSE_DETECTION_CONFIDENCE

    private var _minPoseTrackingConfidence: Float = PoseLandmarkerHelper
        .DEFAULT_POSE_TRACKING_CONFIDENCE

    private var _minPosePresenceConfidence: Float = PoseLandmarkerHelper
        .DEFAULT_POSE_PRESENCE_CONFIDENCE

    val currentDelegate: Int get() = _delegate
    val currentModel: Int get() = _model

    val currentMinPoseDetectionConfidence: Float
        get() =
            _minPoseDetectionConfidence
    val currentMinPoseTrackingConfidence: Float
        get() =
            _minPoseTrackingConfidence
    val currentMinPosePresenceConfidence: Float
        get() =
            _minPosePresenceConfidence

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var sessionResponse = SessionResponse()
    private val REQUEST_CODE_PERMISSIONS = 100
    //var landmarkResults: PoseLandmarkerResult? = null
    var patientResultBeam = PatientResultsBeam()
    var userResponse = SelectedUserDetails()
    var selectedProgram : ProgramResponse.Exercise ?=null

    private val _landmarkResultsResponse = MutableLiveData<PatientResultsBeam>()
    val landmarkResultsResponse: LiveData<PatientResultsBeam?> = _landmarkResultsResponse

    private val _exerciseProgressText = MutableLiveData<String>()
    val exerciseProgressText: LiveData<String> = _exerciseProgressText


    var sortedExercises :  List<Exercise> = emptyList()
    var isMovedToOthersharedFrag = false
    var exercisesCompletedList  : MutableList<String> = mutableListOf()

    val _previoudData = MutableLiveData<String?>()
    val previoudData: LiveData<String?> = _previoudData

    val _displayProgress = MutableLiveData<Boolean?>(false)
    val displayProgress: LiveData<Boolean?> = _displayProgress
    var hasSpokenWarning = false

   private val _isFrontCam = MutableLiveData<Boolean?>(null)
    val isFrontCam: LiveData<Boolean?> get() = _isFrontCam

    // Below are related to the timer on OmniROM fragmentF

    private val _timerSeconds = MutableLiveData("0")
    val timerSeconds: LiveData<String> get() = _timerSeconds

    var timeRemaining: Long = 0

    private val _timerSecondsRequired = MutableLiveData<Long?>()
    val timerSecondsRequired: LiveData<Long?> get() = _timerSecondsRequired

    var isTimerRunning: Boolean = false

    fun initializeData(){
        showProgress()
        viewModelScope.launch {

            launch {

                val program =  userPreferencesManager.selectedRomProgramInExecFlow
                    .map { json -> Gson().fromJson(json, ProgramResponse.Exercise::class.java) }
                    .distinctUntilChanged { old, new ->
                        Log.d("programdetails", "log id old ${old.id} new id ${new.id}")
                        (old.id ?: -1) == (new.id ?: -1)
                    }
                    .first()
                if (program!=null){
                    selectedProgram = program
                }


                _timerSecondsRequired.postValue(userPreferencesManager.getTimer().toLong())
              //  getProgramDetails()
                userPreferencesManager.sessionDetailsFlow
                    .map { json -> Gson().fromJson(json, SessionResponse::class.java) }
                    .distinctUntilChanged()
                    .firstOrNull()
                    ?.let { newSessionResponse ->
                        sessionResponse = newSessionResponse
                        getProgramDetails()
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

    }

    fun updateProgress() {
        val completed = exercisesCompletedList.size + 1
        val total = sortedExercises.size
        _exerciseProgressText.value =
            if (total == 0) "" else "$completed/$total ${selectedProgram?.name.orEmpty()}"
    }


    fun setDelegate(delegate: Int) {
        _delegate = delegate
    }

    fun setMinPoseDetectionConfidence(confidence: Float) {
        _minPoseDetectionConfidence = confidence
    }

    fun setMinPoseTrackingConfidence(confidence: Float) {
        _minPoseTrackingConfidence = confidence
    }

    fun setMinPosePresenceConfidence(confidence: Float) {
        _minPosePresenceConfidence = confidence
    }

    fun setModel(model: Int) {
        _model = model
    }


    fun setVideoUrl(url: String?) {
    Log.d("urlLooping","url ${url}\n${selectedProgram}")
        if (url.isNullOrEmpty()){
            hideProgress()
            _shouldOpenMediaPipe.postValue(true)
        }else {
         //   _videoPrgoressContainer.postValue(true)
            _videoUrl.value = url
        }

    }

    fun onVideoCompleted() {
        // Handle video completion logic here (e.g., track playbacks, etc.)
    }

    fun handleVideoError(what: Int, extra: Int) {
        val errorMessage = when (what) {
            MediaPlayer.MEDIA_ERROR_UNKNOWN -> "Unknown media error"
            MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "Media server died"
            else -> "An error occurred"
        }
        _error.value = errorMessage
    }

    override fun onCleared() {
//        tts.stop()
//        tts.shutdown()
        super.onCleared()
    }

    private fun getProgramDetails(){

        viewModelScope.launch {
        userPreferencesManager.completedRomExerciseFlow
            .map { json ->
                if (json.isNullOrEmpty()) mutableListOf()
                else Gson().fromJson(json, Array<String>::class.java)?.toMutableList() ?: mutableListOf()
            }
            .distinctUntilChanged()
            .firstOrNull()
            ?.let { list ->
                exercisesCompletedList = list
                updateProgress()
                userPreferencesManager.selectedROMExerciseFlow
                    .map { json ->
                        if (json.isNullOrEmpty()) mutableListOf()
                        else  Gson().fromJson(json, Array<ProgramResponse.Exercise>::class.java)?.toMutableList()?: mutableListOf()

                    }
                    .distinctUntilChanged()
                    .firstOrNull()
                    ?.let { exercises ->
                        sortedExercises = exercises
                        updateProgress()

                        Log.d("remainingExercises","remainingExercises ${exercisesCompletedList}")
                        val remainingExercises = exercises.filter { exercise ->
                            !exercisesCompletedList.contains(exercise.id.toString())
                        }
                        Log.d("remainingExercises","remainingExercises ${remainingExercises}")
                        if (selectedProgram==null) {
                            selectedProgram = if (remainingExercises.isNotEmpty()) {
                                remainingExercises.first()
                            } else {
                                exercises.first()
                            }
                            updateProgress()
                        }

                       val isLastExercise = remainingExercises.size == 1 || exercises.size == 1

                        selectedProgram?.selectedExercise = true
                        userPreferencesManager.saveSelectedProgramROM(selectedProgram)
                        userPreferencesManager.selectedProgramDetailsFlow.firstOrNull()
                        userPreferencesManager.selectedRomProgramInExecFlow.firstOrNull()
                        userPreferencesManager.saveExercisesInSession(sortedExercises)
                       // userPreferencesManager.saveSelectedProgramROM(selectedProgram)
                        userPreferencesManager.isLastProgram(isLastExercise)
                        userPreferencesManager.saveExercisesInSession(sortedExercises)
                        val videoUrl = selectedProgram?.portraitVideo?.url ?: getVideoUrl(
                            selectedProgram!!
                        )
                    hideProgress()
                        setVideoUrl(videoUrl)

                    }
            }
        }
    }
    private fun getVideoUrl(item: ProgramResponse.Exercise): String? {
        return when (val video = item.video) {
            is String -> item.video.toString()
            is Map<*, *> -> video["url"] as? String
            is ProgramResponse.Media -> video.url
            else -> null
        }
    }

    fun takeScreenshot(
        activity: Activity,
        viewFinder: PreviewView,
        overlay: OverlayView,
        isFrontCamera: Boolean // Pass this down
    ) {
        val capturedBitmap = captureScreenshot(viewFinder, overlay, isFrontCamera)
        val compressedBitmap = compressBitmap(capturedBitmap, 80) // Make sure compressBitmap is defined

     //   patientResultBeam.screenshot = "data:image/png;base64,${bitmapToBase64(compressedBitmap)}" // Make sure bitmapToBase64 is defined
        clearScreenshotsCache(activity)
        val screenshotPath = saveBitmapToCache(activity, compressedBitmap)

        // Save only file path (not Base64) in your model
        patientResultBeam.screenshot = screenshotPath
    }
    fun clearScreenshotsCache(context: Context) {
        val cacheDir = context.cacheDir
        cacheDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("screenshot_")) {
                file.delete()
            }
        }
    }

    private fun captureScreenshot(
        viewFinder: PreviewView,
        overlay: OverlayView,
        isFrontCamera: Boolean
    ): Bitmap {
        val cameraBitmap = viewFinder.bitmap
        if (cameraBitmap == null) {
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }

        val combinedBitmap = Bitmap.createBitmap(cameraBitmap.width, cameraBitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(combinedBitmap)

        // *** STEP 1: Handle the cameraBitmap drawing ***
        val cameraMatrix = Matrix()
        if (isFrontCamera) {
            cameraMatrix.setScale(-1f, 1f, cameraBitmap.width / 2f, cameraBitmap.height / 2f)
        }
        canvas.drawBitmap(cameraBitmap, cameraMatrix, null)

        // *** STEP 2: Prepare the canvas for the overlay drawing ***

        val originalCanvasMatrix = Matrix(canvas.matrix)
//        if (isFrontCamera) {
//            val overlayFlipMatrix = Matrix()
//            overlayFlipMatrix.setScale(-1f, 1f, canvas.width / 2f, canvas.height / 2f)
//            canvas.concat(overlayFlipMatrix) // Concatenate this flip to the canvas's current matrix
//        }
        // *** STEP 3: Draw the overlay onto the (potentially flipped) canvas ***
   //     overlay.draw(canvas)
        // as per the requirement , I've removed the overlay, we are displaying it in the rom summary with customization with media pipe
        // *** STEP 4: Restore the canvas's matrix (IMPORTANT) ***

        canvas.setMatrix(originalCanvasMatrix)


        return combinedBitmap
    }

    private fun saveBitmapToCache(context: Context, bitmap: Bitmap): String {
        val file = File(context.cacheDir, "screenshot_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file.absolutePath
    }

    fun playSound(activity: Activity) {
        val mediaPlayer = MediaPlayer.create(activity, R.raw.screenshot_sound)
        mediaPlayer.start()
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
    }

    fun setPatientDetails(landmarkResults: PoseLandmarkerResult?) {
        if (landmarkResults?.landmarks()?.isNotEmpty() == true) {
            // Convert PoseLandmarkerResult landmarks into PatientResultsBeam.Coordinate objects
            val newCoordinates = landmarkResults.landmarks()[0].map { resultsLandmark ->
                PatientResultsBeam.Coordinate(
                    x = resultsLandmark.x(),
                    y = resultsLandmark.y(),
                    z = resultsLandmark.z(),
                    visibility = resultsLandmark.visibility().orElse(0f) // Default to 0f instead of null
                )
            }

            // Ensure patientResultBeam.coordinates is initialized
            patientResultBeam.coordinates = newCoordinates.toMutableList()
        } else {
            // Ensure coordinates list is initialized even if landmarks are empty
            if (patientResultBeam.coordinates == null) {
                patientResultBeam.coordinates = mutableListOf()
            }
        }

        // Ensure results object is initialized
       // if (patientResultBeam.results == null) {
            patientResultBeam.results = PatientResultsBeam.Results(mutableListOf())
        //}

        // Create a new result item
        val resultItem = PatientResultsBeam.ResultItem().apply {
            value = 0
            min = selectedProgram?.reference?.min
            max = selectedProgram?.reference?.normal
            normal = selectedProgram?.reference?.normal
            wfl = selectedProgram?.reference?.wfl

            // Determine if the value is out of range
          //  outOfRange = (min != null && value!! < min!!) || (max != null && value!! > max!!)
        }

        // Ensure create list is initialized before adding a new item
        if (patientResultBeam.results?.create == null) {
            patientResultBeam.results?.create = mutableListOf()
        }
        patientResultBeam.results?.create?.add(resultItem)
        _landmarkResultsResponse.postValue(patientResultBeam)
        // Debugging log
        Log.d("patientResultBeam", "patientResultBeam: $patientResultBeam")
    }

    fun setPatientResultsJson() : String{
        patientResultBeam.userId = userResponse.id
        patientResultBeam.romSessionId = sessionResponse.id
        patientResultBeam.title = selectedProgram?.name
        patientResultBeam.results?.create?.get(0)?.romProgramExerciseId = selectedProgram?.exercises?.get(0)?.id


        val gson = Gson()
        val gsonData = gson.toJson(patientResultBeam)
        return gsonData
    }

    fun setProgramDatatoJson():String{
        val gson = Gson()
        val gsonData = gson.toJson(selectedProgram)
        return gsonData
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



    fun reset() {
        cancelTimer()

        patientResultBeam = PatientResultsBeam()
        userResponse = SelectedUserDetails()
        selectedProgram = ProgramResponse.Exercise()

        _shouldOpenMediaPipe.postValue(false)
        _isTimerCompleted.postValue(false)
        _videoUrl.postValue(null)

        _timerSeconds.postValue("0")
        _timerSecondsRequired.postValue(null)
        exercisesCompletedList.clear()
    }

    fun  getCameraNavPrgoramData() {

        viewModelScope.launch {

          val data =  userPreferencesManager.getOmniROmCameraNavigation()
            _previoudData.postValue(data)
        }

    }

    fun getTimerDuration() : String{
        Log.d("timerSecondsRequired","${timerSecondsRequired.value}")
        var timer = 0L
        if (timerSecondsRequired.value==null ){

            viewModelScope.launch {
                timer = userPreferencesManager.getTimer().toLong() ?: 5000L
            }
            return timer.toString()
        }
        else {
            return timerSecondsRequired.value.toString()
        }
    }

    suspend fun fetchTimerDuration(timerSeconds: Long? = null): Long {
        return if (timerSeconds != null && timerSeconds != 0L) {
            timerSeconds
        } else {
            timerSecondsRequired.value ?: userPreferencesManager.getTimer().toLongOrNull() ?: 5000L
        }
    }

    private suspend fun runCountdown(scope: CoroutineScope, duration: Long) {
        isTimerRunning = true
        _isTimerCompleted.postValue(false)
        var remaining = duration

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
    fun startTimer(timerSeconds: Long? = null) {
        // Cancel any previous timer
        timerJob?.cancel()

        // Launch a new coroutine for the timer
        timerJob = viewModelScope.launch(Dispatchers.Default) {
            val duration = fetchTimerDuration(timerSeconds)
            runCountdown(this,duration)
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        isTimerRunning = false
        timeRemaining = 0L
        _timerSeconds.postValue("0")
        _isTimerCompleted.postValue(false)
    }

    fun resetTimerSeconds() {
        _timerSeconds.postValue("0")
    }

}
