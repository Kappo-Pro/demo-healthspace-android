package com.vitalflow.app.ui.auth.login_account

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.viewModels
import com.vitalflow.app.R
import com.vitalflow.app.databinding.FragmentInvitecodeBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InviteCodeFragment : BaseFragment<FragmentInvitecodeBinding, InviteViewModel>() {

    override val viewModel: InviteViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentInvitecodeBinding {
        return FragmentInvitecodeBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        observeViewModel()
        binding.root.setOnTouchListener { _, _ ->
            hideKeyboard()
            false
        }

        viewModel.inviteCodeMessage.observe(viewLifecycleOwner) { message ->
            binding.codeinvit.setText(message)

            val errorColor = resources.getColor(R.color.color_FEA3B4)
            val defaultColor = resources.getColor(android.R.color.darker_gray)
            val iconColor = resources.getColor(R.color.color_E31B54)

            if (message.contains("Invalid") || message.contains("not valid")) {
                binding.codeinvit.setTextColor(errorColor)
                binding.codeinvite.setTextColor(iconColor)
                binding.codeinvite.setCompoundDrawableTintList(ColorStateList.valueOf(iconColor))
            } else {
                binding.codeinvit.setTextColor(defaultColor)
                binding.codeinvite.setTextColor(defaultColor)
                binding.codeinvite.setCompoundDrawableTintList(ColorStateList.valueOf(defaultColor))
            }
        }


        binding.sendButton.setOnClickListener {
            if (viewModel.validateInviteCode()) {
                viewModel.hitInviteCode()

            }
        }

    }

    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {shouldNavigate ->
            if (shouldNavigate) {
                navigateByAction(InviteCodeFragmentDirections.actionInviteCodeFragmentToLoginFragment())
                viewModel.onNavigateToLoginComplete()
            }
        }
    }
    private fun hideKeyboard() {
        val inputMethodManager = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocusView = activity?.currentFocus
        currentFocusView?.let {
            inputMethodManager.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }

}

