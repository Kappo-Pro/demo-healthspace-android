package com.vitalflow.app.ui.auth.login_account

import android.app.Application
import android.util.Log
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.LoginBeam
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class InviteViewModel @Inject constructor(private val application: Application,
                                          private val repository: IAuthRepository
) : BaseViewModel() {

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin


    val errorMessage = MutableLiveData<String>()
    val inviteCode: ObservableField<String> = ObservableField("")
    val inviteCodeMessage = MutableLiveData<String>()

    var loginBeam = LoginBeam()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    init {
        Log.d("invite","invite code flow ${userPreferencesManager.inviteCodeFlow}")
        viewModelScope.launch {
           /* userPreferencesManager.inviteCodeFlow.collectLatest { responseString ->
                if (responseString != null) {
                    _navigateToLogin.value = true
                }
            }*/

            userPreferencesManager.userDetailsFlow.distinctUntilChanged().collectLatest { loginResponseString ->
                if (loginResponseString != null) {
                    _navigateToLogin.value = true

                }
            }
        }
    }

    private fun isValidEmail(email: String?): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validateInviteCode(): Boolean {
        val enteredCode = inviteCode.get()?.trim() ?: ""

        if (enteredCode.isEmpty()) {
            inviteCodeMessage.value = application.getString(R.string.invite_code_error)
            return false
        }

//        // Example validation logic (you can customize this)
//        if (!isValidInviteCode(enteredCode)) {
//            inviteCodeMessage.value = application.getString(R.string.invite_code_error)
//            return false
//        }

        return true
    }


    fun hitInviteCode() {
        //    _inviteCodeResponse.value = ApiResponse.Loading
        // Twq59V
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.inviteCode(inviteCode.get()?.trim()) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        response.data?.let { userPreferencesManager.saveInviteCodeResponse(it) }
                        _navigateToLogin.value = true
                    }

                    is ApiResponse.Error -> {
                       hideProgress()
                        inviteCodeMessage.value = application.getString(R.string.invite_code_error)
                        //inviteCodeMessage.value = response.message
                    }
                }
            }
        }

    }

    fun onNavigateToLoginComplete() {
        _navigateToLogin.value = false
    }

}

