package com.vitalflow.app.ui.home.omnirom.results

import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.FragmentScoreDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScoreDetailFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentScoreDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ScoreDetailViewModel by viewModels()
    private lateinit var adapter: ScoreDetailAdapter

    private var bodyPart: String? = null
    private var daumSum: DaumSum? = null
    private var sessionID : String ?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)

        // Get arguments
        arguments?.let { args ->
            bodyPart = args.getString(ARG_BODY_PART)
            sessionID = args.getString(ARG_DAUM_SUM)


        /*    args.getString(ARG_DAUM_SUM)?.let {
                daumSum = Gson().fromJson(it, DaumSum::class.java)
            }*/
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
        _binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_score_detail,
            container,
            false
        )

        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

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

        setupRecyclerView()
        binding.ivBackIcon.setOnClickListener {
            dismiss()
        }
        observeViewModel()

        /*bodyPart?.let { bp ->
            daumSum?.let { ds ->
                viewModel.setBodyPartData(bp, ds)
            }
        }*/
    }

    override fun onResume() {
        super.onResume()

        bodyPart?.let { sessionID?.let { romSessionId -> viewModel.fetchRomSessionData(it,romSessionId) } }

    }
    private fun setupRecyclerView() {
        adapter = ScoreDetailAdapter()
        binding.rvFlexionExtension.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ScoreDetailFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewModel.exerciseDetails.observe(viewLifecycleOwner) { exerciseDetails ->
            adapter.submitList(exerciseDetails)
        }

        viewModel.functionalMobilityTitleResId.observe(viewLifecycleOwner) { titleResId ->
            titleResId?.let {
                binding.tvFunctionalMobility.text = getString(it)
            }
        }

        viewModel.functionalMobilityDescriptionResId.observe(viewLifecycleOwner) { descriptionResId ->
            descriptionResId?.let {
                binding.tvFunctionalMobilityDescription.text = getString(it)
            }
        }

        viewModel.functionalMobilityColor.observe(viewLifecycleOwner) { color ->
            color?.let {
                binding.tvFunctionalMobility.setBackgroundColor(it)
            }
        }

        // Observe functional mobility drawable
        viewModel.functionalMobilityDrawable.observe(viewLifecycleOwner) { drawable ->
            drawable?.let {
                binding.tvFunctionalMobility.setBackgroundResource(it)
            }
        }

        // Observe average score drawable
        viewModel.averageScoreDrawable.observe(viewLifecycleOwner) { drawable ->
            drawable?.let {
                binding.tvAverageScoreValue.setBackgroundResource(it)
            }
        }

        viewModel.showProgress.observe(viewLifecycleOwner) { showProgress->

            if (showProgress) {
                binding.svScoreDetail.visibility = View.GONE
            } else {
                binding.svScoreDetail.visibility = View.VISIBLE
            }
        }
    }

    private fun isTablet(): Boolean {
        return resources.configuration.screenLayout and
                Configuration.SCREENLAYOUT_SIZE_MASK >=
                Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ScoreDetailFragment"
        private const val ARG_BODY_PART = "body_part"
        private const val ARG_DAUM_SUM = "daum_sum"

        fun newInstance(bodyPart: String, sessionId: String) = ScoreDetailFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_BODY_PART, bodyPart)
                putString(ARG_DAUM_SUM, sessionId)
            }
        }
    }
}
