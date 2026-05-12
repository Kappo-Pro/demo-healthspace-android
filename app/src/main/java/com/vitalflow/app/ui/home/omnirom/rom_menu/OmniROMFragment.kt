package com.vitalflow.app.ui.home.omnirom.rom_menu

import TimerHelper
import android.annotation.SuppressLint
import android.content.res.Configuration
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.annotation.OptIn
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.R
import com.vitalflow.app.databinding.OmnirRomFragmentBinding
import com.vitalflow.app.mediapipe.PoseLandmarkerHelper
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.common.PermissionsFragment
import com.vitalflow.app.utils.CacheSingleton
import com.vitalflow.app.utils.Constants.CUSTOM_ROM
import com.vitalflow.app.utils.Constants.INTAKE_OMNIROM
import com.vitalflow.app.utils.Constants.OMNIROM
import com.vitalflow.app.utils.Constants.STATNDARD_ROM
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private const val MIN_PRESENCE_THRESHOLD = 0.5f

private const val INDEX_NOSE = 0
private const val INDEX_LEFT_SHOULDER = 11
private const val INDEX_RIGHT_SHOULDER = 12
private const val INDEX_LEFT_HIP = 23
private const val INDEX_RIGHT_HIP = 24

private val KEY_LANDMARK_INDICES = listOf(
    INDEX_NOSE,
    INDEX_LEFT_SHOULDER,
    INDEX_RIGHT_SHOULDER,
    INDEX_LEFT_HIP,
    INDEX_RIGHT_HIP
)
private const val MIN_AVERAGE_PRESENCE = 0.7f

@UnstableApi
@AndroidEntryPoint
class OmniROMFragment : BaseFragment<OmnirRomFragmentBinding, OmniRomViewModel>(),
    PoseLandmarkerHelper.LandmarkerListener {

    override val viewModel: OmniRomViewModel by viewModels()

    private lateinit var poseLandmarkerHelper: PoseLandmarkerHelper
    private var preview: Preview? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var camera: Camera? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraFacing = CameraSelector.LENS_FACING_FRONT


    private lateinit var backgroundExecutor: ExecutorService
    private var poseLandmarkerInitialized: Boolean = false

    private val timer = TimerHelper()
    private var mediaPlayer: MediaPlayer? = null
    private var musicJob: Job? = null
    private lateinit var webView: WebView
    private var latestResults: PoseLandmarkerResult? = null
    private lateinit var cache: SimpleCache
    private var exoPlayer: ExoPlayer? = null
    private lateinit var tts: TextToSpeech
    private var ttsInitialized = false
    private var isVideoCompleted = false
    private var isNavigatedToVIdeo = false
    private val FRONT_BACK_SWAP_MAP = mapOf(
        1 to 4, 4 to 1, 2 to 3, 3 to 2, 7 to 8, 8 to 7,
        9 to 10, 10 to 9, 11 to 12, 12 to 11, 13 to 14, 14 to 13,
        15 to 16, 16 to 15, 17 to 18, 18 to 17, 19 to 20, 20 to 19,
        21 to 22, 22 to 21, 23 to 24, 24 to 23, 25 to 26, 26 to 25,
        27 to 28, 28 to 27, 29 to 30, 30 to 29, 31 to 32, 32 to 31
    )

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): OmnirRomFragmentBinding {
        return OmnirRomFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }


    @OptIn(UnstableApi::class)
    private fun init() {
        updateResizeMode()
        cache = CacheSingleton.getInstance(requireContext())
        initializeTextToSpeak()
        //initMiniVideo()

        fun performBackNavigation() {
            viewModel.getCameraNavPrgoramData()

            viewModel.previoudData.observe(viewLifecycleOwner) { previousDataBundle ->
                if (previousDataBundle != null) {


                    val navController = findNavController()
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.omniROMFragment, true)
                        .build()
                    when (previousDataBundle) {
                        CUSTOM_ROM -> {
                            navController.navigate(
                                R.id.action_omniROMFragment_to_omniRomIntroFragment,
                                null,
                                navOptions
                            )
                        }

                        STATNDARD_ROM -> {
                            navController.navigate(
                                R.id.action_omniROMFragment_to_omniRomBodyPointsFragment,
                                null,
                                navOptions
                            )
                        }

                        INTAKE_OMNIROM -> {
                            navController.navigate(
                                R.id.action_omniROMFragment_to_choosePlansIntakeFragment,
                                null,
                                navOptions
                            )
                        }

                        else -> {
                            val args = Bundle().apply {
                                putString(ARG_DAUM,viewModel.selectedProgram?.programId)
                            }
                            navController.navigate(
                                R.id.action_omniROMFragment_to_datesFragment,
                                args,
                                navOptions
                            )
                        }
                    }
                }
            }
        }

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        binding.ivFlip.setOnClickListener {
            toggleCameraFacing()
        }

        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }

        binding.ivMini.setOnClickListener {
            viewModel.cancelTimer()
            isVideoCompleted = false
            viewModel.resetTimerSeconds()
            viewModel._shouldOpenMediaPipe.postValue(false)
            viewModel.videoUrl.value?.let { playVideo(it) }
        }

        binding.ivClosePlayer.setOnClickListener {
            isVideoCompleted = true
            viewModel._shouldOpenMediaPipe.postValue(true)
        }





    }


    private fun observeViewModel() {


        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.videoUrl.observe(viewLifecycleOwner) { url ->
            if (url != null && viewModel.timeRemaining == 0.toLong()) {
                playVideo(url)

                Glide.with(binding.ivMini)
                    .load(viewModel.selectedProgram?.image?.url)
                    .thumbnail(
                        Glide.with(binding.ivMini)
                            .load(viewModel.selectedProgram?.image?.url)
                            .override(200)   // low-res first
                    )
                    .centerCrop()
                    .placeholder(R.drawable.human_walking)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .into(binding.ivMini)


//                val videoUri = Uri.parse(url)
//               binding.videoView.play(videoUri)
            }
        }


        viewModel.shouldOpenMediaPipe.observe(viewLifecycleOwner) {

            if (it == true && isVideoCompleted) {
                binding.viewFinder.post {
                    //setUpCamera()

                    viewModel.startTimer(viewModel.timerSecondsRequired.value)
                    //viewModel.videoUrl.value?.let { url -> playMiniVideo(url) }
                }
            }

        }

        viewModel.isTimerCompleted.observe(viewLifecycleOwner) {
            if (it == true) {
                onTimerCompleted()
            }

        }
        viewModel.timerSeconds.observe(viewLifecycleOwner) { seconds ->
            if (!seconds.isNullOrEmpty() && seconds != "0" && viewModel.isTimerCompleted.value == false) {
                startRepeatingMusic()
            } else {
                stopRepeatingMusic()
            }
        }

        viewModel.isFrontCam.observe(viewLifecycleOwner) {  isFront ->
            if (!PermissionsFragment.hasPermissions(requireContext())) return@observe
            if (isFront == null) return@observe

            val newFacing = if (isFront) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }

            cameraFacing = newFacing
          //  binding.overlay.setIsFrontCamera(isFront)
            rebindCameraUseCases()

        }

}

