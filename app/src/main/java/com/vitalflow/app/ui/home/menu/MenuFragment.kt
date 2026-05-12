package com.vitalflow.app.ui.home.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.MenuFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.showAlertDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MenuFragment : BaseFragment<MenuFragmentBinding, MenuViewModel>() {

    override val viewModel: MenuViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): MenuFragmentBinding {
        return MenuFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        initNavigationButtons()
        observeViewModel()
        setupBackButton()
    }

    private fun setupBackButton() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                findNavController().navigate(
                    R.id.action_menuFragment_to_homeFragment,
                    null,
                    NavOptions.Builder().setPopUpTo(R.id.menuFragment, true).build()
                )
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    private fun initNavigationButtons() {
        with(binding) {
            ivClose.setOnClickListener {
                navigateByAction(MenuFragmentDirections.actionMenuFragmentToHomeFragment())
            }
        }
    }

    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_menuFragment_to_loginFragment)
        }

        viewModel.menuItems.observe(viewLifecycleOwner) { items ->
            if (items != null) {
                val adapter = MenuAdapter(items) { clickedChild ->
                    handleMenuClick(clickedChild)
                }
                binding.recyclerView.adapter = adapter
            }
        }
    }

    private fun handleMenuClick(clickedChild: String) {
        when (clickedChild) {
            "Home" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToHomeFragment())
            "Activity Stream" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToActivityStreamFragment())
            "Evaluation Results" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToEvaluationListFragment())
            "Start Virtual Evaluation" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToPainAssessmentFragment())
            "OmniROM Summary" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToOmniSummaryFragment())
            "OmniROM Captures" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToOmniromCapturesFragment())
            "Program List" -> {
                viewModel.saveLetsmoveNavDetails()
                navigateByAction(MenuFragmentDirections.actionMenuFragmentToLetsmoveFragment())
            }
            "Start Scan" -> {
                viewModel.saveOmniROmNavDetails()
                navigateByAction(MenuFragmentDirections.actionMenuFragmentToOmniRomIntroFragment())
            }
            "Program Summary " -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToProgramLetsmoveFragment())
            "Survey Summary" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToSurveyFragment())
            "List Surveys" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToSurveyListFragment())
            "Posture Summary" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToPostureSummaryFragment())
            "Posture Captures" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToPostureCapturesFragment())
            "Select User" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToUseradminFragment())
            "Logout" -> {
                showAlertDialog(
                    context = requireContext(),
                    title = "Logout",
                    message = "Are you sure you want to logout?",
                    positiveButtonText = "Logout",
                    negativeButtonText = "No",
                    onPositiveClick = { viewModel.hitLogout() }
                )
            }
            "Themes" -> navigateByAction(MenuFragmentDirections.actionMenuFragmentToThemeFragment())
            "Account Delete" -> {
                showAlertDialog(
                    context = requireContext(),
                    title = "Warning",
                    message = "Are you sure you want to delete your account?",
                    positiveButtonText = "Yes",
                    negativeButtonText = "No",
                    onPositiveClick = { viewModel.hitDeleteLogout() }
                )
            }
        }
    }
}

