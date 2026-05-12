package com.vitalflow.app.ui.home.evaluation.intro

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.FragmentEvaluationBinding
import com.vitalflow.app.ui.base.BaseFragment

class EvaluationFragment : BaseFragment<FragmentEvaluationBinding, EvaluationViewModel>() {

    override val viewModel: EvaluationViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentEvaluationBinding {
        return FragmentEvaluationBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        binding.imageSlider.adapter = viewModel.imageViewAdapter
        binding.evaluationButton.setOnClickListener {
            findNavController().navigate(R.id.action_evaluationFragment_to_painAssessmentFragment)
        }
    }
}

