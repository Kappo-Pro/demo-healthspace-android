package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.databinding.EvaluationDetailsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EvaluatonDetailsFragment() : BaseFragment<EvaluationDetailsFragmentBinding,EvaluationDetailsViewModel>() , EvaluationDetailsAdapter.ItemClickListener{

    override val viewModel: EvaluationDetailsViewModel by viewModels()
    private val adapter by lazy { EvaluationDetailsAdapter(this@EvaluatonDetailsFragment) }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): EvaluationDetailsFragmentBinding {
        return EvaluationDetailsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    @SuppressLint("SetTextI18n", "SuspiciousIndentation")
    private fun init() {
        val painassessmentJson = arguments?.getString("evaluation")
        val gson = Gson()
        val evaluation: EvaluationSession? = gson.fromJson(painassessmentJson, EvaluationSession::class.java)

        viewModel.updateLogic(evaluation)

        with(binding){
            rvEvaluation.adapter = adapter
            val dividerItemDecoration = DividerItemDecoration(rvEvaluation.context, LinearLayoutManager.VERTICAL)
            rvEvaluation.addItemDecoration(dividerItemDecoration)

            ivClose.setOnClickListener {
                findNavControllerSafely()?.popBackStack()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.evaluationDetailsData.observe(viewLifecycleOwner) { painSummaryData ->
            Log.d("EvaluationDetails", "Pain data received: ${painSummaryData?.size}")

            if (painSummaryData != null) {
                adapter.submitList(painSummaryData)
            }
            checkAllDataEmptyAndUpdateUI(
                painSummaryData?.isEmpty() ?: true,
                viewModel.healthSignREsponse.value.isNullOrBlank(),
                viewModel.medicalResponse.value.isNullOrBlank()
            )
        }

        viewModel.healthSignREsponse.observe(viewLifecycleOwner) { healthSignData ->
            checkAllDataEmptyAndUpdateUI(
                viewModel.evaluationDetailsData.value?.isEmpty() ?: true,
                healthSignData.isNullOrBlank(),
                viewModel.medicalResponse.value.isNullOrBlank()
            )
        }

        viewModel.medicalResponse.observe(viewLifecycleOwner) { medicalData ->
            checkAllDataEmptyAndUpdateUI(
                viewModel.evaluationDetailsData.value?.isEmpty() ?: true,
                viewModel.healthSignREsponse.value.isNullOrBlank(),
                medicalData.isNullOrBlank()
            )
        }
    }

    private fun checkAllDataEmptyAndUpdateUI(isPainSummaryEmpty: Boolean, isHealthSignEmpty: Boolean, isMedicalEmpty: Boolean) {
        val allEmpty = isPainSummaryEmpty && isHealthSignEmpty && isMedicalEmpty

        if (allEmpty) {
            binding.cl1.visibility = View.GONE
            binding.rvEvaluation.visibility = View.GONE
            binding.emptyStateLayout.root.visibility = View.VISIBLE

            binding.tvAssociatedPrograms.visibility = View.GONE
            binding.card2.visibility = View.GONE
            binding.tvMedicalHistory.visibility = View.GONE
            binding.card3.visibility = View.GONE
        } else {
            binding.cl1.visibility = if (isPainSummaryEmpty) View.GONE else View.VISIBLE
            binding.rvEvaluation.visibility = if (isPainSummaryEmpty) View.GONE else View.VISIBLE
            binding.emptyStateLayout.root.visibility = View.GONE

            binding.tvAssociatedPrograms.visibility = View.VISIBLE
            binding.card2.visibility = View.VISIBLE

            binding.tvMedicalHistory.visibility = View.VISIBLE
            binding.card3.visibility = View.VISIBLE
        }
    }

    override fun onItemClicked(item: EvaluationDetailsSummary) {
        // Handle item click
    }
}
