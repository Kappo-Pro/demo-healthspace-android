package com.vitalflow.app.ui.auth.login_account

import android.text.Editable
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.vitalflow.app.R
import com.vitalflow.app.databinding.FragmentLoginBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import android.view.MotionEvent
import android.widget.EditText
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import com.google.gson.Gson
import com.vitalflow.app.data.datastore.UserPreferencesManager
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.ui.auth.create_account.CreateAccountFragmentDirections
import kotlinx.coroutines.Job
import javax.inject.Inject

fun EditText.setOnDrawableRightClickListener(onClick: () -> Unit) {
    this.setOnTouchListener { _, event ->
        if (event.action == MotionEvent.ACTION_UP) {
            compoundDrawables[2]?.let { drawableRight ->
                val touchAreaStart = width - paddingRight - drawableRight.bounds.width()
                if (event.rawX >= touchAreaStart) {
                    onClick()
                    return@setOnTouchListener true
                }
            }
        }
        false
    }
}

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding, LoginViewModel>() {

    @Inject lateinit var userPreferencesManager: UserPreferencesManager
    private var userPrefJob: Job? = null


    override val viewModel: LoginViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentLoginBinding {
        return FragmentLoginBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
        setupPasswordVisibilityToggle()
        collectUserPreferencesFlows()
    }

    private fun setupPasswordVisibilityToggle() {
        binding.passwordLogin.setOnDrawableRightClickListener {
            val currentMethod = binding.passwordLogin.transformationMethod
            if (currentMethod is PasswordTransformationMethod) {
                binding.passwordLogin.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.passwordLogin.setCompoundDrawablesWithIntrinsicBounds(
                    binding.passwordLogin.compoundDrawables[0],
                    null,
                    AppCompatResources.getDrawable(requireContext(), R.drawable.eye_open),
                    null
                )
            } else {
                binding.passwordLogin.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.passwordLogin.setCompoundDrawablesWithIntrinsicBounds(
                    binding.passwordLogin.compoundDrawables[0],
                    null,
                    AppCompatResources.getDrawable(requireContext(), R.drawable.eye_close),
                    null
                )
            }
            binding.passwordLogin.setSelection(binding.passwordLogin.text?.length ?: 0)
        }
    }

    private fun init() {
        binding.remembermeCheckBox.isChecked = viewModel.isRememberMeChecked.value ?: false
        binding.remembermeCheckBox.setOnCheckedChangeListener { _, isChecked ->
            viewModel.isRememberMeChecked.value = isChecked
            lifecycleScope.launch {
                userPreferencesManager.saveRememberMeState(isChecked)
            }
        }
        binding.loginButton.setOnClickListener {
            userPrefJob?.cancel()
            viewModel.performLogin()
        }
        binding.tvForgotPassword.setOnClickListener {
            navigateByAction(LoginFragmentDirections.actionLoginFragmentToRecoverAccountFragment())
        }
        binding.tvAccount.setOnClickListener {
            navigateByAction(LoginFragmentDirections.actionLoginFragmentToCreateAccountFragment())
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            showError(message)
        }
        viewModel.codeInviteErrorMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                binding.codeinvit.text = Editable.Factory.getInstance().newEditable(message)
                binding.codeinvit.visibility = View.VISIBLE
            } else {
                binding.codeinvit.visibility = View.INVISIBLE
            }
        }
    }

    private fun showError(message: String) {
        binding.errorTextView.visibility = View.VISIBLE
        binding.errorTextView.text = message
    }

    private fun observeViewModel() {
        viewModel.navigateToHome.observe(viewLifecycleOwner) {
            if (it) {
                navigateByAction(LoginFragmentDirections.actionLoginFragmentToSplashFragment())
                viewModel.navigateToHome.postValue(false)
            }
        }
        viewModel.obsSignup.observe(viewLifecycleOwner) {  event ->
            Log.d("userDetails","observer ${event}")


            event.getContentIfNotHandled()?.let { json ->
                navigateByAction(LoginFragmentDirections.actionLoginFragmentToRegisterUpdateFragment(json))
            }
        }
    }

    private fun collectUserPreferencesFlows() {
        userPrefJob =    viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {

                launch {
                    viewModel.loginCodeAndUserDetailsFlow().collectLatest { (loginCodeString, userDetailsString) ->
                        if (!loginCodeString.isNullOrBlank()) {
                            val userDetails = Gson().fromJson(userDetailsString, UserResponse::class.java)
                            if (userDetails!=null){
                                val regBeam = userDetails.toSelectedUserDetails()
                                if (userDetails.functionalGoals.isNullOrEmpty()) {
                                    Log.d("intakesaveddata","data ${viewModel.intakeValues.value}")
                                    val (planType, currentPosition, isCompleted) = viewModel.userPreferencesManager.getThreeValues()
                                    if (isCompleted==true) {
                                        viewModel.saveIntakeValues("null","COMPLETED",true)
                                     //   viewModel.navigateToHome.postValue(true)
                                    }else {

                                       // if (userDetails.data?.firstName.isNullOrEmpty() || userDetails.data?.lastName.isNullOrEmpty() || userDetails.data?.mobilePhone.isNullOrEmpty()
                                         //   || userDetails.data?.birthDate.isNullOrEmpty()
                                            //|| userDetails.data?.imperialWeight == null || userDetails.data?.metricWeight == null
                                            //|| userDetails.data?.imperialHeight == null || userDetails.data?.metricHeight == null
                                        //    ) {
                                        //viewModel.resetNavigationFlags()
                                        viewModel.triggerSignupOnce(Gson().toJson(regBeam))
                                       // viewModel._obsSignup.postValue(null)
                                        //}else {
                                          //  viewModel.saveIntakeValues("null","COMPLETED",true)
                                            //viewModel.navigateToHome.postValue(true)
                                        //}
                                        Log.d("userDetails","user ${regBeam}")
                                    }

                                } else {
                                    val data = userDetails.data

                                    val isBasicInfoMissing =
                                        data?.firstName.isNullOrEmpty() ||
                                                data?.lastName.isNullOrEmpty() ||
                                                data?.birthDate.isNullOrEmpty()

//                                    val isWeightMissing = (
//                                            (data?.imperialWeight == null || data.imperialWeight == 0.0) &&
//                                                    (data?.metricWeight == null || data.metricWeight == 0.0)
//                                            )

                                    val isHeightMissing = (
                                            (data?.imperialHeight == null || data.imperialHeight == 0.0) &&
                                                    (data?.metricHeight == null || data.metricHeight == 0.0)
                                            )
                                    if (isBasicInfoMissing  || isHeightMissing) {
                                         //viewModel.resetNavigationFlags()
                                        if (viewModel.intakeValues.value?.second.equals("COMPLETED")){
                                            viewModel.saveIntakeValues("null","COMPLETED",true)
                                          //  viewModel.navigateToHome.postValue(true)
                                        }
                                        else {
                                            viewModel.triggerSignupOnce(Gson().toJson(regBeam))

                                        }
                                      //   viewModel._obsSignup.postValue(null)
                                    }else {
                                        viewModel.saveIntakeValues("null","COMPLETED",true)
                                      //  viewModel.navigateToHome.postValue(true)
                                    }
                                }
                            }

                        }
                    }
                }

                launch {
                    viewModel.inviteCodeFlow().collectLatest { inviteCodeString ->
                        if (!inviteCodeString.isNullOrBlank()) {
                            val inviteCodeResponse = Gson().fromJson(inviteCodeString, InviteCodeResponse::class.java)
                            viewModel.loginBeam.value?.inviteCode = inviteCodeResponse?.inviteCode
                        }
                    }
                }

                launch {
                    viewModel.loginCredentialsFlow().collectLatest { (email, password) ->
                        viewModel.loginBeam.value = viewModel.loginBeam.value?.apply {
                            this.email = email ?: ""
                            this.password = password ?: ""
                        }
                    }
                }
            }
        }
    }

    fun UserResponse.toSelectedUserDetails(): SelectedUserDetails {
        return SelectedUserDetails(
            id = this.id,
            clientId = null,
            fusionAuthUserId = this.fusionAuthUserId,
            createdAt = this.createdAt,
            updatedAt = null,
            active = this.isActive,
            data = this.data?.let {
                val feet = it.imperialHeight?.toInt() ?: 0
                val inchesDecimal = ((it.imperialHeight ?: 0.0) - feet) * 12
                val inches = inchesDecimal.toInt()
                SelectedUserDetails.UserDataDetails(
                    email = it.email,
                    firstName = it.firstName,
                    fullName = it.fullName,
                    lastName = it.lastName,
                    role = it.role,
                    mobile = it.mobilePhone,
                    gender = it.gender,
                    birthDate = it.birthDate,
                    imperialHeight = it.imperialHeight,
                    imperialWeight = it.imperialWeight,
                    isPregnant = it.isPregnant,
                    metricHeight =it.metricHeight?.toString()?.take(3)?.toDoubleOrNull(),
                    metricWeight = it.metricWeight,
                    consentPolicyRead = it.consentPolicyRead,
                    weight = it.weight,
                    imperialHeightFeet = feet.toDouble(),
                    imperialHeightInches = inches.toDouble()
                )
            }
        )
    }

}

