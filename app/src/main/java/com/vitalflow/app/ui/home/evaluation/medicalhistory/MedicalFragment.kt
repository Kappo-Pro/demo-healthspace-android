package com.vitalflow.app.ui.home.evaluation.medicalhistory

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.databinding.MedicalHistoryFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.evaluation.evaluationsummary.EvaluatonListFragmentDirections
import com.vitalflow.app.ui.home.evaluation.healthsigns.HealthMedicalAdapter
import com.vitalflow.app.utils.Constants.SESSION_ID
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MedicalFragment() : BaseFragment<MedicalHistoryFragmentBinding, MedicalViewModel>(), HealthMedicalAdapter.ItemClickListener {

    override val viewModel: MedicalViewModel by viewModels()
    private val adapter by lazy { HealthMedicalAdapter(this@MedicalFragment) }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): MedicalHistoryFragmentBinding {
        return MedicalHistoryFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }



    private fun init() {
        val evaluateRequestJson = arguments?.getString("evaluateRequest")
        val gson = Gson()
        val evaluateRequest: EvaluateRequest? = gson.fromJson(evaluateRequestJson, EvaluateRequest::class.java)
        Log.d("evaluateRequest", "evaluateRequesthealth22 ${evaluateRequest}")

        evaluateRequest?.let { viewModel.updateEvaluateRequestData(it) }

        // Pass the selected health sign ids to the ViewModel for processing
        evaluateRequest?.medicalHistories?.strapiMedicalHistoriesIds?.let { selectedIds ->
            viewModel.setSelectedMedicalSigns(selectedIds)
        }

        with(binding) {
            rvHealthSign.adapter = adapter
            rvHealthSign.addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            tvDone.setOnClickListener {

                if (viewModel.medicalList.isEmpty()) {
                    viewModel.showMessage(getString(R.string.please_select_at_least_one_option))
                } else {
                    viewModel.evaluate()
                }
            }

            ivLeftArrow.setOnClickListener {
                findNavController().popBackStack()
            }
        }
    }


    private fun observeViewModel() {
        viewModel.medicalResponse.observe(viewLifecycleOwner) { response ->
            val isEmpty = response.isNullOrEmpty()
            binding.rvHealthSign.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.emptyStateLayout.root.visibility = if (isEmpty) View.VISIBLE else View.GONE

            adapter.submitList(response)
            adapter.notifyDataSetChanged()
        }

        viewModel.evaluationResponse.observe(viewLifecycleOwner) {
            if (viewModel.intakeValues.value?.third!=true){
                navigateByAction(MedicalFragmentDirections.actionMedicalFragmentToGoalsFragment())
            } else {
                val bundle = Bundle().apply {
                    putString(SESSION_ID, viewModel.evaluationResponse.value?.id ?: "")
                }
                val action = MedicalFragmentDirections.actionMedicalFragmentToEvaluationListFragment()
                findNavControllerSafely()?.navigate(action.actionId, bundle)
            }
        }
    }

    override fun onItemClicked(item: PainOptionsResponse.PainFactor) {
        viewModel.addOrRemoveMedicalSign(item)
    }

}
