package com.vitalflow.app.ui.home.omnirom.results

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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.FragmentOmniRomResultsBinding
import com.vitalflow.app.ui.auth.omnirom.ExerciseResultsAdapter
import com.vitalflow.app.ui.home.omnirom.screenshot.ScreenshotBottomSheetFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniRomResultsFragment : BottomSheetDialogFragment() {
    private var _binding: FragmentOmniRomResultsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OmniRomResultsViewModel by viewModels()
    private lateinit var adapter: ExerciseResultsAdapter
    private var daumSum: DaumSum? = null
    private var romSessionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)

        // Handle both cases - DaumSum object or ROM session ID
        arguments?.getString(ARG_DAUM_SUM)?.let {
            daumSum = Gson().fromJson(it, DaumSum::class.java)
        }

        arguments?.getString(ARG_ROM_SESSION_ID)?.let {
            romSessionId = it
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
        _binding = FragmentOmniRomResultsBinding.inflate(inflater, container, false)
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

        // Process data based on what we have
        daumSum?.let { existingDaumSum ->
            Log.d("OmniRomResults", "Setting existing DaumSum directly on adapter")
            // Set DaumSum on adapter first
            adapter.setDaumSum(existingDaumSum)
            // Then process session data
            viewModel.processSessionData(existingDaumSum)
        } ?: romSessionId?.let { sessionId ->
            Log.d("OmniRomResults", "Fetching ROM session data for ID: $sessionId")
            viewModel.fetchRomSessionData(sessionId)
        }

        binding.bottomNavigation.selectedItemId = R.id.scan_results

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.screenshots -> {
                    // Use the current daumSum (either passed or fetched)
                    val currentDaumSum = daumSum ?: viewModel.romSessionData.value
                    currentDaumSum?.let {
                        ScreenshotBottomSheetFragment.newInstance(it).show(
                            parentFragmentManager,
                            ScreenshotBottomSheetFragment.TAG
                        )
                    }
                    false
                }
                R.id.scan_results -> {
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
        adapter = ExerciseResultsAdapter()
        binding.exerciseResultsRecyclerView.adapter = adapter

        binding.closeButton.setOnClickListener {
            dismiss()
        }
    }

    private fun observeData() {
        viewModel.romSessionData.observe(viewLifecycleOwner) { fetchedDaumSum ->
            fetchedDaumSum?.let {
                daumSum = it
                adapter.setDaumSum(it)
                viewModel.processSessionData(it)
            }
        }

        viewModel.exercises.observe(viewLifecycleOwner) { exercises ->
            daumSum?.let { currentDaumSum ->
                adapter.setDaumSum(currentDaumSum)
            }
            adapter.submitList(ArrayList(exercises))
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "OmniRomResultsFragment"
        private const val ARG_DAUM_SUM = "daum_sum"
        private const val ARG_ROM_SESSION_ID = "rom_session_id"

        fun newInstance(daumSum: DaumSum) = OmniRomResultsFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM_SUM, Gson().toJson(daumSum))
            }
        }

        fun newInstance(romSessionId: String) = OmniRomResultsFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_ROM_SESSION_ID, romSessionId)
            }
        }
    }
}
