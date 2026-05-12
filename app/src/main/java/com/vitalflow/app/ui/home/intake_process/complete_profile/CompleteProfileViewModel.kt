package com.vitalflow.app.ui.home.intake_process.complete_profile

import android.app.Application
import android.util.Log
import androidx.databinding.ObservableField
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.CompleteProfileBeam
import com.vitalflow.app.data.model.beam.UserProfileUpdateBeam
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserProfileUpdateResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.CommonRepository
import com.vitalflow.app.data.repository.IntakeProcessRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.DatePickerUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CompleteProfileViewModel @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val commonRepository: CommonRepository,
    private val userRepository: AuthRepository
) : BaseViewModel() {

    var counter = 0
    var completeProfileBeam = CompleteProfileBeam()
    val userResponse = MutableLiveData<SelectedUserDetails?>()

    private val _selectedDate = MutableLiveData<String>()
    var selectedDate: LiveData<String> = _selectedDate
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    private val _navigateToHome = MutableLiveData<Boolean>()

    var height = MutableLiveData<String>("")
    var weight: ObservableField<String> = ObservableField("")
    var measurementSystem: ObservableField<String> = ObservableField("imperial")
    var currentMetricHeight: ObservableField<String> = ObservableField("")
    var currentImperialHeightInches: ObservableField<String> = ObservableField("")
    var currentImperialHeightFeet: ObservableField<String> = ObservableField("")

    var isTermsAgrees = MutableLiveData<Boolean>(false)

    fun selectDate(activity: FragmentActivity) {
        DatePickerUtils.showDatePicker(activity) { selectedDate ->
            completeProfileBeam.birthDate = selectedDate
            _selectedDate.postValue(selectedDate)
        }
    }

    fun validate() {
        if (completeProfileBeam.firstName == null) {
            showMessage(application.getString(R.string.first_name_is_required))
            return
        }

        if (completeProfileBeam.lastName == null) {
            showMessage(application.getString(R.string.last_name_is_required))
            return
        }

        if (completeProfileBeam.birthDate == null) {
            showMessage(application.getString(R.string.select_date_of_birth))
            return
        }

        if (completeProfileBeam.data?.gender == null) {
            showMessage(application.getString(R.string.gender_is_required))
            return
        }

        val system = measurementSystem.get()
        val enteredWeight = weight.get()?.toDoubleOrNull()

        if (enteredWeight == null) {
            showMessage(application.getString(R.string.weight_is_required))
            return
        }


        val (imperialWeight, metricWeight) = if (system == "imperial") {
            val metric = enteredWeight * 0.453592
            Pair(enteredWeight, metric)
        } else {
            val imperial = enteredWeight / 0.453592
            Pair(imperial, enteredWeight)
        }

        val (imperialHeight, metricHeight) = if (system == "imperial") {
            if (currentImperialHeightFeet.get() == null || currentImperialHeightInches.get() == null) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val inchesD = currentImperialHeightInches.get()?.toDoubleOrNull()?.toInt()
            if (inchesD == null || inchesD > 11) {
                showMessage(application.getString(R.string.inches_is_required))
                return
            }


            val feet = currentImperialHeightFeet.get()?.toDoubleOrNull() ?: 0.0
            val inches = currentImperialHeightInches.get()?.toDoubleOrNull() ?: 0.0

            val totalInches = (feet * 12) + inches
            val cm = totalInches * 2.54
            val formattedFeetInches = "${feet.toInt()}.${inches.toInt()}"
            Log.d("feet and inches", "feet and inches $formattedFeetInches")
            val imperialFormatted = String.format("%.2f", feet + (inches / 100.0)).toDouble()
            Pair(formattedFeetInches.toDouble(), cm)
        } else {
            if (currentMetricHeight.get() == null) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }
            val cm = currentMetricHeight.get()?.toDoubleOrNull()
            if (cm == null || cm <= 0) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val totalInches = cm / 2.54
            val feet = totalInches.toInt() / 12
            val inches = (totalInches - (feet * 12)).toInt()

            currentImperialHeightFeet.set(feet.toString())
            currentImperialHeightInches.set(inches.toString())

            val imperialFormatted =
                String.format(Locale.US, "%.2f", feet + (inches / 100.0)).toDouble()

            Pair(imperialFormatted, cm)
        }


        completeProfileBeam.data.imperialHeight = imperialHeight.toLong()
        completeProfileBeam.data.metricHeight = metricHeight.toLong()
        completeProfileBeam.data.imperialWeight = imperialWeight.toLong()
        completeProfileBeam.data.metricWeight = metricWeight.toLong()

        completeProfileBeam.data.measurementSystem = system

        Log.d("datawereceived", "datawereceived $completeProfileBeam")


        // open another page
    }

    fun saveUserDetails(data: UserProfileUpdateResponse) {
        viewModelScope.launch {
            val selectedUserDetails = data.toSelectedUserDetails()
            userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
        }

    }

    fun hitUpdateProfile(updateBeam: UserProfileUpdateBeam) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall {
                commonRepository.updateUserDetails(
                    userResponse.value?.id,
                    updateBeam
                )
            }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        showMessage("Profile is updated")
                        saveUserDetails(response.data)
                        _navigateToHome.postValue(true)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

    private fun getUserDetails(userID: String?) {
        if (counter == 0) {
            showProgress()
        }
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { userRepository.getUserDetails(userID) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        counter++
                        hideProgress()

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

    fun UserProfileUpdateResponse.toSelectedUserDetails(): SelectedUserDetails {
        return SelectedUserDetails(
            id = this.id,
            clientId = null,
            fusionAuthUserId = this.fusionAuthUserId,
            createdAt = this.createdAt,
            updatedAt = null,
            active = this.active,
            data = this.profile?.let {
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
                    metricHeight = it.metricHeight?.toString()?.toDoubleOrNull(),
                    metricWeight = it.metricWeight,
                    consentPolicyRead = it.consentPolicyRead,
                    weight = it.weight,
                    imperialHeightFeet = feet.toDouble(),
                    imperialHeightInches = currentImperialHeightInches.get()?.toDouble()
                )
            }
        )
    }
}
