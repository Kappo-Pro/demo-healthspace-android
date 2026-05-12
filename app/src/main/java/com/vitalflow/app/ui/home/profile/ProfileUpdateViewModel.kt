package com.vitalflow.app.ui.home.profile


import android.app.Application
import android.content.Context
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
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
import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.beam.UserProfileUpdateBeam
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserProfileUpdateResponse
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.AuthRepository
import com.vitalflow.app.data.repository.CommonRepository
import com.vitalflow.app.databinding.ItemResetPasswordDialogBinding
import com.vitalflow.app.databinding.LayoutTermsBinding
import com.vitalflow.app.ui.auth.login_account.setOnDrawableRightClickListener
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.DatePickerUtils
import com.vitalflow.app.utils.isValidEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class ProfileUpdateViewModel  @Inject constructor(
    private val application: Application,
    private val repository: CommonRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager


    private val _selecteDate = MutableLiveData<String>()
    var selecteDate : LiveData<String> = _selecteDate
    var isTermsAgrees = MutableLiveData<Boolean>(true)

    val userResponse = MutableLiveData<SelectedUserDetails?>()
    var profileUpdateBeam = UserProfileUpdateBeam()

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    private val _navigateToHome = MutableLiveData<Boolean>()
    val navigateToHome: LiveData<Boolean> = _navigateToHome

    var dob: ObservableField<String> = ObservableField("")
    var weight = MutableLiveData<String>("")
    var measurementSystem: ObservableField<String> = ObservableField("imperial")
    var currentMetricHeight: ObservableField<String> = ObservableField("")
    var currentImperialHeightInches: ObservableField<String> = ObservableField("")
    var currentImperialHeightFeet: ObservableField<String> = ObservableField("")
    var userDetails: UserResponse? = null
    var consentPolicy = application.getString(R.string.terms_conditions_desc)

    init {
        viewModelScope.launch {
            combine(
                userPreferencesManager.userDetailsFlow.distinctUntilChanged(),
                userPreferencesManager.selectedUserDetailsFlow.distinctUntilChanged()
            ) { userDetailsString, selectedUserDetailsString ->
                Pair(userDetailsString, selectedUserDetailsString)
            }.collectLatest { (userDetailsString, selectedUserDetailsString) ->
                 userDetails = Gson().fromJson(userDetailsString, UserResponse::class.java)

                val isAdmin = userResponse.value?.data?.role == ADMIN || userResponse.value?.data?.role == SUPER_ADMIN

                val storedUserDetails = Gson().fromJson(selectedUserDetailsString, SelectedUserDetails::class.java)
                val selectedUserDetails = getUserDetails(storedUserDetails?.id)

                if ((isAdmin && selectedUserDetails?.data != null && storedUserDetails?.data != null) || (storedUserDetails?.data != null && selectedUserDetails?.data != null && userDetails?.data!=null)) {
                    userResponse.postValue(storedUserDetails)
                    dob.set(selectedUserDetails.data.birthDate)
                    selectedUserDetails.data.weight?.firstOrNull()?.let { weightEntry ->

                        weight.postValue(weightEntry.imperialWeight?.roundToInt()?.toString() ?: "")


                        //currentMetricWeight.set(weightEntry.metricWeight?.toString() ?: "")
                    }

                    val imperialHeight = selectedUserDetails.data.imperialHeight?.toString()

                    if (!imperialHeight.isNullOrEmpty() && imperialHeight.contains(".")) {
                        val parts = imperialHeight.split(".")
                        val feetPart = parts.getOrNull(0) ?: ""
                        val inchPart = parts.getOrNull(1) ?: ""

                        currentImperialHeightFeet.set(feetPart)
                        currentImperialHeightInches.set(inchPart)
                    } else {

                        currentImperialHeightFeet.set(imperialHeight ?: "")
                        currentImperialHeightInches.set("")
                    }

                    currentMetricHeight.set(selectedUserDetails.data.metricHeight?.roundToInt()?.toString() ?: "")
                }

            }
        }
        getConsentPolicy()
    }

    fun selectDate(activity: FragmentActivity) {
        DatePickerUtils.showDatePicker(activity) { selectedDate ->
            profileUpdateBeam.birthDate = selectedDate
         //   _selecteDate.postValue(selectedDate)
            dob.set(selectedDate)
            //registerationBeam.birthDate?.notify()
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

        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        val behavior = BottomSheetBehavior.from(bottomSheet!!)

        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = false
        behavior.isDraggable = true
        behavior.isHideable = true

        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

        dialog.show()
    }

    fun showResetPasswordDialog(context: Context) {
        val popupBinding = ItemResetPasswordDialogBinding.inflate(LayoutInflater.from(context))

        val dialog = AlertDialog.Builder(context)
            .setView(popupBinding.root)
            .setCancelable(false)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        with(popupBinding) {

            fun setupPasswordVisibilityToggle() {
                popupBinding.etPassword.setOnDrawableRightClickListener {
                    val currentTransformationMethod = popupBinding.etPassword.transformationMethod
                    if (currentTransformationMethod is PasswordTransformationMethod) {
                        popupBinding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                        popupBinding.etPassword.setCompoundDrawablesWithIntrinsicBounds(
                            popupBinding.etPassword.compoundDrawables[0],
                            null,
                            application.resources.getDrawable(R.drawable.eye_open, null),
                            null
                        )
                    } else {
                        // Hide password
                        popupBinding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                        popupBinding.etPassword.setCompoundDrawablesWithIntrinsicBounds(
                            popupBinding.etPassword.compoundDrawables[0],
                            null,
                            application.resources.getDrawable(R.drawable.eye_close, null),
                            null
                        )
                    }
                    popupBinding.etPassword.setSelection(popupBinding.etPassword.text?.length ?: 0)
                }
            }

            setupPasswordVisibilityToggle()
            ivClose.setOnClickListener {
                dialog.dismiss()
            }

            btnResetPassword.setOnClickListener {
                val password = etPassword.text.toString().trim()
                val confirmPassword = etConfirmPassword.text.toString().trim()

                when {
                    password.isEmpty() -> {
                        showMessage(context.getString(R.string.password_is_required))
                    }
                    password.length < 8 -> {
                        showMessage(context.getString(R.string.password_should_be_minimum))
                    }
                    confirmPassword.isEmpty() -> {
                        showMessage(context.getString(R.string.confirmpassword_is_required))
                    }
                    password != confirmPassword -> {
                        showMessage(context.getString(R.string.password_mismatch))
                    }
                    else -> {
                        val resetPasswordBeam = ResetPasswordBeam().apply {
                            this.password = password
                            this.confirmPassword = confirmPassword
                        }
                        hitResetPassword(resetPasswordBeam)
                        dialog.dismiss()
                    }
                }
            }



        }

        dialog.show()
    }

    suspend fun getUserDetails(userId: String?): UserResponse? {
        showProgress()

        return when (val response = makeApiCall { authRepository.getUserDetails(userId) }) {
            is ApiResponse.Success -> {
                hideProgress()
                response.data
            }
            is ApiResponse.Error -> {
                hideProgressAndShowMsg(response.message)
                null
            }
        }
    }

    fun getConsentPolicy(){
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.consentPolicy() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        if (response.data?.content?.isNotEmpty() == true){
                            consentPolicy = response.data.content
                        }

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }}
    }

    fun hitResetPassword(resetPasswordBeam: ResetPasswordBeam) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.resetPassword(userResponse.value?.id,resetPasswordBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        showMessage("Password is updated")
                        if ((userDetails?.data?.role != ADMIN && userDetails?.data?.role != SUPER_ADMIN) ) {
                            userPreferencesManager.clearLoginAndUserDetails()
                            _navigateToLogin.postValue(true)
                        }


                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }
    fun updateProfile() {

        val userData = userResponse.value?.data

        if (userData == null) {
            showMessage("User data not loaded. Please try again.")
            return
        }

        val system = measurementSystem.get()

        // Validation checks
        when {
            userData.firstName.isNullOrBlank() ->  showMessage(application.getString(R.string.first_name_is_required))
            userData.lastName.isNullOrBlank() ->  showMessage(application.getString(R.string.last_name_is_required))
            userData.email.isNullOrBlank() -> showMessage(application.getString(R.string.email_cannot_be_empty))
            !isValidEmail(userData.email) -> showMessage(application.getString(R.string.enter_valid_email))

            userData.birthDate.isNullOrBlank() -> showMessage(application.getString(R.string.select_date_of_birth))
            userData.gender.isNullOrBlank() ->  showMessage(application.getString(R.string.select_date_of_birth))
            userData.imperialHeight == null && userData.metricHeight == null ->  showMessage(application.getString(R.string.height_is_required))
            system.isNullOrBlank() -> showMessage(application.getString(R.string.please_select_a_measurement_system))
            isTermsAgrees.value != true -> showMessage(application.getString(R.string.to_continue_please_accept_the_terms_and_conditions))
            else -> {

                if (!userData.mobile.isNullOrBlank()){
                    if (userData.mobile!!.length > 14 ){
                        showMessage(application.getString(R.string.mobile_number_size))
                        return
                    }
                }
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

                val updateBeam = UserProfileUpdateBeam(
                    active = userResponse.value?.active,
                    firstName = userData.firstName,
                    lastName = userData.lastName,
                    email = userData.email,
                    mobilePhone = userData.mobile,
                    birthDate = userData.birthDate,
                    gender = userData.gender,
                    imperialHeight = calculatedImperialHeight,
                    metricHeight = calculatedMetricHeight,
                   // metricHeight = userData.metricHeight?.toDouble(),
                    imperialWeight = calculatedImperialWeight,
                    metricWeight = calculatedMetricWeight,
                    isPregnant = userData.isPregnant,
                    consentPolicyRead = isTermsAgrees.value,
                    measurementSystem = system,
                    role = userData.role
                )

                Log.d("datawereceived", "datawereceived $updateBeam")

                 hitUpdateProfile(updateBeam)
            }
        }
    }


    fun hitUpdateProfile(updateBeam: UserProfileUpdateBeam) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.updateUserDetails(userResponse.value?.id,updateBeam) }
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

    fun saveUserDetails(data: UserProfileUpdateResponse) {
        viewModelScope.launch {
            val selectedUserDetails = data.toSelectedUserDetails()
            userPreferencesManager.saveSelectedUserDetails(selectedUserDetails)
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
                    metricHeight =it.metricHeight?.toString()?.take(3)?.toDoubleOrNull(),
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
