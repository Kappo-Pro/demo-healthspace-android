package com.vitalflow.app.ui.home.omnirom.postureanalysis

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.google.android.material.snackbar.Snackbar
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.vitalflow.app.R
import com.vitalflow.app.databinding.PostureAnalysisFragmentBinding
import com.vitalflow.app.mediapipe.BodyVisibilityValidator
import com.vitalflow.app.mediapipe.OvelayPostureAnalysis
import com.vitalflow.app.mediapipe.PoseLandmarkerHelper
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.common.PermissionsFragment
import com.vitalflow.app.utils.CacheSingleton
import com.vitalflow.app.utils.Constants.SESSION_ID
import com.vitalflow.app.utils.NetworkSpeedChecker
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
private const val TAG = "PostureAnalysis"

private const val MIN_AVERAGE_PRESENCE = 0.5f
private val miniPlayerListener = object : Player.Listener {
    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            Player.STATE_IDLE -> Log.d(TAG, "Mini player: STATE_IDLE")
            Player.STATE_BUFFERING -> Log.d(TAG, "Mini player: STATE_BUFFERING")
            Player.STATE_READY -> Log.d(TAG, "Mini player: STATE_READY")
            Player.STATE_ENDED -> Log.d(TAG, "Mini player: STATE_ENDED")
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        Log.e(TAG, "Mini player error: ${error.message}")
        // fallback handling if needed
    }
}

@UnstableApi
@AndroidEntryPoint
class PostureAnalysisFragment() : BaseFragment<PostureAnalysisFragmentBinding,PostureAnalysisViewModel>(),PoseLandmarkerHelper.LandmarkerListener  {
    private lateinit var poseLandmarkerHelper: PoseLandmarkerHelper
    private var preview: Preview? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var camera: Camera? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraFacing = CameraSelector.LENS_FACING_FRONT


    private lateinit var backgroundExecutor: ExecutorService
    private var poseLandmarkerInitialized: Boolean = false

    private var mediaPlayer: MediaPlayer? = null
    private var musicJob: Job? = null

    private var latestResults: PoseLandmarkerResult? = null
    private lateinit var cache: SimpleCache
    private var exoPlayer: ExoPlayer? = null
    private lateinit var tts: TextToSpeech
    private var ttsInitialized = false
    var retryCount = 0
    private var hasPrefetchedVideos = false
    private  var miniPlayer: ExoPlayer?=null

    private var isVideoCompleted = false

