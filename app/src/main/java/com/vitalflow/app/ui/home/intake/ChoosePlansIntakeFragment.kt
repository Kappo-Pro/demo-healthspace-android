package com.vitalflow.app.ui.home.intake

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.ChooseplansIntakeFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.ui.home.omnirom.intro.OmniRomIntroFragmentDirections
import com.vitalflow.app.utils.Constants.INTAKE_OMNIROM
import com.vitalflow.app.utils.Constants.INTAKE_POSTURE_ANALYSIS
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import com.vitalflow.app.utils.Constants.PRE_EXISTING
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChoosePlansIntakeFragment() : BaseFragment<ChooseplansIntakeFragmentBinding, ChoosePlansIntakeViewModel>() {

    override val viewModel: ChoosePlansIntakeViewModel by viewModels()
    var isSkipCLicked = 0

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): ChooseplansIntakeFragmentBinding {
        return ChooseplansIntakeFragmentBinding.inflate(inflater, container, false)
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
                .setPopUpTo(R.id.choosePlansIntakeFragment, true)
                .build()
            if (viewModel.intakeValues.value?.first.equals("screening")){
                navController.navigate(
                    R.id.action_choosePlansIntakeFragment_to_preconditionsFragment,
                    null,
                    navOptions
                )
            }
            else {
                navController.navigate(
                    R.id.action_choosePlansIntakeFragment_to_spendYourDayFragment,
                    null,
                    navOptions
                )
            }

        }

        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        viewModel.intakeValues.observe(viewLifecycleOwner) { triple ->
            val planType = triple?.first

            binding.tvSkip.visibility =
                if (planType == "screening") View.GONE else View.VISIBLE
        }

        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }

        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }

        binding.btnProceed.setOnClickListener {
            val (planType, currentPosition, isCompleted) = viewModel.intakeValues.value ?: Triple(null, null, null)
            if (currentPosition == "OMNIROM" || isSkipCLicked==1) {
               viewModel.showChooseCameraPostureAnalysisBottomSheet(requireContext())
            } else {
                viewModel.showTimerBottomSheet("9",requireContext())
            }

        }

        binding.tvSkip.setOnClickListener {
            val (planType, currentPosition, isCompleted) = viewModel.intakeValues.value ?: Triple(null, null, null)

            binding.tvSkip.visibility = View.VISIBLE
            if (currentPosition==PRE_EXISTING && isSkipCLicked!=1){
                isSkipCLicked=1
                updatePosturePosition()
            }else {
                  viewModel.getUserDetails()
            }
        }
    }

    private fun updatePosturePosition() {
        with(binding){
            tvTitle.text = resources.getString(R.string.posture_analysis)
            tvDesc.text = resources.getString(R.string.image_scroller_text2)
            ivHuman.setImageResource(R.drawable.women_choose_plans)
        }
    }


    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(ChoosePlansIntakeFragmentDirections.actionChoosePlansIntakeFragmentToLoginFragment())
        }
        viewModel.navigateToOmni.observe(viewLifecycleOwner) { response ->
            viewModel.saveCameraNavDetails()
            navigateByAction(ChoosePlansIntakeFragmentDirections.actionChoosePlansIntakeFragmentToPermissionsFragment(
                INTAKE_OMNIROM
            ))

        }

        viewModel.intakeValues.observe(viewLifecycleOwner) { values ->
            val (planType, currentPosition, isCompleted) = values
            if (currentPosition == "OMNIROM") {
                updatePosturePosition()            }
        }
        viewModel.userDetailsTriggered.observe(viewLifecycleOwner) {
            if (it == true){
                navigateByAction(ChoosePlansIntakeFragmentDirections.actionChoosePlansIntakeFragmentToHomeFragment())
            }
        }

        viewModel.moveToPosture.observe(viewLifecycleOwner) {
            if (it == true){
                isSkipCLicked=1
                updatePosturePosition()
            }
        }

        viewModel.navigateToPostureAnalysis.observe(viewLifecycleOwner) {
            if (it){
                navigateByAction(ChoosePlansIntakeFragmentDirections.actionChoosePlansIntakeFragmentToPermissionsFragment(INTAKE_POSTURE_ANALYSIS))
                viewModel.resetPostureAnalysis()
            }
        }
        }

}
