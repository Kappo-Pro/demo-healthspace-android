package com.vitalflow.app.ui.auth.register

import android.app.Application
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.databinding.ObservableField
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.beam.UserDetailsUpdateBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.CommonRepository
import com.vitalflow.app.databinding.LayoutTermsBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.DatePickerUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val application: Application,
    private val repository: AuthRepository,
    private val commonRepository: CommonRepository
) : BaseViewModel() {

    var registerationBeamOBj = RegisterationBeam()
    var updateBeamOBj = UserDetailsUpdateBeam()

//     var _registerationBeam = MutableLiveData<RegisterationBeam>()
//     val registerationBeam: LiveData<RegisterationBeam> = _registerationBeam

    private val _selecteDate = MutableLiveData<String>()
    var selecteDate: LiveData<String> = _selecteDate

    private val _gender = MutableLiveData<String>()
    var gender: LiveData<String> = _gender

    var visiblePreg = MutableLiveData<Boolean>(false)
    var isPregnant = MutableLiveData<Boolean>()
    var isTermsAgrees = MutableLiveData<Boolean>(false)
    var isRegistered = MutableLiveData<Boolean>(false)

    var registeredData = UserResponse()
    val _registerResponse = MutableLiveData<UserResponse>()
    val registerResponse: LiveData<UserResponse> = _registerResponse
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var consentPolicy = application.getString(R.string.terms_conditions_desc)

    var userId = MutableLiveData<String?>("")
    var firstName = MutableLiveData<String>("")
    var lastName = MutableLiveData<String>("")
    var height = MutableLiveData<String>("")
    var weight = MutableLiveData<String>("")
    var measurementSystem: ObservableField<String> = ObservableField("imperial")
    var currentMetricHeight: ObservableField<String> = ObservableField("")
    var currentImperialHeightInches: ObservableField<String> = ObservableField("")
    var currentImperialHeightFeet: ObservableField<String> = ObservableField("")

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    fun selectDate(activity: FragmentActivity) {
        DatePickerUtils.showDatePicker(activity) { selectedDate ->
            registerationBeamOBj.birthDate = selectedDate
            updateBeamOBj.birthDate = selectedDate
            _selecteDate.postValue(selectedDate)
            //registerationBeam.birthDate?.notify()
        }
    }

    fun setGender(gender: String) {
        _gender.postValue(gender)
    }

    fun validate() {
        if (firstName.value.isNullOrBlank()) {
            showMessage(application.getString(R.string.first_name_is_required))
            return
        }

        if (lastName.value.isNullOrBlank()) {
            showMessage(application.getString(R.string.last_name_is_required))
            return
        }

        if (registerationBeamOBj.birthDate.isNullOrEmpty()) {
            showMessage(application.getString(R.string.select_date_of_birth))
            return
        }

        if (registerationBeamOBj.data?.gender == null) {
            showMessage(application.getString(R.string.gender_is_required))
            return
        }

        val system = measurementSystem.get()

        val enteredWeight = weight.value?.toDoubleOrNull()
        if (enteredWeight == null) {
            showMessage(application.getString(R.string.weight_is_required))
            return
        }

        val calculatedMetricWeight: Double
        val calculatedImperialWeight: Double

        if (system == "imperial") {
            if (enteredWeight > 400) {
                showMessage(application.getString(R.string.weight_im_limit))
                return
            }
            calculatedImperialWeight = enteredWeight
            calculatedMetricWeight = enteredWeight * 0.453592
        } else {
            if (enteredWeight > 200) {
                showMessage(application.getString(R.string.weight_me_limit))
                return
            }
            calculatedMetricWeight = enteredWeight
            calculatedImperialWeight = enteredWeight / 0.453592
        }

        val calculatedImperialHeight: Double
        val calculatedMetricHeight: Double

        if (system == "imperial") {

            val feetStr = currentImperialHeightFeet.get()
            val inchesStr = currentImperialHeightInches.get()

            if (feetStr.isNullOrBlank() || inchesStr.isNullOrBlank()) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val feet = feetStr.toIntOrNull()
            val inches = inchesStr.toIntOrNull()

            if (feet == null || feet > 8 || inches == null || inches > 11) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val totalInches = (feet * 12) + inches
            calculatedMetricHeight = totalInches * 2.54
            calculatedImperialHeight = feet + (inches / 100.0)
        } else {

            val cm = currentMetricHeight.get()?.toDoubleOrNull()
            if (cm == null || cm <= 0) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            if (cm > 250) {
                showMessage(application.getString(R.string.height_cm_limit))
                return
            }

            calculatedMetricHeight = cm

            val totalInches = cm / 2.54
            val feet = totalInches.toInt() / 12
            val inches = (totalInches - (feet * 12)).toInt()

            currentImperialHeightFeet.set(feet.toString())
            currentImperialHeightInches.set(inches.toString())
            calculatedImperialHeight = feet + (inches / 100.0)
        }

        registerationBeamOBj.firstName = firstName.value
        registerationBeamOBj.lastName = lastName.value
        registerationBeamOBj.data.measurementSystem = system
        registerationBeamOBj.data.apply {
            imperialHeight = calculatedImperialHeight
            imperialWeight = calculatedImperialWeight
            metricHeight = calculatedMetricHeight
            metricWeight = calculatedMetricWeight
        }

        Log.d("datawereceived", "datawereceived $registerationBeamOBj")

        createAccount()
    }

    fun validateUpdate() {
        if (firstName.value.isNullOrBlank()) {
            showMessage(application.getString(R.string.first_name_is_required))
            return
        }

        if (lastName.value.isNullOrBlank()) {
            showMessage(application.getString(R.string.last_name_is_required))
            return
        }

        if (updateBeamOBj.birthDate.isNullOrEmpty()) {
            showMessage(application.getString(R.string.select_date_of_birth))
            return
        }

        if (updateBeamOBj.gender == null) {
            showMessage(application.getString(R.string.gender_is_required))
            return
        }

        if (isTermsAgrees.value != true) {
            showMessage(application.getString(R.string.to_continue_please_accept_the_terms_and_conditions))
            return
        }

        val system = measurementSystem.get()
        val enteredWeight = weight.value?.toDoubleOrNull()

        if (enteredWeight == null) {
            showMessage(application.getString(R.string.weight_is_required))
            return
        }

        val calculatedMetricWeight: Double
        val calculatedImperialWeight: Double

        if (system == "imperial") {
            if (enteredWeight > 400) {
                showMessage(application.getString(R.string.weight_im_limit))
                return
            }
            calculatedImperialWeight = enteredWeight
            calculatedMetricWeight = enteredWeight * 0.453592
        } else {
            if (enteredWeight > 200) {
                showMessage(application.getString(R.string.weight_me_limit))
                return
            }
            calculatedMetricWeight = enteredWeight
            calculatedImperialWeight = enteredWeight / 0.453592
        }

        val calculatedImperialHeight: Double
        val calculatedMetricHeight: Double

        if (system == "imperial") {

            val feetStr = currentImperialHeightFeet.get()
            val inchesStr = currentImperialHeightInches.get()

            if (feetStr.isNullOrBlank() || inchesStr.isNullOrBlank()) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val feet = feetStr.toIntOrNull()
            val inches = inchesStr.toIntOrNull()

            if (feet == null || feet > 8 || inches == null || inches > 11) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            val totalInches = (feet * 12) + inches
            calculatedMetricHeight = totalInches * 2.54
            calculatedImperialHeight = feet + (inches / 100.0)
        } else {

            val cm = currentMetricHeight.get()?.toDoubleOrNull()
            if (cm == null || cm <= 0) {
                showMessage(application.getString(R.string.height_is_required))
                return
            }

            if (cm > 250) {
                showMessage(application.getString(R.string.height_cm_limit))
                return
            }

            calculatedMetricHeight = cm

            val totalInches = cm / 2.54
            val feet = totalInches.toInt() / 12
            val inches = (totalInches - (feet * 12)).toInt()

            currentImperialHeightFeet.set(feet.toString())
            currentImperialHeightInches.set(inches.toString())
            calculatedImperialHeight = feet + (inches / 100.0)
        }

        updateBeamOBj.firstName = firstName.value
        updateBeamOBj.lastName = lastName.value
        updateBeamOBj.imperialHeight = calculatedImperialHeight
        updateBeamOBj.metricHeight = calculatedMetricHeight
        updateBeamOBj.imperialWeight = calculatedImperialWeight
        updateBeamOBj.metricWeight = calculatedMetricWeight
        updateBeamOBj.measurementSystem = system

        Log.d("datawereceived", "datawereceived $updateBeamOBj")

        updateUser()
    }

    private fun createAccount() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.createAccount(registerationBeamOBj) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        registerationBeamOBj.email?.let { email ->
                            registerationBeamOBj.password?.let { password ->
                                userPreferencesManager.saveLoginCredentials(email, password)
                            }
                        }
                        userPreferencesManager.saveLoginResponse(response.data)

                        Log.d("datawereceived", "datawereceived ${response.data}")

                        response.data.token?.let { userPreferencesManager.saveBearerToken(it) }
                        response.data.refreshToken?.let { userPreferencesManager.saveRefreshToken(it) }

                        isRegistered.postValue(true)
                        getUserDetails(response.data.user?.id, true)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    private fun updateUser() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.updateUser(userId.value, updateBeamOBj) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
//                        userPreferencesManager.saveLoginResponse(response.data)
//
//                        response.data.token?.let { userPreferencesManager.saveBearerToken(it) }
//                        response.data.refreshToken?.let { userPreferencesManager.saveRefreshToken(it) }

                        userPreferencesManager.saveUserDetails(response.data)
                        val role = response.data.data?.role
                        if (role != ADMIN && role != SUPER_ADMIN) {
                            val selectedUserDetails = response.data.toSelectedUserDetails()
                            userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
                        }

                        _registerResponse.postValue(response.data)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun updateValues(beam: RegisterationBeam?) {

        registerationBeamOBj?.email = beam?.email
        updateBeamOBj.email = beam?.email
        registerationBeamOBj.password = beam?.password

        viewModelScope.launch {
            userPreferencesManager.inviteCodeFlow.distinctUntilChanged()
                .collectLatest { responseString ->

                    if (responseString != null) {
                        val response =
                            Gson().fromJson(responseString, InviteCodeResponse::class.java)
                        this@RegisterViewModel.registerationBeamOBj.clientId = response.id
                        this@RegisterViewModel.registerationBeamOBj.confirmPassword = null
                    }
                }
        }
    }

    fun getUserDetails(uId: String?, bool: Boolean) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.getUserDetails(uId) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        //userPreferencesManager.saveLoginResponse(loginData)

                        userPreferencesManager.saveUserDetails(response.data)
                        val role = response.data?.data?.role
                        if (role != ADMIN && role != SUPER_ADMIN) {
                            val selectedUserDetails = response.data.toSelectedUserDetails()
                            userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
                        }

                        userId.postValue(response.data.id)
                        getConsentPolicy()
//                        if (bool) _registerResponse.postValue(response.data)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun getConsentPolicy() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { commonRepository.consentPolicy() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        if (response.data?.content?.isNotEmpty() == true) {
                            consentPolicy = response.data.content
                        }
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun showTermsDialog(context: Context) {
        val dialog = BottomSheetDialog(context, R.style.BottomSheetDialogTheme)
        val popupBinding = LayoutTermsBinding.inflate(LayoutInflater.from(context))

        popupBinding.ivClose.setOnClickListener {
            dialog.cancel()
        }

        popupBinding.tvDesc.text = HtmlCompat.fromHtml(
            consentPolicy, HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        dialog.setContentView(popupBinding.root)

        val bottomSheet =
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val behavior = BottomSheetBehavior.from(bottomSheet!!)

        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = false
        behavior.isDraggable = true
        behavior.isHideable = true

        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

        dialog.show()
    }

    fun hitLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.logout() }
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
            })
    }
}
