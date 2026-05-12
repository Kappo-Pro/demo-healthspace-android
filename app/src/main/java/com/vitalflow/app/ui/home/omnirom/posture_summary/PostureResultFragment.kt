package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentPostureResultBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostureResultFragment : BottomSheetDialogFragment() {
    private var _binding: FragmentPostureResultBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PostureResultViewModel by viewModels()
    private lateinit var adapter: PostureResultAdapter

    private var postureDaum: PostureSummaryResponse.PostureDaum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        arguments?.getString(ARG_POSTURE_DATA)?.let {
            postureDaum = Gson().fromJson(it, PostureSummaryResponse.PostureDaum::class.java)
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

                if (isTablet()) {
                    behavior.isFitToContents = true
                } else {
                    behavior.isFitToContents = false
                    behavior.expandedOffset = 0
                }
            }
        }

        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostureResultBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setDimAmount(0.5f)
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomSheet = view.parent as View
        val behavior = BottomSheetBehavior.from(bottomSheet)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.isDraggable = false

        val layoutParams = bottomSheet.layoutParams
        layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        bottomSheet.layoutParams = layoutParams

        if (isTablet()) {
            dialog?.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        setupViews()
        postureDaum?.let { viewModel.loadPostureData(it) }

        binding.bottomNavigation.setOnItemSelectedListener(null)

        binding.bottomNavigation.menu.findItem(R.id.results).isChecked = true
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.results -> {
                    true
                }
                R.id.screenshot_posture -> {
                    postureDaum?.let { data ->
                        PostureScreenshotFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureScreenshotFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun isTablet(): Boolean {
        return resources.configuration.screenLayout and
                Configuration.SCREENLAYOUT_SIZE_MASK >=
                Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    private fun setupViews() {
        adapter = PostureResultAdapter()
        binding.exerciseResultsRecyclerView.adapter = adapter

        binding.closeButton.setOnClickListener {
            dismiss()
        }

        viewModel.postureData.observe(viewLifecycleOwner) { data ->
            adapter.submitPostureData(data)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PostureResultFragment"
        private const val ARG_POSTURE_DATA = "postureData"

        fun newInstance(postureDaum: PostureSummaryResponse.PostureDaum) = PostureResultFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_POSTURE_DATA, Gson().toJson(postureDaum))
            }
        }
    }
}
