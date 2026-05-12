package com.vitalflow.app.ui.home.omnirom.posture_summary.result

import android.app.Dialog
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentPostureSummaryResultBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostureSummaryResultFragment : BottomSheetDialogFragment() {
    private var _binding: FragmentPostureSummaryResultBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PostureSummaryResultViewModel by viewModels()
    private lateinit var adapter: PostureSummaryResultAdapter
    private lateinit var dots: Array<ImageView>

    private var postureDaum: PostureSummaryResponse.PostureDaum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        arguments?.getString(ARG_POSTURE_DATA)?.let {
            postureDaum = Gson().fromJson(it, PostureSummaryResponse.PostureDaum::class.java)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostureSummaryResultBinding.inflate(inflater, container, false)
        binding.viewmodel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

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
        setupDots()
        setCurrentDot(0)
        postureDaum?.let { viewModel.loadPostureData(it) }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setCurrentDot(position)
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener(null)

        binding.bottomNavigation.menu.findItem(R.id.posture_results).isChecked = true
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.posture_results -> {
                    true
                }

                R.id.posture_home -> {
                    postureDaum?.let { data ->
                        PostureSummaryHomeFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureSummaryHomeFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }

                R.id.posture_action -> {
                    postureDaum?.let { data ->
                        PostureSummaryActionPlanFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureSummaryActionPlanFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }

                else -> false
            }
        }

        binding.backButton.setOnClickListener {
            dismiss()
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            val bottomSheet =
                bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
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

    private fun setupViews() {
        adapter = PostureSummaryResultAdapter(requireContext())
        binding.viewPager.adapter = adapter

        viewModel.postureData.observe(viewLifecycleOwner) { updateAdapter() }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingOverlay.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun updateAdapter() {
        val posture = viewModel.postureData.value ?: return

        adapter.submitPostureData(postureDaum = posture)
    }

    private fun setupDots() {
        dots = Array(4) { ImageView(requireContext()) }
        binding.dotsLayout.removeAllViews()
        for (i in 0 until 4) {
            dots[i] = ImageView(requireContext()).apply {
                setImageResource(R.drawable.posture_dot_inactive)
                val params = LinearLayout.LayoutParams(24, 24)
                params.setMargins(12, 0, 12, 0)
                layoutParams = params
            }
            binding.dotsLayout.addView(dots[i])
        }
    }

    private fun setCurrentDot(index: Int) {
        for (i in dots.indices) {
            dots[i].setImageResource(
                if (i == index) R.drawable.posture_dot_active else R.drawable.posture_dot_inactive
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PostureSummaryResultFragment"
        private const val ARG_POSTURE_DATA = "postureData"

        fun newInstance(postureDaum: PostureSummaryResponse.PostureDaum) =
            PostureSummaryResultFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_POSTURE_DATA, Gson().toJson(postureDaum))
                }
            }
    }
}
