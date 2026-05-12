package com.vitalflow.app.ui.home.intake

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.text.HtmlCompat
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.HomeFragmentBinding
import com.vitalflow.app.databinding.PreconditionsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PreconditionsFragment() : BaseFragment<PreconditionsFragmentBinding, PreconditionsViewModel>() {

    override val viewModel: PreconditionsViewModel by viewModels()


    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): PreconditionsFragmentBinding {
        return PreconditionsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()

    }


    private fun init() {
        fun performBackNavigation() {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.preconditionsFragment, true)
                .build()
            navController.navigate(
                R.id.action_preconditionsFragment_to_plansFragment,
                null,
                navOptions
            )
        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }
            binding. ivAgree.setOnClickListener {
            viewModel.isTermsAgrees.value = viewModel.isTermsAgrees.value!= true
        }
        binding.btnProceed.setOnClickListener {
            if (viewModel.isTermsAgrees.value==false){
                viewModel.showMessage(getString(R.string.please_agree_terms_conditions))
                return@setOnClickListener
            }
          viewModel.updatePreExistingConditionsStatus()
        }

        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }

    }




    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(PreconditionsFragmentDirections.actionPreconditionsFragmentToLoginFragment())
        }
        viewModel.conditions.observe(viewLifecycleOwner) {
            if (it.id?.isNotEmpty() == true){
                binding.tvLongDesc.text = HtmlCompat.fromHtml(
                    it.description ?: "0",
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                )
            }
        }

        viewModel.conditionsAgreeResponse.observe(viewLifecycleOwner) { response ->
            if (response.id?.isNotEmpty() == true) {
                val (planType, currentPosition, isCompleted) = viewModel.intakeValues.value ?: Triple(null, null, null)
                if (planType == "screening") {
                    navigateByAction(PreconditionsFragmentDirections.actionPreconditionsFragmentToChoosePlansIntakeFragment())
                } else {
                    navigateByAction(PreconditionsFragmentDirections.actionPreconditionsFragmentToGoalsFragment())
                }
            }
        }

    }

}
