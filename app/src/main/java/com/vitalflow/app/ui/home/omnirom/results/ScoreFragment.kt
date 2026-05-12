package com.vitalflow.app.ui.home.omnirom.results

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.FragmentChartBottomSheetBinding
import com.vitalflow.app.databinding.FragmentScoreBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScoreFragment : BaseFragment<FragmentScoreBinding, ScoreViewModel>(){

    override val viewModel: ScoreViewModel by viewModels()
   // private var daumSum: DaumSum? = null


    private var sessionID : String ? =null

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentScoreBinding {
        return FragmentScoreBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {
        setupViews()
        setupBodyPartClickListeners()
        observeViewModel()

        // Get DaumSum from arguments
     /*   arguments?.getString(ARG_DAUM_SUM)?.let {
            daumSum = Gson().fromJson(it, DaumSum::class.java)
        }*/

       /* daumSum?.let {
            viewModel.setDaumSum(it)
        }*/
      //  daumSum?.id?.let { viewModel.fetchRomSessionData(it) }
        sessionID = getSessionId()
        sessionID?.let { viewModel.fetchRomSessionData(it) }
    }

    private fun getSessionId(): String? {
        val navController = findNavController()
        val chartSectionEntry = navController.getBackStackEntry(R.id.chartSection)
        return chartSectionEntry.arguments?.getString("session_id")
    }
    private fun setupViews() {
        // Back button navigation - navigate up using NavController
        fun performBackNavigation() {
            val item_exerciseId = arguments?.getString("item_exerciseId")
            val bundle = Bundle()
            if (item_exerciseId != null) {
                bundle.putString(ARG_DAUM, item_exerciseId)
            }

            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.datesFragment, true)
                .build()
            navController.navigate(
                R.id.action_scoreFragment_to_datesFragment,
                bundle,
                navOptions
            )
        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        binding.menuButton.setOnClickListener {
            performBackNavigation()
        }
    }

    private fun observeViewModel() {
        viewModel.highlightedBodyParts.observe(viewLifecycleOwner) { highlightedParts ->
            highlightBodyParts(highlightedParts)
        }

        viewModel.bodyPartColors.observe(viewLifecycleOwner) { bodyPartColors ->
            updateBodyPartColors(bodyPartColors)
        }
    }

    private fun createCircularDrawable(colorHex: String): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.OVAL
        drawable.setColor(Color.parseColor(colorHex))
        return drawable
    }

    private fun highlightBodyParts(highlightedParts: Set<String>) {
        val bodyPartMap = mapOf(
            "leftShoulder" to R.id.tvLeftShoulder,
            "rightShoulder" to R.id.tvRightShoulder,
            "leftElbow" to R.id.tvLeftElbow,
            "rightElbow" to R.id.tvRightElbow,
            "leftWrist" to R.id.tvLeftWrist,
            "rightWrist" to R.id.tvRightWrist,
            "leftHip" to R.id.tvLeftHip,
            "rightHip" to R.id.tvRightHip,
            "leftKnee" to R.id.tvLeftKnee,
            "rightKnee" to R.id.tvRightKnee,
            "neck" to R.id.tvNeck,
            "spine" to R.id.tvSpine
        )

        // Reset all body parts to default
        bodyPartMap.values.forEach { textViewId ->
            val textView = binding.root.findViewById<TextView>(textViewId)
            textView?.let { tv ->
                tv.setBackgroundResource(R.drawable.pain_custom_dot)
                tv.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))

            }
        }

        // Apply highlighting to selected body parts
        highlightedParts.forEach { bodyPart ->
            val textViewId = bodyPartMap[bodyPart]
            textViewId?.let {
                val textView = binding.root.findViewById<TextView>(it)
                textView?.let { tv ->
                    tv.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
                    // Color will be applied in updateBodyPartColors
                }
            }
        }
    }

    private fun updateBodyPartColors(bodyPartColors: Map<String, String>) {
        val bodyPartMap = mapOf(
            "leftShoulder" to R.id.tvLeftShoulder,
            "rightShoulder" to R.id.tvRightShoulder,
            "leftElbow" to R.id.tvLeftElbow,
            "rightElbow" to R.id.tvRightElbow,
            "leftWrist" to R.id.tvLeftWrist,
            "rightWrist" to R.id.tvRightWrist,
            "leftHip" to R.id.tvLeftHip,
            "rightHip" to R.id.tvRightHip,
            "leftKnee" to R.id.tvLeftKnee,
            "rightKnee" to R.id.tvRightKnee,
            "neck" to R.id.tvNeck,
            "spine" to R.id.tvSpine
        )

        bodyPartColors.forEach { (bodyPart, colorHex) ->
            val textViewId = bodyPartMap[bodyPart]
            textViewId?.let {
                val textView = binding.root.findViewById<TextView>(it)
                textView?.let { tv ->
                    val drawable = createCircularDrawable(colorHex)
                    tv.background = drawable
                    tv.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
                }
            }
        }
    }

    private fun setupBodyPartClickListeners() {
        val bodyPartMap = mapOf(
            "leftShoulder" to R.id.tvLeftShoulder,
            "rightShoulder" to R.id.tvRightShoulder,
            "leftElbow" to R.id.tvLeftElbow,
            "rightElbow" to R.id.tvRightElbow,
            "leftWrist" to R.id.tvLeftWrist,
            "rightWrist" to R.id.tvRightWrist,
            "leftHip" to R.id.tvLeftHip,
            "rightHip" to R.id.tvRightHip,
            "leftKnee" to R.id.tvLeftKnee,
            "rightKnee" to R.id.tvRightKnee,
            "neck" to R.id.tvNeck,
            "spine" to R.id.tvSpine
        )

        bodyPartMap.forEach { (bodyPart, textViewId) ->
            val textView = binding.root.findViewById<TextView>(textViewId)
            textView?.setOnClickListener {
                if (viewModel.isBodyPartHighlighted(bodyPart)) {
                    openScoreDetailFragment(bodyPart)
                }
            }
        }
    }

    private fun openScoreDetailFragment(bodyPart: String) {
        sessionID?.let { daumSumData ->
            val scoreDetailFragment =
                getSessionId()?.let { ScoreDetailFragment.newInstance(bodyPart,  it) }
            scoreDetailFragment?.show(parentFragmentManager, ScoreDetailFragment.TAG)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ScoreFragment"
        private const val ARG_DAUM_SUM = "daum_sum"
        private const val ARG_DAUM = "daum"
        fun newInstance(daumSum: DaumSum) = ScoreFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM_SUM, Gson().toJson(daumSum))
            }
        }

        fun newInstance() = ScoreFragment()
    }
}