private fun initializeTextToSpeak() {
    tts = TextToSpeech(requireContext()) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Language not supported")
            } else {
                ttsInitialized = true
                Log.d("TTS", "TTS Initialized Successfully")
            }
        } else {
            Log.e("TTS", "Initialization failed")
        }
    }
}

private fun speak(text: String) {
    if (ttsInitialized && text.isNotEmpty()) {
        tts.setPitch(1.0f)
        tts.setSpeechRate(1.0f)
        val utteranceId = System.currentTimeMillis().toString()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }
}

@OptIn(UnstableApi::class)
private fun playVideo(url: String) {
    if (_binding == null || !isAdded) {
        Log.w(
            TAG,
            "onResults: Fragment view destroyed or fragment not added, skipping UI update."
        )
        return
    }

    viewModel.showProgress()
    isVideoCompleted = false

    // 1. Optimized LoadControl
    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            1000,
            5000,
            500,
            1000
        )
        .build()

    // Create a data source factory that uses the cache
    val dataSourceFactory = CacheDataSource.Factory()
        .setCache(cache)
        .setUpstreamDataSourceFactory(DefaultDataSource.Factory(requireContext()))
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

    // Use the cache-enabled data source factory with the media source
    val mediaSourceFactory = ProgressiveMediaSource.Factory(dataSourceFactory)

    // Build the ExoPlayer instance with caching and optimized settings
    exoPlayer = ExoPlayer.Builder(requireContext())
        .setLoadControl(loadControl)
        .setMediaSourceFactory(mediaSourceFactory)
        .apply {
            val trackSelector = DefaultTrackSelector(requireContext()).apply {
                parameters = buildUponParameters()
                    .setMaxVideoSize(720, 1280)
                    .setForceLowestBitrate(false)
                    .build()
            }
            setTrackSelector(trackSelector)
            setRenderersFactory(
                DefaultRenderersFactory(requireContext())
                    .setEnableDecoderFallback(true)
                    .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
            )
        }.build()

    binding.videoView.player = exoPlayer
    binding.videoView.useController = false

    val mediaItem = MediaItem.fromUri(url)
    exoPlayer?.setMediaItem(mediaItem)
    exoPlayer?.playWhenReady = false

    val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            when (state) {
                Player.STATE_READY -> {
                    Log.d(TAG, "Video is ready to play")
                    viewModel.hideProgress()
                    exoPlayer?.play()
                }

                Player.STATE_ENDED -> {
                    Log.d(TAG, "Video playback completed")
                    viewModel.hideProgress()
                    isVideoCompleted = true
                    viewModel._shouldOpenMediaPipe.postValue(true)
                }

                Player.STATE_BUFFERING -> {
                    Log.d(TAG, "Buffering video...")
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "Player error: ${error.message}", error)
            viewModel.hideProgress()
            when (error.errorCode) {
                PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                PlaybackException.ERROR_CODE_DECODING_FAILED -> {
                    Log.w(TAG, "Decoder failed, attempting progressive playback as fallback.")
                    tryProgressivePlayback(url)
                }

                else -> {
                    Log.e(TAG, "Unrecoverable error. Proceeding to exercise.")
                    viewModel.showMessage("Video playback failed. Proceeding to exercise.")
                    isVideoCompleted = true
                    viewModel._shouldOpenMediaPipe.postValue(true)
                }
            }
            releasePlayer()
        }
    }

    exoPlayer?.addListener(playerListener)

    val timeoutHandler = Handler(Looper.getMainLooper())
    val timeoutRunnable = Runnable {
        if (exoPlayer?.playbackState != Player.STATE_READY) {
            Log.e(TAG, "Video loading timed out.")
            exoPlayer?.removeListener(playerListener)
            releasePlayer()
            viewModel.hideProgress()
            // viewModel.showMessage("Video failed to load. Proceeding to exercise.")
            isVideoCompleted = true
            viewModel._shouldOpenMediaPipe.postValue(true)
        }
    }
    timeoutHandler.postDelayed(timeoutRunnable, 30000)
    exoPlayer?.prepare()
}

