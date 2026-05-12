package com.vitalflow.app.ui.auth.recover_account

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.databinding.RecoverAccountFragmentBinding
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecoverAccountFragment() : BaseFragment<RecoverAccountFragmentBinding,RecoverAccountViewModel>() {
    override val viewModel: RecoverAccountViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): RecoverAccountFragmentBinding {
        return RecoverAccountFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {
        with(binding){
            tvGoBackTo.setOnClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            tvLogin.setOnClickListener {
                navigateByAction(RecoverAccountFragmentDirections.actionRecoverAccountFragmentToLoginFragment())
            }
            btnRecover.setOnClickListener {
                viewModel?.hitForgotPassword()
            }
            btnBack.setOnClickListener {
                findNavControllerSafely()?.popBackStack()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.forgotPasswordResponse.observe(viewLifecycleOwner) {
            findNavController().popBackStack()
        }
        viewModel.emailValidationFailed.observe(viewLifecycleOwner) { failed ->
            if (failed) {
            }
        }
    }
}
