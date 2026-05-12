package com.vitalflow.app.ui.auth.create_account

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.isValidEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CreateAccountViewModel @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository
) : BaseViewModel() {

    private val _inviteCodeResponse = MutableLiveData<InviteCodeResponse?>()
    val inviteCodeResponse: LiveData<InviteCodeResponse?> = _inviteCodeResponse

    private val _registerResponse = MutableLiveData<RegisterationResponse?>()
    val registerResponse: LiveData<RegisterationResponse?> = _registerResponse

    val _obsSignup: MutableLiveData<String> = MutableLiveData()
    var registerationBeam = RegisterationBeam()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    init {
        viewModelScope.launch {

            val responseString = userPreferencesManager.inviteCodeFlow
                .filter { !it.isNullOrBlank() }
                .first()
            if (responseString != null) {
                val response = Gson().fromJson(responseString, InviteCodeResponse::class.java)
                registerationBeam.clientId = response.id
            }
        }
    }

    fun validate() {
        if (registerationBeam.email == null) {
            showMessage(application.getString(R.string.email_cannot_be_empty))
            return
        }
        if (!isValidEmail(registerationBeam.email)) {
            showMessage(application.getString(R.string.enter_valid_email))
            return
        }
        if (registerationBeam.password == null) {
            showMessage(application.getString(R.string.password_cannot_be_empty))
            return
        }
        if (registerationBeam.confirmPassword == null) {
            showMessage(application.getString(R.string.confirm_password_cannot_be_empty))
            return
        }
        if (registerationBeam.confirmPassword != registerationBeam.password) {
            showMessage(application.getString(R.string.passwords_are_not_matching))
            return
        }
        val gson = Gson()
        val json = gson.toJson(registerationBeam)
        _obsSignup.postValue(json)
        //createAccount()
    }

    private fun createAccount() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.createAccount(registerationBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        registerationBeam.email?.let { email ->
                            registerationBeam.password?.let { password ->
                                userPreferencesManager.saveLoginCredentials(email, password)
                            }
                        }
                        userPreferencesManager.saveLoginResponse(response.data)

                        response.data.token?.let { userPreferencesManager.saveBearerToken(it) }
                        response.data.refreshToken?.let { userPreferencesManager.saveRefreshToken(it) }



                        getUserDetails(response.data)

                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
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
                        val role = response.data?.data?.role
                        if (role != ADMIN && role != SUPER_ADMIN) {
                            val selectedUserDetails = response.data.toSelectedUserDetails()
                            userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
                        }


                        val gson = Gson()
                        val json = gson.toJson(registerationBeam)
                        _obsSignup.postValue(json)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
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
                    metricHeight = it.metricHeight?.toString()?.take(3)?.toDoubleOrNull(),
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