@OptIn(UnstableApi::class)
private fun tryProgressivePlayback(url: String) {
    if (_binding == null || !isAdded) return
    viewModel.showProgress()

    try {
        val dataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(requireContext()))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(url))

        releasePlayer()
        exoPlayer = ExoPlayer.Builder(requireContext()).build()
        binding.videoView.player = exoPlayer
        binding.videoView.useController = false
        exoPlayer?.setMediaSource(mediaSource)
        exoPlayer?.playWhenReady = true

        exoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    viewModel.hideProgress()
                } else if (state == Player.STATE_ENDED) {
                    isVideoCompleted = true
                    viewModel._shouldOpenMediaPipe.postValue(true)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                viewModel.hideProgress()
                isVideoCompleted = true
                Log.e(TAG, "Final progressive playback failed. Proceeding to exercise.")
                viewModel._shouldOpenMediaPipe.postValue(true)
            }
        })
        exoPlayer?.prepare()
    } catch (e: Exception) {
        Log.e(TAG, "Exception during progressive playback", e)
        viewModel.hideProgress()
        isVideoCompleted = true
        viewModel._shouldOpenMediaPipe.postValue(true)
    }
}

private fun releasePlayer() {
    exoPlayer?.release()
    exoPlayer = null
}


private fun initMediaPipe() {
    backgroundExecutor = Executors.newSingleThreadExecutor()

    backgroundExecutor.execute {
        poseLandmarkerHelper = PoseLandmarkerHelper(
            context = requireContext(),
            runningMode = RunningMode.LIVE_STREAM,
            minPoseDetectionConfidence = viewModel.currentMinPoseDetectionConfidence,
            minPoseTrackingConfidence = viewModel.currentMinPoseTrackingConfidence,
            minPosePresenceConfidence = viewModel.currentMinPosePresenceConfidence,
            currentDelegate = viewModel.currentDelegate,
            poseLandmarkerHelperListener = this
        )
    }
}