    override val viewModel: PostureAnalysisViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): PostureAnalysisFragmentBinding {
        return PostureAnalysisFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {
        updateResizeMode()
        cache = CacheSingleton.getInstance(requireContext())
        initializeTextToSpeak()
        initMiniVideo()


        val callback = object : OnBackPressedCallback(true ) {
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

        binding.ivClosePlayer.setOnClickListener {
            Log.d("videocompleted","videoCompletd")
            isVideoCompleted = true
            viewModel.onVideoCompleted()
        }

       /* initCam()
        setUpCamera()*/

    }

    private fun observeViewModel() {
        viewModel.videoUrl.observe(viewLifecycleOwner) { url ->
            if (url != null && viewModel.timeRemaining == 0.toLong()) {

                lifecycleScope.launch {
                    val speedMbps = NetworkSpeedChecker.getDownloadSpeedMbps(
                        requireContext(),
                        url
                    )


                    if (speedMbps < 0.3f) {
                        // Show warning
                        Snackbar.make(requireView(),
                            "Internet is too slow. Videos may buffer, but you can continue.",
                            Snackbar.LENGTH_LONG
                        ).show()
                    }
                }
                if (!hasPrefetchedVideos) {
                    prefetchVideos(viewModel.postureAnalytisData.mapNotNull { it?.video?.url })
                    hasPrefetchedVideos = true
                }

                playVideo(url)
                playMiniVideo(url)
            }
        }
        viewModel.shouldOpenMediaPipe.observe(viewLifecycleOwner) {
            if (it == true && isVideoCompleted && !viewModel.isDataSaving) {
                binding.viewFinder.post {
                    viewModel.startTimer()
                }
            }

            if (it == false
                && viewModel._sessionCompleted.value == false
                && !viewModel.isDataSaving) {
                binding.clTutorialVideoView.visibility = View.VISIBLE
            } else {
                binding.clTutorialVideoView.visibility = View.GONE
            }
        }


        viewModel.isTimerCompleted.observe(viewLifecycleOwner) {
            if (it == true) {
                onTimerCompleted()
            }
        }
        viewModel.timerSeconds.observe(viewLifecycleOwner) { seconds ->
            if (!seconds.isNullOrEmpty() && seconds != "0" && !viewModel.isTimerCompleted.value!!) {
                startRepeatingMusic()
            } else {
                stopRepeatingMusic()
            }
        }
        viewModel.sessionCompleted.observe(viewLifecycleOwner){
            if (it){
                if (viewModel.intakeValues.value?.third==false ) {
                    navigateByAction(PostureAnalysisFragmentDirections.actionPostureAnalysisFragmentToHomeFragment())
                } else {
                    val bundle = Bundle().apply {
                        putString(SESSION_ID, viewModel.analyticsSession?.id)
                    }
                    val action = PostureAnalysisFragmentDirections.actionPostureAnalysisFragmentToPosturesummaryFragment()
                    findNavController().navigate(action.actionId, bundle)
                }
            }
        }
        viewModel.noNetworkConnection.observe(viewLifecycleOwner) {
            if (it == true) {
                performBackNavigation()
                viewModel.noNetworkConnection.postValue(false)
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
            binding.overlay.setIsFrontCamera(isFront)

            // ✅ VERY IMPORTANT
            sideValidator = PostureAnalysisLeftAndRightSideValidator(
                isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT
            )

            rebindCameraUseCases()

            // setUpCamera()
            //bindCameraUseCases()

        }
    }

    fun performBackNavigation() {
        val navController = findNavController()
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.postureAnalysisFragment, true)
            .build()

        if (viewModel.intakeValues.value?.third==false ){
            navController.navigate(
                R.id.action_postureAnalysisFragment_to_choosePlansIntakeFragment,
                null,
                navOptions
            )
        }else {
            navController.navigate(
                R.id.action_postureAnalysisFragment_to_homeFragment,
                null,
                navOptions
            )
        }

    }
    private fun initCam() {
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

    private fun rebindCameraUseCases() {
        val provider = cameraProvider ?: return
        try {
            provider.unbind(preview, imageAnalyzer)
        } catch (e: Exception) {
            Log.w(TAG, "Safe unbind failed", e)
        }

        bindCameraUseCases()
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
        binding.overlay.setIsFrontCamera(cameraFacing == CameraSelector.LENS_FACING_FRONT)

        unbindUseCases()
        bindCameraUseCases()
    }

    private fun startCameraIfReady() {
        if (!PermissionsFragment.hasPermissions(requireContext())) return

        // ✅ INIT SIDE VALIDATOR HERE
        sideValidator = PostureAnalysisLeftAndRightSideValidator(
            isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT
        )

        initCam()
        setUpCamera()

    }


    override fun onActive() {
        super.onActive()
        startCameraIfReady()
    }

    private fun unbindUseCases() {

        cameraProvider?.unbindAll()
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

        // Preview (4:3)
        preview = Preview.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setTargetRotation(binding.viewFinder.display.rotation)
            .build()

        // ImageAnalysis (RGBA 8888)
        imageAnalyzer = ImageAnalysis.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .build()
            .also {
                it.setAnalyzer(backgroundExecutor) { image ->
                    detectPose(image)
                }
            }

        // Must unbind before rebinding
        provider.unbindAll()

        try {
            camera = provider.bindToLifecycle(
                this, cameraSelector, preview, imageAnalyzer
            )

            // binding.viewFinder.scaleX =
            //     if (cameraFacing == CameraSelector.LENS_FACING_FRONT) -1f else 1f

            preview?.setSurfaceProvider(binding.viewFinder.surfaceProvider)

        } catch (exc: Exception) {
            Log.e(TAG, "Use case binding failed", exc)
        }
    }


    private fun detectPose(imageProxy: ImageProxy) {
        if (this::poseLandmarkerHelper.isInitialized) {
            val isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT
            poseLandmarkerHelper.detectLiveStream(
                imageProxy = imageProxy,
                camera = isFrontCamera
            )
        }

        imageProxy.close()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        imageAnalyzer?.targetRotation =
            binding.viewFinder.display.rotation
    }

    private lateinit var sideValidator: PostureAnalysisLeftAndRightSideValidator
    override fun onResults(
        resultBundle: PoseLandmarkerHelper.ResultBundle
    ) {

        if (!::sideValidator.isInitialized) {
            sideValidator = PostureAnalysisLeftAndRightSideValidator(
                isFrontCamera = cameraFacing == CameraSelector.LENS_FACING_FRONT
            )
        }

        val result = resultBundle.results.firstOrNull()

        activity?.runOnUiThread {
            if (_binding == null || !isAdded) {
                Log.w(TAG, "onResults: Fragment view destroyed or fragment not added.")
                return@runOnUiThread
            }

            val isResultEmpty = result == null || result.landmarks().isEmpty()
            var isFullBodyVisible = false

            // ==============================
            // 🎨 Draw overlay
            // ==============================
            if (!isResultEmpty) {
                binding.overlay.setResults(
                    result,
                    resultBundle.inputImageHeight,
                    resultBundle.inputImageWidth,
                    RunningMode.LIVE_STREAM
                )
                binding.overlay.invalidate()
            }

            // ==============================
            // 👤 Check body visibility
            // ==============================
            if (result != null && !isResultEmpty && viewModel.shouldOpenMediaPipe.value == true) {
                val landmarks = result.landmarks()[0]

                isFullBodyVisible = BodyVisibilityValidator.isBodyVisibleAndNotBlocked(
                    landmarks,
                    viewModel.selectedPostureAnalyticsData?.view
                )
            }

            // ❌ Body not visible
            if (!isFullBodyVisible) {
                if (viewModel.isTimerRunning) viewModel.cancelTimer()
                stopRepeatingMusic()

                // VERY IMPORTANT: reset side lock
                sideValidator.reset()

                if (viewModel.shouldOpenMediaPipe.value == true) {
                    startRepeatingWarning(getString(R.string.step_back))
                }
                return@runOnUiThread
            }

            // ==============================
            // 🧭 SIDE VALIDATION (STABLE)
            // ==============================

            val facing = sideValidator.update(result!!)

            val expectedFacing = when (viewModel.selectedPostureAnalyticsData?.view?.uppercase()) {
                "LEFT" -> PostureAnalysisLeftAndRightSideValidator.Facing.LEFT
                "RIGHT" -> PostureAnalysisLeftAndRightSideValidator.Facing.RIGHT
                else -> PostureAnalysisLeftAndRightSideValidator.Facing.FRONT
            }
            val isFront = cameraFacing == CameraSelector.LENS_FACING_FRONT

            val requiredPhysicalFacing =
                if (isFront) {
                    expectedFacing
                } else {
                    when (expectedFacing) {
                        PostureAnalysisLeftAndRightSideValidator.Facing.LEFT ->
                            PostureAnalysisLeftAndRightSideValidator.Facing.RIGHT

                        PostureAnalysisLeftAndRightSideValidator.Facing.RIGHT ->
                            PostureAnalysisLeftAndRightSideValidator.Facing.LEFT

                        else ->
                            PostureAnalysisLeftAndRightSideValidator.Facing.FRONT
                    }
                }

            Log.d("SIDE_DEBUG", "facing=$facing expected=$expectedFacing requiredPhysical=$requiredPhysicalFacing isFront=$isFront")

            if (facing != requiredPhysicalFacing) {
                if (viewModel.isTimerRunning) viewModel.cancelTimer()
                stopRepeatingMusic()

                val msg = when (expectedFacing) {
                    PostureAnalysisLeftAndRightSideValidator.Facing.LEFT -> {
                        if (isFront) getString(R.string.please_turn_left_side)
                        else getString(R.string.please_turn_right_side) // BACK CAMERA FLIP
                    }

                    PostureAnalysisLeftAndRightSideValidator.Facing.RIGHT -> {
                        if (isFront) getString(R.string.please_turn_right_side)
                        else getString(R.string.please_turn_left_side) // BACK CAMERA FLIP
                    }

                    else -> null
                }

                if (msg != null) startRepeatingWarning(msg)

                binding.overlay.setCurrentOrientation(null)
                return@runOnUiThread
            }

            // ==============================
            // ✅ SIDE IS CORRECT → NORMAL FLOW
            // ==============================

            stopRepeatingWarning()

            if (!viewModel.isTimerRunning &&
                viewModel.shouldOpenMediaPipe.value == true &&
                isVideoCompleted && !viewModel.isDataSaving
            ) {
                viewModel.startTimer()
            }

            binding.overlay.setCurrentOrientation(viewModel.selectedPostureAnalyticsData?.view)

            // ==============================
            // 🦴 Pose validation
            // ==============================
            viewModel.validatePoseLandmarks(
                result,
                cameraFacing == CameraSelector.LENS_FACING_FRONT
            )

            latestResults = result
        }
    }





    override fun onError(error: String, errorCode: Int) {
        activity?.runOnUiThread {
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            Log.d("error", "error facing $error")
        }
    }
    override fun onLandmarkerInitialized() {
        poseLandmarkerInitialized = true

    }

    private fun setUpCamera() {
        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener(
            {
                if (!isAdded || _binding == null) return@addListener

                cameraProvider = cameraProviderFuture.get()
                bindCameraUseCases()

            }, ContextCompat.getMainExecutor(requireContext())
        )
    }

    @OptIn(UnstableApi::class)
    private fun playVideo(url: String) {
        if (_binding == null || !isAdded) {
            Log.w(TAG, "playVideo: Fragment view destroyed or not added, skipping.")
            return
        }

        viewModel.showProgress()
        isVideoCompleted = false
        // Optimized LoadControl
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                5000,   // min buffer
                60000,  // max buffer
                2000,   // buffer before start
                3000    // rebuffer
            )
            .build()

        // Cache-enabled DataSource
        val dataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(requireContext()))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSourceFactory = ProgressiveMediaSource.Factory(dataSourceFactory)

        // Build ExoPlayer with caching + track selector
        exoPlayer = ExoPlayer.Builder(requireContext())
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .apply {
                val trackSelector = DefaultTrackSelector(requireContext()).apply {
                    parameters = buildUponParameters()
                        .setMaxVideoSize(480, 720)
                        .setForceLowestBitrate(true)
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
        binding.videoView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)

        val mediaItem = MediaItem.fromUri(url)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.playWhenReady = true

        val playerListener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        Log.d(TAG, "Video is ready to play")
                        viewModel.hideProgress()
                    }
                    Player.STATE_ENDED -> {
                        Log.d(TAG, "Video playback completed")
                        viewModel.hideProgress()
                        isVideoCompleted = true
                        onVideoPlaybackCompleted()
                    }
                    Player.STATE_BUFFERING -> {
                        Log.d(TAG, "Buffering video...")
                      //  viewModel.showProgress()

                    }
                    Player.STATE_IDLE -> Log.d(TAG, "Player is idle")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e(TAG, "Player error: ${error.message}", error)
                viewModel.hideProgress()
                when (error.errorCode) {
                    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                    PlaybackException.ERROR_CODE_DECODING_FAILED -> {
                        Log.w(TAG, "Decoder failed, attempting software fallback")
                        trySoftwareDecoder(url)
                    }
                    else -> {
                        if (retryCount < 2) {
                            retryCount++
                            Log.w(TAG, "Retrying video load... attempt $retryCount")
                            playVideo(url) // retry same video
                        } else {
                            // After retries, fallback to exercise
                            Log.e(TAG, "Unrecoverable error. Proceeding to exercise.")
                            isVideoCompleted = true
                            viewModel.showMessage("Video playback failed, skipping to exercise")
                            onVideoPlaybackCompleted()
                        }


                    }
                }
                releasePlayer()
            }
        }

        exoPlayer?.addListener(playerListener)

        // Timeout safeguard (30 sec)
        val timeoutHandler = Handler(Looper.getMainLooper())
        val timeoutRunnable = Runnable {
            if (exoPlayer?.playbackState != Player.STATE_READY) {
                Log.e(TAG, "Video loading timed out.")
                exoPlayer?.removeListener(playerListener)
                releasePlayer()
                viewModel.hideProgress()
                isVideoCompleted = true
                viewModel._shouldOpenMediaPipe.postValue(true)
            }
        }
        timeoutHandler
            .postDelayed(timeoutRunnable, 60000)
        exoPlayer?.prepare()
    }

    @OptIn(UnstableApi::class)
    private fun trySoftwareDecoder(url: String) {
        if (_binding == null || !isAdded) return
        viewModel.showProgress()

        val renderersFactory = DefaultRenderersFactory(requireContext())
            .setEnableDecoderFallback(true) // Enables software decoder fallback

        releasePlayer() // Release any previous player
        exoPlayer = ExoPlayer.Builder(requireContext(), renderersFactory).build()

        binding.videoView.player = exoPlayer
        binding.videoView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
        binding.videoView.useController = false

        val mediaItem = MediaItem.fromUri(url)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.playWhenReady = true

        exoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        Log.d(TAG, "Software fallback: Video ready")
                        viewModel.hideProgress()
                    }
                    Player.STATE_ENDED -> {
                        Log.d(TAG, "Software fallback: Video ended")
                        viewModel.hideProgress()
                        isVideoCompleted = true
                        onVideoPlaybackCompleted()
                    }
                    Player.STATE_BUFFERING -> Log.d(TAG, "Software fallback: Buffering...")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e(TAG, "Software fallback failed: ${error.message}", error)
                viewModel.hideProgress()
                isVideoCompleted = true
                onVideoPlaybackCompleted()
            }
        })
        exoPlayer?.prepare()
    }

    private fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
    }




    @OptIn(UnstableApi::class)
    private fun initMiniVideo() {
        if (_binding == null || !isAdded) return

        miniPlayer?.release()

        val dataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(requireContext()))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSourceFactory = ProgressiveMediaSource.Factory(dataSourceFactory)

        // Create ExoPlayer with cache support
        miniPlayer = ExoPlayer.Builder(requireContext())
            .setMediaSourceFactory(mediaSourceFactory)
            .setRenderersFactory(
                DefaultRenderersFactory(requireContext())
                    .setEnableDecoderFallback(true)
            )
            .build().also { player ->
                binding.miniVideo.player = player
                player.repeatMode = Player.REPEAT_MODE_ONE
                // ensure only one listener is attached
                player.removeListener(miniPlayerListener)
                player.addListener(miniPlayerListener)
            }


        binding.miniVideo.player = miniPlayer

        binding.miniVideo.apply {
            useController = false
            setShowBuffering(androidx.media3.ui.PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL // fills the view
        }
    }



    private fun playMiniVideo(url: String) {
        if (_binding == null || !isAdded) {
            Log.w(TAG, "playMiniVideo: Fragment view destroyed or fragment not added, skipping UI update")
            return
        }

        val uri = Uri.parse(url)
        try {
            val mediaItem = MediaItem.fromUri(uri)

            lifecycleScope.launchWhenStarted {
                miniPlayer?.run {
                    // remove existing listener, stop and clear previous items to force reload
                    try {
                        removeListener(miniPlayerListener)
                    } catch (e: Exception) {
                        Log.w(TAG, "removeListener failed: ${e.message}")
                    }
                    try {
                        stop()
                    } catch (e: Exception) {
                        Log.w(TAG, "miniPlayer.stop() failed: ${e.message}")
                    }
                    clearMediaItems()

                    // set new item and re-attach listener
                    setMediaItem(mediaItem)
                    seekToDefaultPosition()
                    addListener(miniPlayerListener)

                    // prepare and play
                    playWhenReady = true
                    prepare()
                } ?: run {
                    // If player is null, initialize and then play
                    initMiniVideo()
                    miniPlayer?.let { player ->
                        player.setMediaItem(mediaItem)
                        player.playWhenReady = true
                        player.prepare()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing mini player", e)
            viewModel.showMessage(getString(R.string.error_loading_video))
        }
    }


    @OptIn(UnstableApi::class)
    private fun handleMiniVideoError(uri: Uri) {
        if (_binding == null || !isAdded) return

        Log.d(TAG, "Trying fallback video player")

        miniPlayer?.release()

        val renderersFactory = DefaultRenderersFactory(requireContext())
            .setEnableDecoderFallback(true)

        miniPlayer = ExoPlayer.Builder(requireContext(), renderersFactory).build()
        binding.miniVideo.player = miniPlayer

        val mediaItem = MediaItem.fromUri(uri)
        miniPlayer?.apply {
            setMediaItem(mediaItem)
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
            prepare()

            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Log.e(TAG, "Expanded video fallback also failed: ${error.message}")
                    viewModel.showMessage(getString(R.string.unable_to_load_video))
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {

                    }
                }
            })
        }
    }

    fun getPreviewViewSize(previewView: OvelayPostureAnalysis): Pair<Float, Float> {
        val displayMetrics = DisplayMetrics()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            requireActivity().display?.getRealMetrics(displayMetrics)
        } else {
            @Suppress("DEPRECATION")
            requireActivity().windowManager.defaultDisplay.getRealMetrics(displayMetrics)
        }
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels

        val widthSpec = View.MeasureSpec.makeMeasureSpec(screenWidth, View.MeasureSpec.EXACTLY)
        val heightSpec = View.MeasureSpec.makeMeasureSpec(screenHeight, View.MeasureSpec.EXACTLY)

        previewView.measure(widthSpec, heightSpec)

        return Pair(previewView.measuredWidth.toFloat(), previewView.measuredHeight.toFloat())
    }

    private fun onTimerCompleted() {
        viewModel.playSound(requireActivity())
        viewModel.takeScreenshot(requireActivity(), binding.viewFinder, binding.overlay)

        //   stopMediaPipe()
        latestResults?.let { results ->
            viewModel.calculateValues(
                results,
                cameraFacing == CameraSelector.LENS_FACING_FRONT,
                getPreviewViewSize(binding.overlay)
            )
            viewModel._shouldOpenMediaPipe.value = false
        } ?: run {
            Log.w("PostureAnalysis", "latestResults is null in onTimerCompleted")
            // Optionally show a user message or retry
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        imageAnalyzer?.clearAnalyzer()
        unbindUseCases()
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
    private fun startRepeatingMusic() {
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
        musicJob?.cancel()
        musicJob = null
        stopMediaPlayer()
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



    private fun
            onVideoPlaybackCompleted() {
        viewModel.onVideoCompleted()
    }

    private fun prefetchVideos(videoUrls: List<String>) {
        val cache = CacheSingleton.getInstance(requireContext())

        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(requireContext()))

        val prefetchPlayer = ExoPlayer.Builder(requireContext())
            .setMediaSourceFactory(ProgressiveMediaSource.Factory(cacheDataSourceFactory))
            .build()

        videoUrls.forEach { url ->
            prefetchPlayer.addMediaItem(MediaItem.fromUri(url))
        }

        prefetchPlayer.prepare()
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



//    private fun isBodyVisibleAndConfident(
//        landmarks: List<NormalizedLandmark>,
//        expectedView: String?
//    ): Boolean {
//
//        if (landmarks.size < 33) return false
//
//        fun p(i: Int): Float = landmarks[i].presence().orElse(0f)
//        fun x(i: Int): Float = landmarks[i].x()
//        fun y(i: Int): Float = landmarks[i].y()
//
//        val CONF = 0.45f
//
//        val NOSE = 0
//        val L_SHOULDER = 11
//        val R_SHOULDER = 12
//        val L_HIP = 23
//        val R_HIP = 24
//        val L_KNEE = 25
//        val R_KNEE = 26
//        val L_ANKLE = 27
//        val R_ANKLE = 28
//
//        val view = expectedView?.uppercase()
//
//        // ---- HEAD ----
//        if (p(NOSE) < CONF && p(L_SHOULDER) < CONF && p(R_SHOULDER) < CONF) return false
//
//        // ---- HIPS ----
//        if (p(L_HIP) < CONF && p(R_HIP) < CONF) return false
//
//        // ---- VERTICAL CONTINUITY (TOP -> BOTTOM MUST EXIST) ----
//        val topY = y(NOSE)
//        val bottomY = maxOf(y(L_ANKLE), y(R_ANKLE))
//        if (bottomY - topY < 0.45f) return false   // body must occupy height
//
//        // ---- VIEW-SPECIFIC LEG CHAIN CHECK ----
//        when (view) {
//            "LEFT" -> {
//                if (p(L_SHOULDER) < CONF || p(L_HIP) < CONF || p(L_KNEE) < CONF || p(L_ANKLE) < CONF) return false
//            }
//            "RIGHT" -> {
//                if (p(R_SHOULDER) < CONF || p(R_HIP) < CONF || p(R_KNEE) < CONF || p(R_ANKLE) < CONF) return false
//            }
//            else -> {
//                // FRONT or BACK
//                if (p(L_KNEE) < CONF && p(R_KNEE) < CONF) return false
//                if (p(L_ANKLE) < CONF || p(R_ANKLE) < CONF) return false
//            }
//        }
//
//        // ---- ORDER CHECK (HEAD > HIP > ANKLE) ----
//        val hipY = when {
//            p(L_HIP) > CONF && p(R_HIP) > CONF -> (y(L_HIP) + y(R_HIP)) / 2f
//            p(L_HIP) > CONF -> y(L_HIP)
//            else -> y(R_HIP)
//        }
//
//        val ankleY = when {
//            view == "LEFT" -> y(L_ANKLE)
//            view == "RIGHT" -> y(R_ANKLE)
//            else -> maxOf(y(L_ANKLE), y(R_ANKLE))
//        }
//
//        if (!(topY < hipY && hipY < ankleY)) return false
//
//        // ---- WIDTH CHECK ONLY FOR FRONT/BACK ----
//        if (view != "LEFT" && view != "RIGHT") {
//            val ankleDist = kotlin.math.abs(x(L_ANKLE) - x(R_ANKLE))
//            if (ankleDist < 0.035f) return false
//        }
//
//        // ---- CONFIDENCE AVERAGE ----
//        return when (view) {
//            "FRONT" -> listOf(NOSE, L_SHOULDER, R_SHOULDER, L_HIP, R_HIP, L_KNEE, R_KNEE, L_ANKLE, R_ANKLE)
//                .map { p(it) }.average() > 0.55
//
//            "BACK" -> listOf(L_SHOULDER, R_SHOULDER, L_HIP, R_HIP, L_KNEE, R_KNEE, L_ANKLE, R_ANKLE)
//                .map { p(it) }.average() > 0.55
//
//            "LEFT" -> listOf(L_SHOULDER, L_HIP, L_KNEE, L_ANKLE).map { p(it) }.average() > 0.55
//
//            "RIGHT" -> listOf(R_SHOULDER, R_HIP, R_KNEE, R_ANKLE).map { p(it) }.average() > 0.55
//
//            else -> true
//        }
//    }






    private fun speak(text: String) {

        if (tts.isSpeaking) return

        if (ttsInitialized && text.isNotEmpty()) {
            tts.setPitch(1.0f)
            tts.setSpeechRate(1.0f)
            val utteranceId = System.currentTimeMillis().toString()
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    private var lastWarningTime = 0L
    private val WARNING_INTERVAL_MS = 3500L
    private var isWarningActive = false
    private var currentWarningMsg: String? = null

    private fun startRepeatingWarning(msg: String) {
        val now = System.currentTimeMillis()

        // Same warning + still in cooldown → do nothing
        if (isWarningActive && currentWarningMsg == msg && now - lastWarningTime < WARNING_INTERVAL_MS) {
            return
        }

        // New warning OR cooldown expired
        currentWarningMsg = msg
        isWarningActive = true
        lastWarningTime = now

        speak(msg)
    }



    private fun stopRepeatingWarning() {
        isWarningActive = false
        currentWarningMsg = null
        lastWarningTime = 0L
    }

}
