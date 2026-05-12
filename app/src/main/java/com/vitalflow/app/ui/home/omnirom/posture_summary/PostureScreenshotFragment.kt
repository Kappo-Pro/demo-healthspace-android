package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentPostureScreenshotBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostureScreenshotFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentPostureScreenshotBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PostureScreenshotViewModel by viewModels()
    private lateinit var adapter: PostureScreenshotAdapter
    private var postureDaum: PostureSummaryResponse.PostureDaum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        arguments?.getString(ARG_POSTURE_DATA)?.let {
            postureDaum = Gson().fromJson(it, PostureSummaryResponse.PostureDaum::class.java)
            Log.d(TAG, "Received posture data for ID: ${postureDaum?.id}")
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
        _binding = FragmentPostureScreenshotBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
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
        observeData()
        postureDaum?.let { viewModel.loadPostureAnalytics(it) }

        binding.bottomNavigation.setOnItemSelectedListener(null)

        binding.bottomNavigation.menu.findItem(R.id.screenshot_posture).isChecked = true

        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.results -> {
                    postureDaum?.let { data ->
                        PostureResultFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureResultFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }
                R.id.screenshot_posture -> {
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
        adapter = PostureScreenshotAdapter()

        adapter.setOnScreenshotClickListener { postureAnalytic ->
            openExpandedScreenshot(postureAnalytic)
        }

        binding.ScreenshotRecyclerView.adapter = adapter
        binding.ScreenshotRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.closeButton.setOnClickListener {
            dismiss()
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.scan_results -> {
                    postureDaum?.let { data ->
                        val resultFragment = PostureResultFragment.newInstance(data)
                        resultFragment.show(parentFragmentManager, PostureResultFragment.TAG)
                        dismiss()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun observeData() {
        viewModel.postureAnalytics.observe(viewLifecycleOwner) { analytics ->
            Log.d(TAG, "Received analytics: ${analytics.size}")
            adapter.submitList(analytics)
        }


        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyState.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.ScreenshotRecyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun openExpandedScreenshot(postureAnalytic: PostureSummaryResponse.PostureAnalytic) {
        val expandedFragment = ExpandedPostureScreenshotFragment.newInstance(postureAnalytic)
        expandedFragment.show(parentFragmentManager, ExpandedPostureScreenshotFragment.TAG)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PostureScreenshotFragment"
        private const val ARG_POSTURE_DATA = "postureData"

        fun newInstance(postureDaum: PostureSummaryResponse.PostureDaum) = PostureScreenshotFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_POSTURE_DATA, Gson().toJson(postureDaum))
            }
        }
    }
}