override fun onActive() {
    super.onActive()
    // reset()
    viewModel.initializeData()

    if (!PermissionsFragment.hasPermissions(requireContext())) {
        navigateByAction(
            OmniROMFragmentDirections.actionOmniROMFragmentToPermissionsFragment(
                OMNIROM
            )
        )
    }

    startCameraIfReady()

    // Start the PoseLandmarkerHelper again when users come back
    // to the foreground.

    backgroundExecutor.execute {

        if (!poseLandmarkerInitialized) { // Check the flag
            poseLandmarkerHelper.setupPoseLandmarker()
        } else if (poseLandmarkerHelper.isClose()) {
            poseLandmarkerHelper.setupPoseLandmarker()
        }
    }

    if (isNavigatedToVIdeo == true) {
        viewModel.cancelTimer()

        isNavigatedToVIdeo = false
        viewModel._shouldOpenMediaPipe.postValue(false)
        viewModel.videoUrl.value?.let { playVideo(it) }
    }

}


override fun onPause() {
    super.onPause()
    hideProgress()
    if (this::poseLandmarkerHelper.isInitialized) {
        viewModel.setMinPoseDetectionConfidence(poseLandmarkerHelper.minPoseDetectionConfidence)
        viewModel.setMinPoseTrackingConfidence(poseLandmarkerHelper.minPoseTrackingConfidence)
        viewModel.setMinPosePresenceConfidence(poseLandmarkerHelper.minPosePresenceConfidence)
        viewModel.setDelegate(poseLandmarkerHelper.currentDelegate)


        backgroundExecutor.execute { poseLandmarkerHelper.clearPoseLandmarker() }
    }

    if (viewModel.timerSeconds.value != "0") {
        viewModel.cancelTimer()
    }
    if (viewModel.videoUrl.value != null) {
        viewModel.isMovedToOthersharedFrag = true
    }

}

override fun onStop() {
    super.onStop()
    hideProgress()
}

fun stopMediaPipe() {
    // Stop the image analysis and unbind the camera use cases
    imageAnalyzer?.setAnalyzer(backgroundExecutor, {}) // Remove the analyzer
    unbindUseCases()
    poseLandmarkerInitialized = false // Reset the flag
    backgroundExecutor.execute { poseLandmarkerHelper.clearPoseLandmarker() } // Clear the pose landmarker

}


override fun onDestroyView() {
    super.onDestroyView()
    unbindUseCases()
    releasePlayer()
    viewModel.cancelTimer()
    stopRepeatingMusic()
    // stopTimer()
    if (::backgroundExecutor.isInitialized) {
        backgroundExecutor.shutdown()
        backgroundExecutor.awaitTermination(
            Long.MAX_VALUE, TimeUnit.NANOSECONDS
        )
    }
    tts.stop()
    tts.shutdown()

}

override fun onDestroy() {
    super.onDestroy()
    stopRepeatingMusic()
    _binding = null
}

override fun onLandmarkerInitialized() { // Implement the callback
    poseLandmarkerInitialized = true
    // Now you can safely use poseLandmarkerHelper
    Log.d(TAG, "Pose Landmarker Initialized!")
    // You can start detection or other operations here.
}

// Initialize CameraX, and prepare to bind the camera use cases
private fun setUpCamera() {
    if (_binding == null || !isAdded) {

        Log.w(
            TAG,
            "onResults: Fragment view destroyed or fragment not added, skipping UI update."
        )
        return
    }
    val cameraProviderFuture =
        ProcessCameraProvider.getInstance(requireContext())
    cameraProviderFuture.addListener(
        {
            // CameraProvider
            cameraProvider = cameraProviderFuture.get()

            // Build and bind the camera use cases
//                cameraFacing = if (viewModel.isFrontCam.value == true){
//                    CameraSelector.LENS_FACING_FRONT
//                }else {
//                    CameraSelector.LENS_FACING_BACK
//
//                }

//                Log.d("cameraFacing","cameraFacing $cameraFacing ${viewModel.isFrontCam}")
        bindCameraUseCases()

        }, ContextCompat.getMainExecutor(requireContext())
    )
}

