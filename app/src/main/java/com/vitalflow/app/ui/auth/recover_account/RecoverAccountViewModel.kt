package com.vitalflow.app.ui.auth.recover_account

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.ForgotPasswordBeam
import com.vitalflow.app.data.model.response.ForgotPasswordResponse
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.isValidEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class RecoverAccountViewModel @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository
) : BaseViewModel() {
    private val _forgotPasswordResponse = MutableLiveData<ForgotPasswordResponse>()
    val forgotPasswordResponse: LiveData<ForgotPasswordResponse> = _forgotPasswordResponse
    val forgotPasswordBeam = ForgotPasswordBeam()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    private val _emailValidationFailed = MutableLiveData<Boolean>()
    val emailValidationFailed: LiveData<Boolean> = _emailValidationFailed

    init {
        viewModelScope.launch {
            userPreferencesManager.inviteCodeFlow.distinctUntilChanged().collectLatest { inviteCodeString ->
                if (!inviteCodeString.isNullOrBlank()) {
                    val inviteCodeResponse =
                        Gson().fromJson(inviteCodeString, InviteCodeResponse::class.java)
                    forgotPasswordBeam.clientId = inviteCodeResponse.id
                }
            }
        }
    }

    fun hitForgotPassword() {
        _emailValidationFailed.value = false

        if (forgotPasswordBeam.email == null) {
            showMessage(application.getString(R.string.email_cannot_be_empty))
            return
        }

        if (!isValidEmail(forgotPasswordBeam.email)) {
            showMessage(application.getString(R.string.enter_valid_email))
            return
        }

        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = makeApiCall { repository.forgotPassword(forgotPasswordBeam) }
                withContext(Dispatchers.Main) {
                    when (response) {
                        is ApiResponse.Success -> {
                            hideProgress()
                            showMessage(response.data.message)
                            _forgotPasswordResponse.postValue(response.data)
                        }

                        is ApiResponse.Error -> {
                            hideProgress()
                            showMessage(application.getString(R.string.enter_valid_email))
                            _emailValidationFailed.value = true
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgress()

                    showMessage(application.getString(R.string.enter_valid_email))
                    _emailValidationFailed.value = true
                }
            }
        }
    }



}
