package com.vitalflow.app.ui.home.intake

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.response.FunctionalGoalsResponse
import com.vitalflow.app.data.model.beam.FunctionalGoalsSaveBeam
import com.vitalflow.app.data.model.response.FunctionalGoalsSaveResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.repository.IntakeProcessRepository
import com.vitalflow.app.data.repository.STRRepository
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
class GoalsViewModel @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val strRepository: STRRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    private val _goalsResponse = MutableLiveData<List<FunctionalGoalsResponse>>()
    val goalsResponse: LiveData<List<FunctionalGoalsResponse>> = _goalsResponse

    private val _goalsSelectionResponse = MutableLiveData<FunctionalGoalsSaveResponse>()
    val goalsSelectionResponse: LiveData<FunctionalGoalsSaveResponse> = _goalsSelectionResponse

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = SelectedUserDetails()

     val selectedGoalsIds = mutableListOf<Int>()

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    var selectedGoalCount = MutableLiveData<Int>(0)


    init {
        viewModelScope.launch {
            userPreferencesManager.selectedUserDetailsFlow
                .distinctUntilChanged()
                .collectLatest { userDetailsString ->
                    if (!userDetailsString.isNullOrEmpty()) {
                        val userDetails = try {
                            Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                        } catch (e: Exception) {
                            null
                        }
                        if (userDetails?.id != null) {
                            userResponse = userDetails
                        }
                    }
                }
        }
        loadIntakeValues()
        getFunctionalGoalsIds()

    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
        }
    }

    fun getFunctionalGoalsIds() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { strRepository.getFunctionalGoals() }

            withContext(Dispatchers.Main) {
                hideProgress()

                when (response) {
                    is ApiResponse.Success -> {
                        val dataList = response.data.data

                        if (!dataList.isNullOrEmpty()) {
                            val idsList = dataList.mapNotNull { it.id }

                            if (idsList.isNotEmpty()) {
                                fetchGoalsByIds(idsList)
                            } else {
                                loadOfflineGoals()
                            }
                        } else {
                            loadOfflineGoals()
                        }
                    }

                    is ApiResponse.Error -> {
                        loadOfflineGoals()
                    }
                }
            }
        }
    }


    private fun loadOfflineGoals() {
        val offlineGoals = OfflineFunctionalGoalsProvider.getStaticGoals()
        _goalsResponse.postValue(offlineGoals)
    }

    private fun fetchGoalsByIds(idsList: List<String>) {

        val allGoals = mutableListOf<FunctionalGoalsResponse>()

        showProgress()
        viewModelScope.launch(Dispatchers.IO) {
            for (id in idsList) {
                val response = makeApiCall { repository.getFunctionalGoalById(id) }
                if (response is ApiResponse.Success) {
                    allGoals.add(response.data)
                }
            }

            withContext(Dispatchers.Main) {
                hideProgress()
                if (allGoals.isNotEmpty()) {
                    _goalsResponse.postValue(allGoals)
                } else {
                    loadOfflineGoals()
                }
            }
        }
    }

    fun saveFunctionalGoals() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val functiongoalsBeam = FunctionalGoalsSaveBeam()
            functiongoalsBeam.functionalGoalsIds =selectedGoalsIds.mapNotNull { it }

            val response = makeApiCall { repository.saveFunctionalGoals(userResponse.id,functiongoalsBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        //getDailyActivityDistribution(response.data)
                        _goalsSelectionResponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun getDailyActivityDistribution(goalsData: FunctionalGoalsSaveResponse) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {

            val response = makeApiCall { repository.getWholeDayActivity(userResponse.id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()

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