@SuppressLint("UnsafeOptInUsageError")
private fun bindCameraUseCases() {
    if (_binding == null || !isAdded) {
        Log.w(TAG, "bindCameraUseCases: view destroyed or fragment not added, skipping.")
        return
    }

    val provider = cameraProvider
    if (provider == null) {
        Log.w(TAG, "bindCameraUseCases: cameraProvider is null, skipping bind.")
        return
    }

    val cameraSelector = CameraSelector.Builder()
        .requireLensFacing(cameraFacing)
        .build()

    preview = Preview.Builder()
        .setTargetAspectRatio(AspectRatio.RATIO_4_3)
        .setTargetRotation(binding.viewFinder.display.rotation)
        .build()

    imageAnalyzer = ImageAnalysis.Builder()
        .setTargetAspectRatio(AspectRatio.RATIO_4_3)
        .setTargetRotation(binding.viewFinder.display.rotation)
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
        .build()
        .also {
            it.setAnalyzer(backgroundExecutor) { image ->
                detectPose(image)
            }
        }

    provider.unbindAll()

    try {
        camera = provider.bindToLifecycle(
            this, cameraSelector, preview, imageAnalyzer
        )

        binding.viewFinder.scaleX = -1f
        // mirror only for front camera
        /*binding.viewFinder.scaleX =
            if (cameraFacing == CameraSelector.LENS_FACING_FRONT) -1f else 1f*/

        preview?.setSurfaceProvider(binding.viewFinder.surfaceProvider)
    } catch (exc: Exception) {
        Log.e(TAG, "Use case binding failed", exc)
    }
}
    private fun startCameraIfReady() {
        if (!PermissionsFragment.hasPermissions(requireContext())) return

        initMediaPipe()
        setUpCamera()

    }

    private fun rebindCameraUseCases() {
        val provider = cameraProvider ?: return

        try {
            provider.unbind(preview, imageAnalyzer)
        } catch (e: Exception) {
            Log.w(TAG, "Safe unbind failed", e)
        }

        bindCameraUseCases()
    }
private fun detectPose(imageProxy: ImageProxy) {
    if (this::poseLandmarkerHelper.isInitialized) {
        // val isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT
        poseLandmarkerHelper.detectLiveStream(
            imageProxy = imageProxy,
            camera = viewModel.isFrontCam.value == true
        )
    }

    imageProxy.close()
}

override fun onConfigurationChanged(newConfig: Configuration) {
    super.onConfigurationChanged(newConfig)
    updateResizeMode()
    imageAnalyzer?.targetRotation =
        binding.viewFinder.display.rotation
}


override fun onResults(
    resultBundle: PoseLandmarkerHelper.ResultBundle
) {
    val result = resultBundle.results.firstOrNull()
    activity?.runOnUiThread {

        if (_binding == null || !isAdded) {
            Log.w(
                TAG,
                "onResults: Fragment view destroyed or fragment not added, skipping UI update."
            )
            return@runOnUiThread
        }

        val points = viewModel.selectedProgram?.pointsToCalculateAngle
        val requiredPoints = listOfNotNull(points?.a, points?.b, points?.c, points?.d)
            .map { it.value }
            .toMutableSet()
        val isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT

        val adjustedRequiredPoints = if (isFrontCamera) {
            requiredPoints.map { FRONT_BACK_SWAP_MAP[it] ?: it }.toSet()
        } else {
            requiredPoints
        }

        binding.overlay.setResults(
            resultBundle.results.first(),
            resultBundle.inputImageHeight,
            resultBundle.inputImageWidth,
            RunningMode.LIVE_STREAM,
            cameraFacing == CameraSelector.LENS_FACING_FRONT,
          //  adjustedRequiredPoints.toList()

        )
        binding.overlay.invalidate()

        var isFullBodyVisible = false
        var hasHighKeypointConfidence = false
        var isResultEmpty = result == null || result.landmarks().isEmpty()

        if (viewModel.selectedProgram?.function.isNullOrBlank()) {
            Log.w(TAG, "Skipping angle calculation — function not available.")
            return@runOnUiThread
        }


        if (points?.a == null || points.b == null) {
            Log.w(TAG, "Skipping angle calculation — required base points missing (a/b).")
            return@runOnUiThread
        }

        if (result != null && !isResultEmpty) {
            val landmarks = result.landmarks()[0]

            val requiredPointsVisible = adjustedRequiredPoints.all { idx ->
                idx < landmarks.size && landmarks[idx].presence()
                    .orElse(0.0f) >= MIN_PRESENCE_THRESHOLD
            }
            val avgPresence = adjustedRequiredPoints.mapNotNull { idx ->
                landmarks.getOrNull(idx)?.presence()?.orElse(0.0f)
            }.average()

            isFullBodyVisible = requiredPointsVisible
            hasHighKeypointConfidence = avgPresence >= MIN_AVERAGE_PRESENCE
        }
        /* if (result != null && !isResultEmpty) {
             val landmarks = result.landmarks()[0]

             // Check 1: Are all 33 landmarks present and above the minimum threshold?
             isFullBodyVisible = landmarks.size == 33 && landmarks.all {
                 it.presence().orElse(0.0f) >= MIN_PRESENCE_THRESHOLD
             }

             // Check 2: Calculate the average presence score of the most important landmarks.
             val totalPresence = KEY_LANDMARK_INDICES.sumOf { index ->
                 if (index < landmarks.size) {
                     landmarks[index].presence().orElse(0.0f).toDouble()
                 } else {
                     0.0
                 }
             }
             val averagePresence = totalPresence / KEY_LANDMARK_INDICES.size
             hasHighKeypointConfidence = averagePresence >= MIN_AVERAGE_PRESENCE
         }*/
        // Pass results to OverlayView and redraw.

        if (isFullBodyVisible && hasHighKeypointConfidence) {
            val isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT

            // SUCCESS: Full body is visible AND a high-confidence human pose is detected.
            if (!viewModel.isTimerRunning && isVideoCompleted) {
                viewModel.startTimer()
                startRepeatingMusic()
            }
            viewModel.hasSpokenWarning = false


            latestResults = result
            viewModel.setPatientDetails(latestResults)

            /*if (viewModel.selectedProgram?.function != null) {
                calculateAngleFromWebview(
                    latestResults!!,
                    isFrontCamera,
                    getPreviewViewSize(binding.overlay)
                )
            }*/


        } else {
            // FAILURE: Not a full body or not a confident human detection.
            if (viewModel.isTimerRunning) {
                viewModel.cancelTimer()
            }
            stopRepeatingMusic()
            if (!viewModel.hasSpokenWarning) {
                speak(getString(R.string.step_back))
                viewModel.hasSpokenWarning = true
            }

            // Clear the overlay to stop drawing.
//                binding.overlay.clear()
//                binding.overlay.invalidate()

        }

    }
}

