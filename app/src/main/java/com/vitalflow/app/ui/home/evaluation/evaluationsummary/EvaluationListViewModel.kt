package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.response.EvaluationResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.EvaluationRepository
import com.vitalflow.app.data.repository.STRRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.formatDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class EvaluationListViewModel  @Inject constructor(
    private val application: Application,
    private val repository: EvaluationRepository,
    private val authRepository: IAuthRepository


): BaseViewModel() {

    private val _evaluationResponse = MutableLiveData<EvaluationResponse?>()
    val evaluationResponse: LiveData<EvaluationResponse?> = _evaluationResponse
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
     var currentPage = 1
     var pageSize = 10
     var total  = 0 // Initialize total to 0
    var userDetailsData = SelectedUserDetails()
    private val _evaluationList = MutableLiveData<MutableList<EvaluationSession>>(mutableListOf())
    val evaluationList: LiveData<MutableList<EvaluationSession>> = _evaluationList
    var counter = 0

    init {
        viewModelScope.launch {
            viewModelScope.launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                    val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                    userDetailsData = userDetails
                    userDetails?.id?.let { getEvaluation(it) }
                }
            }

        }
    }

    private fun getEvaluation(userID: String?) {
        if (counter==0){

            showProgress()
        }
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.getEvaluation(userID,currentPage.toString(),pageSize.toString())}
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        counter++
                        hideProgress()
                        currentPage = response.data.pagination?.currentPage?: 1
                        response.data.data?.forEach { item ->
                            item.createdAt = formatDate(item.createdAt)
                        }
                        total = response.data.pagination?.total?.toInt()?: 0

                        // Add new items to the existing list
                        val currentList = _evaluationList.value?: mutableListOf()
                        currentList.addAll(response.data.data?: listOf())
                        _evaluationList.postValue(currentList)

                        _evaluationResponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        counter++
                        hideProgress()
                        showMessage(response.message)
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        if (currentPage < total) {
            currentPage++
            getEvaluation(userDetailsData.id)
        }
    }

    fun loadPreviousPage() {
        if (currentPage > 1) {
            currentPage--
            getEvaluation(userDetailsData.id)
        }
    }

    fun getUserDetails() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { authRepository.getUserDetails( userDetailsData?.id) }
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
}
