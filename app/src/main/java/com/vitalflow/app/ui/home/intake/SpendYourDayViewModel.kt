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
import com.vitalflow.app.data.model.response.OmniROMProgramResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.model.response.WholeDayActivityResponse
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
class SpendYourDayViewModel  @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    val _isAdvanceVisible = MutableLiveData<Boolean>(false)
    val isAdvanceVisible: LiveData<Boolean> = _isAdvanceVisible


    val _wholeDayREsponse = MutableLiveData<WholeDayActivityResponse?>()
    val wholeDayREsponse: LiveData<WholeDayActivityResponse?> = _wholeDayREsponse

    val wholeDayActivityResponse = WholeDayActivityResponse()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = SelectedUserDetails()

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

  private  val _userDetailsTriggered = MutableLiveData<Boolean?>()
    val userDetailsTriggered: LiveData<Boolean?> = _userDetailsTriggered

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    private val _totalHrs = MutableLiveData<Int>()
    val totalHrs: LiveData<Int> = _totalHrs


    init {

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

    fun hitWholeDayActivity() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {

            val response = makeApiCall { repository.postWholeDayActivity(userResponse.id,wholeDayActivityResponse) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _wholeDayREsponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun updateTotalHours(hrs: Int) {
        _totalHrs.postValue(hrs)
    }

    fun getUserDetails() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { authRepository.getUserDetails( userResponse?.id) }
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
                        _intakeValues.value?.first?.let { saveIntakeValues(it,"COMPLETED",true) }

                    }
                    is ApiResponse.Error -> hideProgressAndShowMsg(response.message)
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

    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,

        ) {
        viewModelScope.launch {
            userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
            _userDetailsTriggered.postValue(true)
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
