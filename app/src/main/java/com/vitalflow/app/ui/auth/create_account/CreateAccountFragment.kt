package com.vitalflow.app.ui.auth.create_account

import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.CreateAccountFragmentBinding
import com.vitalflow.app.ui.auth.login_account.setOnDrawableRightClickListener
import com.vitalflow.app.ui.base.BaseFragment

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreateAccountFragment() : BaseFragment<CreateAccountFragmentBinding,CreateAccountViewModel>() {

    override val viewModel: CreateAccountViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): CreateAccountFragmentBinding {
        return CreateAccountFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

        with(binding){
            btnBack?.setOnClickListener {
                navigateByAction(CreateAccountFragmentDirections.actionCreateAccountFragmentToLoginFragment())
            }
            tvAlryAcnt.setOnClickListener {
             findNavController().popBackStack()
            }
            tvLogin.setOnClickListener {
                navigateByAction(CreateAccountFragmentDirections.actionCreateAccountFragmentToLoginFragment())
            }


          etPassword.setOnDrawableRightClickListener {
                val currentTransformationMethod =etPassword.transformationMethod
                if (currentTransformationMethod is PasswordTransformationMethod) {
                    etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                    etPassword.setCompoundDrawablesWithIntrinsicBounds(
                        etPassword.compoundDrawables[0],
                        null,
                        resources.getDrawable(R.drawable.eye_open, null),
                        null
                    )
                } else {
                    // Hide password
                    etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                    etPassword.setCompoundDrawablesWithIntrinsicBounds(
                        etPassword.compoundDrawables[0],
                        null,
                        resources.getDrawable(R.drawable.eye_close, null),
                        null
                    )
                }
              etPassword.setSelection(etPassword.text?.length ?: 0)
            }
        }
        binding.btnCreateAccount.setOnClickListener {
            viewModel.validate()
        }


    }

    private fun observeViewModel() {
        viewModel._obsSignup.observe(viewLifecycleOwner) {
            if (!it.isNullOrEmpty()){

                navigateByAction(CreateAccountFragmentDirections.actionCreateAccountFragmentToRegisterFragment(it))
                viewModel._obsSignup.postValue(null)
            }
        }

        viewModel.registerResponse.observe(viewLifecycleOwner) {
        }

    }

}