override fun onError(error: String, errorCode: Int) {
    activity?.runOnUiThread {
        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        Log.d("error", "error facing $error")
    }
}


private fun toggleCameraFacing() {
    if (cameraProvider == null) {
        return
    }

    cameraFacing = if (cameraFacing == CameraSelector.LENS_FACING_FRONT) {
        CameraSelector.LENS_FACING_BACK
    } else {
        CameraSelector.LENS_FACING_FRONT
    }
    unbindUseCases()
    bindCameraUseCases()
}

private fun unbindUseCases() {
    cameraProvider?.unbindAll()
}


private fun onTimerCompleted() {
    hideProgress()
    viewModel.takeScreenshot(
        requireActivity(),
        binding.viewFinder,
        binding.overlay,
        isFrontCamera = true
    )
    stopMediaPipe()
    viewModel.playSound(requireActivity())
    val patientResultsBeam = viewModel.setPatientResultsJson()
    val selectedPrgmJson = viewModel.setProgramDatatoJson()
    //   viewModel.setPatientResultsJson()
    viewModel.reset()
    navigateByAction(
        OmniROMFragmentDirections.actionOmniROMFragmentToOmniRomStatusFragment(
            viewModel.getTimerDuration(),
            patientResultsBeam,
            selectedPrgmJson
        )
    )

}

private fun playShortSound() {
    stopMediaPlayer()
    mediaPlayer = MediaPlayer.create(requireContext(), R.raw.counter_sound)
    mediaPlayer?.setOnCompletionListener {
        stopMediaPlayer()
    }
    mediaPlayer?.start()
}

private fun stopMediaPlayer() {
    mediaPlayer?.stop()
    mediaPlayer?.release()
    mediaPlayer = null
}

private fun startRepeatingMusic() {
    hideProgress()
    if (musicJob == null) {
        musicJob = lifecycleScope.launch(Dispatchers.IO) {
            while (isActive) {
                withContext(Dispatchers.Main) {
                    playShortSound()
                }
                delay(1000) // Play every 1 second
            }
        }
    }
}

private fun stopRepeatingMusic() {
    hideProgress()
    musicJob?.cancel()
    musicJob = null
    stopMediaPlayer()
}


companion object {
    private const val TAG = "OmniROM Fragment"
    private const val ARG_DAUM = "daum"

}

    @OptIn(UnstableApi::class)
    private fun updateResizeMode() {
        val isPortrait =
            resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT

        binding.videoView.resizeMode =
            if (isPortrait) {
                AspectRatioFrameLayout.RESIZE_MODE_ZOOM   // Portrait → zoom
            } else {
                AspectRatioFrameLayout.RESIZE_MODE_FIT    // Landscape → fit
            }
    }
}

