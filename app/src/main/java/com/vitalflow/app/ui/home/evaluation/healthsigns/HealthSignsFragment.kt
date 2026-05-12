package com.vitalflow.app.ui.home.evaluation.healthsigns

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import com.google.gson.Gson
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.databinding.HealthSignsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HealthSignsFragment : BaseFragment<HealthSignsFragmentBinding, HealthSignsViewModel>(), HealthMedicalAdapter.ItemClickListener {

    override val viewModel: HealthSignsViewModel by viewModels()
    private val adapter by lazy { HealthMedicalAdapter(this@HealthSignsFragment) }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): HealthSignsFragmentBinding {
        return HealthSignsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun init() {
        val evaluateRequestJson = arguments?.getString("evaluateRequest")
        val gson = Gson()
        val evaluateRequest: EvaluateRequest? = gson.fromJson(evaluateRequestJson, EvaluateRequest::class.java)

        evaluateRequest?.let { viewModel.setEvaluateRequest(it) }

        evaluateRequest?.healthSigns?.strapiHealthSignsIds?.let { selectedIds ->
            viewModel.setSelectedHealthSigns(selectedIds)
        }

        with(binding) {
            rvHealthSign.adapter = adapter
            rvHealthSign.addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            ivRightArrow.setOnClickListener {

                if (viewModel.healthSignsList.isEmpty()) {

                    showToast("Please select at least one option.")
                } else {


                    val gson = Gson()
                    val data = gson.toJson(viewModel.evaluateRequestData)
                    navigateByAction(HealthSignsFragmentDirections.actionHealthSignsFragmentToMedicalFragment(data))
                }
            }
            ivLeftArrow.setOnClickListener {
                findNavController().popBackStack()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.healthSignResponse.observe(viewLifecycleOwner) { response ->
            if (response.isNullOrEmpty()) {
                binding.rvHealthSign.visibility = View.GONE
                binding.emptyStateLayout.root.visibility = View.VISIBLE
            } else {
                binding.rvHealthSign.visibility = View.VISIBLE
                binding.emptyStateLayout.root.visibility = View.GONE
                adapter.submitList(response)
                adapter.notifyDataSetChanged()
            }
        }
    }

    override fun onItemClicked(item: PainOptionsResponse.PainFactor) {

        viewModel.addOrRemoveHealthSign(item)
    }

}

