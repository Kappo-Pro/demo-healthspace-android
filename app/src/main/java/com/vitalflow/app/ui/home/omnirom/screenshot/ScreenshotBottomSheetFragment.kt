package com.vitalflow.app.ui.home.omnirom.screenshot

import ScreenshotAdapter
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
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.FragmentScreenshotBottomSheetBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScreenshotBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentScreenshotBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScreenshotViewModel by viewModels()
    private lateinit var adapter: ScreenshotAdapter
    private var daumSum: DaumSum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        arguments?.getString(ARG_DAUM_SUM)?.let {
            daumSum = Gson().fromJson(it, DaumSum::class.java)
            Log.d("ScreenshotFragment", "Received DaumSum with ${daumSum?.romPatientResults?.size} results")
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

    private fun isTablet(): Boolean {
        return resources.configuration.screenLayout and
                Configuration.SCREENLAYOUT_SIZE_MASK >=
                Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScreenshotBottomSheetBinding.inflate(inflater, container, false)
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

        adapter.submitData(listOfNotNull(daumSum))
        viewModel.loadResults(daumSum)
    }

    private fun setupViews() {
        adapter = ScreenshotAdapter()

        adapter.setOnScreenshotClickListener { screenshotUrl ->
            openExpandedScreenshot(screenshotUrl)
        }

        binding.ScreenshotRecyclerView.adapter = adapter
        binding.ScreenshotRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        binding.closeButton.setOnClickListener {
            dismiss()
        }

        binding.bottomNavigation.selectedItemId = R.id.screenshots

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.scan_results -> {
                    dismiss()
                    true
                }
                R.id.screenshots -> {
                    true
                }
                else -> false
            }
        }
    }

    private fun observeData() {
        viewModel.romPatientResults.observe(viewLifecycleOwner) { romPatientResults ->
            Log.d("ScreenshotBottomSheet", "Received RomPatientResults: ${romPatientResults.size}")
            adapter.submitList(romPatientResults)
        }

        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyState.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.ScreenshotRecyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun openExpandedScreenshot(screenshotUrl: String) {
     /*   val expandedFragment = ExpandedScreenshotBottomSheetFragment.newInstance(screenshotUrl)
        expandedFragment.show(parentFragmentManager, ExpandedScreenshotBottomSheetFragment.TAG)*/
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ScreenshotBottomSheetFragment"
        private const val ARG_DAUM_SUM = "daum_sum"

        fun newInstance(daumSum: DaumSum) = ScreenshotBottomSheetFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM_SUM, Gson().toJson(daumSum))
            }
        }
    }
}
