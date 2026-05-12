package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.util.Log
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentExpandedPostureScreenshotBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExpandedPostureScreenshotFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentExpandedPostureScreenshotBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpandedPostureScreenshotViewModel by viewModels()
    private var postureAnalytic: PostureSummaryResponse.PostureAnalytic? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        // Get the PostureAnalytic object from arguments using Gson
        arguments?.getString(ARG_POSTURE_ANALYTIC)?.let {
            postureAnalytic = Gson().fromJson(it, PostureSummaryResponse.PostureAnalytic::class.java)
            Log.d(TAG, "Received posture analytic data with URL: ${postureAnalytic?.screenshot}")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            val bottomSheet = bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.peekHeight = resources.displayMetrics.heightPixels
                it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                it.requestLayout()
            }
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpandedPostureScreenshotBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setDimAmount(0.8f) // Darker dim for fullscreen image viewing
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        postureAnalytic?.let { viewModel.setPostureAnalytic(it) }
        observeData()
    }

    private fun setupViews() {
        binding.closeButton.setOnClickListener {
            dismiss()
        }
    }

    private fun observeData() {
        viewModel.postureAnalytic.observe(viewLifecycleOwner) { analytic ->
            analytic?.let {
                Glide.with(requireContext())
                    .load(it.screenshot)
                    .into(binding.expandedImage)
                Log.d(TAG, "Loading image: ${it.screenshot}")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ExpandedPostureScreenshotFragment"
        private const val ARG_POSTURE_ANALYTIC = "postureAnalytic"

        fun newInstance(postureAnalytic: PostureSummaryResponse.PostureAnalytic) = ExpandedPostureScreenshotFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_POSTURE_ANALYTIC, Gson().toJson(postureAnalytic))
            }
        }
    }
}
