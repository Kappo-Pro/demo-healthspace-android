package com.vitalflow.app.ui.auth.login_account

import android.app.Application
import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.beam.LoginBeam
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.Event
import com.vitalflow.app.utils.isValidEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val application: Application,
    private val repository: IAuthRepository
) : BaseViewModel() {

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    val navigateToHome = MutableLiveData<Boolean>()
    val navigateToRegister = MutableLiveData<Boolean>()

    private val _isLoginInProgress = MutableLiveData(false)

    val errorMessage = MutableLiveData<String>()
    val codeInviteErrorMessage = MutableLiveData<SpannableString>()

    val loginBeam = MutableLiveData(LoginBeam())
    val isRememberMeChecked = MutableLiveData(false)

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var registerationBeam = RegisterationBeam()


    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    private val _obsSignup = MutableLiveData<Event<String>>()
    val obsSignup: LiveData<Event<String>> = _obsSignup


    private var hasNavigatedToSignup = false


    fun triggerSignupOnce(json: String) {
        if (!hasNavigatedToSignup) {
            hasNavigatedToSignup = true
            _obsSignup.value = Event(json)
        }
    }

    init {
        hideProgress()
        viewModelScope.launch {
            isRememberMeChecked.value = userPreferencesManager.getRememberMeState()
        }
      loadIntakeValues()
    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
        }
    }

    /** expose flows so Fragment collects them */
    fun loginCodeAndUserDetailsFlow() =
        combine(
            userPreferencesManager.loginCodeFlow.distinctUntilChanged(),
            userPreferencesManager.userDetailsFlow.distinctUntilChanged()
        ) { loginCodeString, userDetailsString ->
            Pair(loginCodeString, userDetailsString)
        }

    fun inviteCodeFlow() = userPreferencesManager.inviteCodeFlow.distinctUntilChanged()
    fun loginCredentialsFlow() = userPreferencesManager.loginCredentialsFlow.distinctUntilChanged()

    private fun setErrorMessage(message: String) {
        val spannableMessage = SpannableString(message)
        val colorFEA3B4 = application.resources.getColor(R.color.color_FEA3B4, application.theme)
        spannableMessage.setSpan(ForegroundColorSpan(colorFEA3B4), 0, message.length, 0)
        spannableMessage.setSpan(StyleSpan(Typeface.BOLD), 0, message.length, 0)
        codeInviteErrorMessage.value = spannableMessage
    }

    fun performLogin() {
        val email = loginBeam.value?.email
        val password = loginBeam.value?.password

        if (email.isNullOrEmpty()) {
            setErrorMessage("Email cannot be empty")
            return
        }
        if (password.isNullOrEmpty()) {
            setErrorMessage("Password cannot be empty")
            return
        }
        if (!isValidEmail(email.trim())) {
            setErrorMessage("Invalid email address")
            return
        }

        hitLogin()
    }

    fun hitLogin() {
        showProgress()
        _isLoginInProgress.value = true

        val currentBeam = loginBeam.value ?: LoginBeam()
        loginBeam.value = currentBeam.apply {
            email = currentBeam.email?.trim() ?: ""
            password = currentBeam.password?.trim() ?: ""
        }

        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.login(loginBeam.value) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        if (isRememberMeChecked.value == true) {
                            loginBeam.value?.email?.let { email ->
                                loginBeam.value?.password?.let { password ->
                                    userPreferencesManager.saveLoginCredentials(email, password)
                                }
                            }
                            userPreferencesManager.saveRememberMeState(true)
                        } else {
                            userPreferencesManager.clearLoginCredentials()
                            userPreferencesManager.saveRememberMeState(false)
                        }
                        response.data.token?.let { userPreferencesManager.saveBearerToken(it) }
                        response.data.refreshToken?.let { userPreferencesManager.saveRefreshToken(it) }
                        userPreferencesManager.saveLoginResponse(response.data)
                        getUserDetails(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg("Incorrect email id or password")
                    }
                }
            }
        }
    }

    fun getUserDetails(loginData: RegisterationResponse) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.getUserDetails(loginData.user?.id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.saveUserDetails(response.data)
                        val userData = response.data
                        val role = response.data?.data?.role

                        if (role == ADMIN || role == SUPER_ADMIN) {
                            saveIntakeValues("null", "COMPLETED", true)
                            return@withContext
                        }

                        // save only regular users details
                        val selectedUserDetails = response.data.toSelectedUserDetails()
                        userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
                        val registerationBeam = userData.toSelectedUserDetails()
                        if (response.data.functionalGoals.isNullOrEmpty()) {


                            userData.data?.password = loginBeam.value?.password

                            //_obsSignup.postValue(Gson().toJson(registerationBeam))
                            resetNavigationFlags()
                           triggerSignupOnce(Gson().toJson(registerationBeam))



                        } else {
                            val data = userData.data

                            val isBasicInfoMissing =
                                data?.firstName.isNullOrEmpty() ||
                                        data?.lastName.isNullOrEmpty() ||
                                        data?.birthDate.isNullOrEmpty()

//                            val isWeightMissing = (
//                                    (data?.imperialWeight == null || data.imperialWeight == 0.0) &&
//                                            (data?.metricWeight == null || data.metricWeight == 0.0)
//                                    )

                            val isHeightMissing = (
                                    (data?.imperialHeight == null || data.imperialHeight == 0.0) &&
                                            (data?.metricHeight == null || data.metricHeight == 0.0)
                                    )

                            if (isBasicInfoMissing || isHeightMissing) {
                                //  _obsSignup.postValue(Gson().toJson(registerationBeam))
                                resetNavigationFlags()
                                triggerSignupOnce(Gson().toJson(registerationBeam))
                            } else {
                                saveIntakeValues("null","COMPLETED",true)

                            }

                        }
                    }
                    is ApiResponse.Error -> hideProgressAndShowMsg(response.message)
                }
            }
        }
    }

    fun resetNavigationFlags() {
        hasNavigatedToSignup = false
    }



    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,

        ) {
        viewModelScope.launch {
            userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
            navigateToHome.value = true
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
