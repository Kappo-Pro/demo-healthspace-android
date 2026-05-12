package com.vitalflow.app.ui.home.evaluation.medicalhistory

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
import com.vitalflow.app.data.domain_repository.IEvaluationRepository
import com.vitalflow.app.data.domain_repository.ISTRRepository
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MedicalViewModel @Inject constructor(
    private val application: Application,
    private val evalRepository: IEvaluationRepository,
    private val serApiRepository: ISTRRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    private val _medicalResponse = MutableLiveData<ArrayList<PainOptionsResponse.PainFactor>?>()
    val medicalResponse: LiveData<ArrayList<PainOptionsResponse.PainFactor>?> = _medicalResponse

    val evaluationResponse = MutableLiveData<EvaluationSession?>()
    internal val medicalList = mutableSetOf<Int?>()
    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    var userDetailsData = SelectedUserDetails()

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues
    var evaluateRequest: EvaluateRequest? = null

    init {
        viewModelScope.launch {
            viewModelScope.launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                    val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                    userDetailsData = userDetails
                }
            }

        }

        getMedicalSigns()
        loadIntakeValues()
    }

    fun updateEvaluateRequestData(request: EvaluateRequest) {
        evaluateRequest = request
    }

    fun getMedicalSigns() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { serApiRepository.medicalHistoryOptions() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        markSelectedItems(response.data.data)
                        _medicalResponse.postValue(response.data.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun evaluate() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            Log.d("evaluateRequest","evaluateReq ${evaluateRequest}")
            val response = makeApiCall { evalRepository.evaluate(evaluateRequest) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        evaluationResponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {

                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
            if (values.third!=true){
                values.first?.let { saveIntakeValues(it,"PAIN_ASSESSMENT",false) }
            }
        }
    }

    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,

        ) {
        viewModelScope.launch {
            userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
            getUserDetails()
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

    fun addOrRemoveMedicalSign(item: PainOptionsResponse.PainFactor) {
        Log.d("selectedITem","data ${item?.name}")
        val isNoneOfTheAbove = item?.name.equals("None of the above", ignoreCase = true)

        if (isNoneOfTheAbove) {
            if (medicalList.contains(item.id)) {
                medicalList.remove(item.id) // Remove "None of the above" if clicked again
            } else {
                // Clear other selections and select "None of the above"
                medicalList.clear()
                medicalList.add(item.id)
                _medicalResponse.value?.forEach { it.selected = false } // Unselect all other items
            }
        } else {
            // Remove "None of the above" if any other item is selected
            val noneOfTheAboveId = _medicalResponse.value?.find {
                it?.name.equals("None of the above", ignoreCase = true)
            }?.id

            if (noneOfTheAboveId != null && medicalList.contains(noneOfTheAboveId)) {
                medicalList.remove(noneOfTheAboveId)
            }

            // Toggle selection of the current item
            if (medicalList.contains(item.id)) {
                medicalList.remove(item.id)
            } else {
                medicalList.add(item.id)
            }
        }

        // Update UI
        markSelectedItems(_medicalResponse.value)
        updateEvaluateRequest()
        _medicalResponse.value = _medicalResponse.value?.toList() as ArrayList<PainOptionsResponse.PainFactor>?

        // Force LiveData update
    }

    fun setSelectedMedicalSigns(selectedIds: List<Int?>) {
        medicalList.clear()
        medicalList.addAll(selectedIds)
    }

    private fun markSelectedItems(responseData: ArrayList<PainOptionsResponse.PainFactor>?) {
        responseData?.forEach { medicalSign ->
            medicalSign.selected = medicalList.contains(medicalSign.id)
        }
    }

    fun updateEvaluateRequest() {
        if (evaluateRequest?.medicalHistories == null) {
            evaluateRequest?.medicalHistories = EvaluateRequest.MedicalHistories()
        }
        evaluateRequest?.medicalHistories?.strapiMedicalHistoriesIds = medicalList.toMutableList()
        Log.d("UpdatedEvaluateRequest", "Updated IDs: ${evaluateRequest?.medicalHistories?.strapiMedicalHistoriesIds}")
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

