package com.vitalflow.app.ui.home.intake

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.ChoosePlansFragmentBinding
import com.vitalflow.app.databinding.ChooseplansIntakeFragmentBinding
import com.vitalflow.app.databinding.PreconditionsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChoosePlansFragment() : BaseFragment<ChoosePlansFragmentBinding, ChoosePlansViewModel>() {

    override val viewModel: ChoosePlansViewModel by viewModels()


    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): ChoosePlansFragmentBinding {
        return ChoosePlansFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()

    }



    private fun init() {
       /* fun performBackNavigation() {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.choosePlansFragment, true)
                .build()
            navController.navigate(
                R.id.action_choosePlansFragment_to_registerFragment,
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

        */
        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }
        binding.btnBack.setOnClickListener {
            //performBackNavigation()
            findNavControllerSafely()?.popBackStack()
        }
        binding.btnProceed.setOnClickListener {
            navigateByAction(ChoosePlansFragmentDirections.actionChoosePlansFragmentToPlansFragment())
        }

    }




    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(ChoosePlansFragmentDirections.actionChoosePlansFragmentToLoginFragment())
        }
    }

}
