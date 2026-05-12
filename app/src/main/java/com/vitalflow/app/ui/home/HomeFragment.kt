package com.vitalflow.app.ui.home

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import com.vitalflow.app.R
import com.vitalflow.app.databinding.HomeFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import com.vitalflow.app.utils.getThemedColor
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment() : BaseFragment<HomeFragmentBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by viewModels()
    private var exitDialog: AlertDialog? = null

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
        setupBackPressedCallback()
    }

    private fun init() {

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                requireActivity().finish()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)


        with(binding) {

            flProfile.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToProfileupdateFragment())
            }
            btnActivity.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToActivityStreamFragment())
            }

            btnVirtualEvaluation.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToPainAssessmentFragment())
            }

            ivMenu.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToMenuFragment())
            }

            ivLogout.setOnClickListener {
                viewModel.hitLogout()
            }

            btnOmniRom.setOnClickListener {
                viewModel.saveOmniROmNavDetails()
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToOmniRomIntroFragment())
            }
            btnLetsMove.setOnClickListener {
                viewModel.saveLetsmoveNavDetails()
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToLetsmoveFragment())
            }
            btnSurvey.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToSurveyFragment())
            }

            btnSwitchUser.setOnClickListener {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToUseradminFragment())
            }
            btnPostureAnalysis.setOnClickListener {
                viewModel.showChooseCameraPostureAnalysisBottomSheet(requireContext())
            }
        }
    }

    private fun setupBackPressedCallback() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showExitConfirmationDialog()
                }
            }
        )
    }

    private fun showExitConfirmationDialog() {
        exitDialog?.dismiss()

        val positiveColor = context?.getThemedColor(R.attr.btnDefault)
        val negativeColor = context?.getThemedColor(R.attr.btnDefault)

        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Exit App")
            .setMessage("Are you sure you want to exit?")
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                requireActivity().finish()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }

        exitDialog = builder.create()
        exitDialog?.show()

        positiveColor?.let {
            exitDialog?.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(it)
        }

        negativeColor?.let {
            exitDialog?.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(it)
        }
    }


    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(HomeFragmentDirections.actionHomeFragmentToLoginFragment())
        }
        viewModel.navigateToUserAdmin.observe(viewLifecycleOwner) {
            if (it) {
                navigateByAction(HomeFragmentDirections.actionHomeFragmentToUseradminFragment())
                viewModel.resetSelectUserNavigation()
            }
        }

        viewModel.navigateToPostureAnalysis.observe(viewLifecycleOwner) {
            if (it) {
                navigateByAction(
                    HomeFragmentDirections.actionHomeFragmentToPermissionsFragment(
                        POSTURE_ANALYSIS
                    )
                )
                viewModel.resetPostureAnalysis()
            }
        }

    }

    override fun onDestroyView() {
        exitDialog?.dismiss()
        exitDialog = null
        super.onDestroyView()
    }
}
