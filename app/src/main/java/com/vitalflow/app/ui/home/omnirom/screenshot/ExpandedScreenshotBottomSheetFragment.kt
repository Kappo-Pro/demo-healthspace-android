package com.vitalflow.app.ui.home.omnirom.screenshot

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.vitalflow.app.databinding.FragmentExpandedScreenshotBottomSheetBinding
import com.vitalflow.app.mediapipe.PoseLandmarkerHelper
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.bumptech.glide.request.transition.Transition
import com.google.gson.Gson
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.mediapipe.LandmarkFilter

@AndroidEntryPoint
class ExpandedScreenshotBottomSheetFragment : BaseFragment<FragmentExpandedScreenshotBottomSheetBinding, ExpandedScreenshotViewModel>() {

    override val viewModel: ExpandedScreenshotViewModel by viewModels()
    private val args: ExpandedScreenshotBottomSheetFragmentArgs by navArgs()
    private lateinit var backgroundExecutor: ExecutorService
    private var screenshotBitmap: Bitmap? = null
    private var patientResult: RomPatientResultSum? = null
    private var exerciseName : String?=null
    private var exerciseValue : String?=null
    private var allowedLandmarkIndices: Set<Int> = emptySet()


    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentExpandedScreenshotBottomSheetBinding {
        return FragmentExpandedScreenshotBottomSheetBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {
        viewModel.showProgress()
        backgroundExecutor = Executors.newSingleThreadExecutor()

        binding.closeButton.setOnClickListener {
            findNavControllerSafely()?.popBackStack()
        }

        binding.expandedImage.visibility = View.GONE
        binding.screenshotOverlayView.visibility = View.GONE
        binding.annotationOverlayView.visibility = View.GONE

        val imageUrl = args.imageUrl
        val resultId = args.romResultId
        val patientResultGsonData = args.patientResult
         exerciseName = args.exerciseName
        exerciseValue = args.exerciseValue

        val gson = Gson()
        val patientResultsData: RomPatientResultSum? = gson.fromJson(patientResultGsonData, RomPatientResultSum::class.java)
        patientResult = patientResultsData

        allowedLandmarkIndices = LandmarkFilter.buildAllowedIndices(
            patientResult?.results?.firstOrNull()
                ?.romProgramExercise
                ?.strapiOmniRomExercise
                ?.pointsToValidatePosition
        )

        Log.d("imageZoom","imagezoom ${imageUrl}")

        Glide.with(requireContext())
            .asBitmap()
            .load(imageUrl)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    screenshotBitmap = resource
                    binding.expandedImage.setImageBitmap(resource)
                    binding.screenshotOverlayView.setImageView(binding.expandedImage)


                    binding.expandedImage.viewTreeObserver.addOnGlobalLayoutListener(
                        object : ViewTreeObserver.OnGlobalLayoutListener {
                            override fun onGlobalLayout() {
                                if (!isAdded || _binding == null) return

                                binding.expandedImage.viewTreeObserver.removeOnGlobalLayoutListener(this)

                                displayLandmarks()
                                viewModel.getAnnotations(resultId)

                                binding.expandedImage.visibility = View.VISIBLE
                                binding.screenshotOverlayView.visibility = View.VISIBLE
                                binding.annotationOverlayView.visibility = View.VISIBLE
                            }
                        }
                    )
                }
                override fun onLoadCleared(placeholder: Drawable?) {}
            })


    }

    private fun displayLandmarks(){
        requireActivity().runOnUiThread {
            if (!isAdded || _binding == null) return@runOnUiThread
            if (patientResult?.validatedCoordinates?.isNotEmpty() == true) {
                val patientCoordinates = patientResult?.validatedCoordinates?.map { landmark ->
                    ExpandedScreenshotViewModel.Coordinate(
                        x = landmark.x?.toFloat(),
                        y = landmark.y?.toFloat(),
                        z = landmark.z?.toFloat(),
                        visible = null,
                        visibility = landmark.visibility?.toFloat()
                    )
                }
                patientCoordinates?.let {
                    binding.screenshotOverlayView.setLandmarkData(getFilteredCoordinates(it))
                }
                binding.expandedImage.visibility = View.VISIBLE
                binding.screenshotOverlayView.visibility = View.VISIBLE
                binding.annotationOverlayView.visibility = View.VISIBLE
            }
            binding.tvResultScore.text = exerciseValue
            binding.tvExerciseName.text = exerciseName
        }
    }
    private fun observeViewModel() {
        viewModel.apiAnnotations.observe(viewLifecycleOwner) { annotationResponse ->
         //   binding.progressBar.visibility = View.GONE
            if (!annotationResponse?.landmarks.isNullOrEmpty()) {
                if (!annotationResponse.annotations.isNullOrEmpty()) {
                    // Pass the ImageView to the annotation overlay
                    binding.annotationOverlayView.setAnnotations(
                        annotationResponse.annotations,
                        binding.expandedImage
                    )
                }

                if (annotationResponse.landmarks.isNotEmpty()) {
                    val patientCoordinates = annotationResponse.landmarks.map { landmark ->
                        ExpandedScreenshotViewModel.Coordinate(
                            x = landmark?.x,
                            y = landmark?.y,
                            z = landmark?.z,
                            visible = landmark?.visible,
                            visibility = landmark?.visibility
                        )
                    }
                    binding.screenshotOverlayView.setLandmarkData(
                        getFilteredCoordinates(
                            patientCoordinates
                        )
                    )
                }
                binding.expandedImage.visibility = View.VISIBLE
                binding.screenshotOverlayView.visibility = View.VISIBLE
                binding.annotationOverlayView.visibility = View.VISIBLE
            } else {
                Log.d("screenshotbitmap2","coordinates ${patientResult?.coordinates} validated coordinates ${patientResult?.validatedCoordinates}")
                if (screenshotBitmap != null && patientResult?.validatedCoordinates.isNullOrEmpty()) {
                    binding.annotationOverlayView.setAnnotations(emptyList(), binding.expandedImage)
                    backgroundExecutor.execute {
                        runPoseDetection(screenshotBitmap!!)
                    }
                }
            }
            viewModel.hideProgress()
        }
    }

    private fun runPoseDetection(bitmap: Bitmap) {
        val poseLandmarkerHelper = PoseLandmarkerHelper(
            runningMode = RunningMode.IMAGE,
            context = requireContext()
        )

        val resultBundle = poseLandmarkerHelper.detectImage(bitmap)
        poseLandmarkerHelper.clearPoseLandmarker()

        requireActivity().runOnUiThread {
            if (!isAdded || _binding == null) return@runOnUiThread

            binding.expandedImage.visibility = View.VISIBLE
            binding.screenshotOverlayView.visibility = View.VISIBLE
            binding.annotationOverlayView.visibility = View.VISIBLE

            if (resultBundle != null && resultBundle.results.isNotEmpty()) {
                val landmarks = resultBundle.results.first().landmarks().firstOrNull()
                val patientCoordinates = landmarks?.map { landmark ->
                    ExpandedScreenshotViewModel.Coordinate(
                        x = landmark.x(),
                        y = landmark.y(),
                        z = landmark.z(),
                        visibility = landmark.visibility().orElse(0f)
                    )
                }
                patientCoordinates?.let {
                    binding.screenshotOverlayView.setLandmarkData(getFilteredCoordinates(it))
                }
            }
        }
    }

    private fun getFilteredCoordinates(patientCoordinates: List<ExpandedScreenshotViewModel.Coordinate>): List<ExpandedScreenshotViewModel.Coordinate> {
        return LandmarkFilter.filterCoordinatesForExercise(
            patientCoordinates,
            allowedLandmarkIndices
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        backgroundExecutor.shutdown()
    }
}
