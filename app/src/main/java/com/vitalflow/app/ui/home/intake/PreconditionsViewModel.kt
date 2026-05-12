package com.vitalflow.app.ui.home.intake

import android.app.Application
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.beam.PlanTypeBeam
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.model.response.PreExistingAgreeResponse
import com.vitalflow.app.data.model.response.PreExistingConditionsResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.IntakeProcessRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.HOME
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PreconditionsViewModel  @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    var isTermsAgrees = MutableLiveData<Boolean>(false)


    private val _conditions = MutableLiveData<PreExistingConditionsResponse>()
    val conditions: LiveData<PreExistingConditionsResponse> = _conditions

    private val _conditionsAgreeResponse = MutableLiveData<PreExistingAgreeResponse>()
    val conditionsAgreeResponse: LiveData<PreExistingAgreeResponse> = _conditionsAgreeResponse


    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = SelectedUserDetails()

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin




    init {
        hitPreExistingConditions()

        viewModelScope.launch {
            userPreferencesManager.selectedUserDetailsFlow
                .distinctUntilChanged()
                .collectLatest { userDetailsString ->
                    if (!userDetailsString.isNullOrEmpty()) {
                        val userDetails = try {
                            Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                        } catch (e: Exception) {
                            Log.e("OmniRomBodyPointsVM", "JSON Parsing Error: ${e.message}", e)
                            null
                        }
                        if (userDetails?.id != null) {
                            userResponse = userDetails
                        }
                    }
                }
        }

        loadIntakeValues()
    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
        }
    }

    fun hitPreExistingConditions() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {

            val response = makeApiCall { repository.preExistingConditions() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _conditions.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                      hideProgress()
                    }
                }
            }
        }
    }


    fun updatePreExistingConditionsStatus() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {

            val response = makeApiCall { repository.updatePreExistingConditionsAgree(userResponse.id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _conditionsAgreeResponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }


    fun hitLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { authRepository.logout() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.clearLoginAndUserDetails()
                        _navigateToLogin.postValue(true)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

}
