package com.vitalflow.app.ui.home.intake

import android.app.Application
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.beam.SessionBeam
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.data.repository.OmniRomRepository
import com.vitalflow.app.databinding.BottomsheetChooseCameraBinding
import com.vitalflow.app.databinding.BottomsheetTimerSelectionBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.ui.home.omnirom.bodypoints.TimerAdapter
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.ADMIN
import com.vitalflow.app.utils.Constants.CUSTOM_ROM
import com.vitalflow.app.utils.Constants.INTAKE_OMNIROM
import com.vitalflow.app.utils.Constants.SUPER_ADMIN
import com.vitalflow.app.utils.parseTimerString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ChoosePlansIntakeViewModel  @Inject constructor(
    private val application : Application,
    private val repository: OmniRomRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    var userResponse = SelectedUserDetails()

    private val _navigateToOmni = MutableLiveData<Boolean>()
    val navigateToOmni: LiveData<Boolean> = _navigateToOmni
    var selectedTimer: String? = null

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    private  val _userDetailsTriggered = MutableLiveData<Boolean?>()
    val userDetailsTriggered: LiveData<Boolean?> = _userDetailsTriggered

    private val _moveToPosture = MutableLiveData<Boolean>()
    val moveToPosture: LiveData<Boolean> = _moveToPosture

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    private  val _navigateToPostureAnalysis = MutableLiveData<Boolean>()
    val navigateToPostureAnalysis: LiveData<Boolean> = _navigateToPostureAnalysis

    init {

        viewModelScope.launch {

            val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
            if (!userDetailsString.isNullOrEmpty()) {
                val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                userResponse = userDetails
            }
        }

        loadIntakeValues()
    }

    fun loadIntakeValues() {
        viewModelScope.launch {
            val values = userPreferencesManager.getThreeValues()
            _intakeValues.postValue(values)
//            if (values.second.equals("OMNIROM")){
//
//            }
        }
    }

    private fun createSession(id: String) {


        val sessionBeam = SessionBeam().apply {
           // romProgramId = id
            strapiOmniRomProgramId = id.toInt()
            userId = userResponse.id
        }

        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.createRomSessions(sessionBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.saveSession(response.data)
                        getProgramDetailsOfSession(response.data?.romProgramId)
                        //   userPreferencesManager.saveROMExercisesInSession(response.data)

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                        if (response.code==409){
                            _moveToPosture.postValue(true)
                        }
                    }
                }
            }
        }
    }

    private fun getProgramDetailsOfSession(romProgramId: String?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.omniRomProgramDetails(romProgramId) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.saveROMExercisesInSession(response.data?.exercises)
                        userPreferencesManager.saveROMCompletedExercisesList(null)
                        userPreferencesManager.saveCompletedProgram(null)
                        userPreferencesManager.saveSelectedProgramROM(null)
                        val time = parseTimerString(selectedTimer).toString() ?: "5000"
                        userPreferencesManager.saveTimer(time)
                        _navigateToOmni.postValue(true)

                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun showTimerBottomSheet(programId: String, context: Context) {

        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetTimerSelectionBinding.inflate(LayoutInflater.from(context))

        val timerList = mutableListOf(context.getString(R.string.transition_time),
            context.getString(
                R.string._3_sec
            ),context.getString(R.string._5_sec),
            context.getString(R.string._8_sec), context.getString(R.string._10_sec),
            context.getString(
                R.string.manual
            ))
        val adapter = TimerAdapter(timerList) { selected ->
            if (selected != context.getString(R.string.transition_time)){
                if (selected == "Manual") {
                  //  popupBinding.manualInputLayout.visibility = View.VISIBLE
                    viewModelScope.launch {


                        selectedTimer = "5 Sec"
                        showChooseCameraBottomSheet(context,true,programId)
                        dialog.dismiss()
                    }
                } else {
                    selectedTimer = selected
                    showChooseCameraBottomSheet(context,false,programId)
                    dialog.dismiss()
                }
            }
        }

        popupBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }

        popupBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }



    fun saveCameraNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomCameraNavigation(INTAKE_OMNIROM)
        }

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
                        //_userDetailsTriggered.postValue(true)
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

    fun showChooseCameraBottomSheet(context: Context, isManualFLow: Boolean, programId: String) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam : Boolean){
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                val cameraType = userPreferencesManager.getCameraType()
                Log.d("cameraType","cameraType $isFrontCam $cameraType")
                userPreferencesManager.saveRomManualFlow(isManualFLow)
                if (isManualFLow){
                    val manual = userPreferencesManager.getRomManualFlow()
                    Log.d("ismanual","ismanual $manual")
                    selectedTimer = "5 Sec"
                }

                createSession(programId)
                dialog.dismiss()
            }
        }
        popupBinding.tvFront.setOnClickListener {
            saveDataandStartSession(true)
        }

        popupBinding.tvBack.setOnClickListener {
            saveDataandStartSession(false)

        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }

    fun showChooseCameraPostureAnalysisBottomSheet(context: Context) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam : Boolean){
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                dialog.dismiss()
                _navigateToPostureAnalysis.postValue(true)
            }
        }
        popupBinding.tvFront.setOnClickListener {
            saveDataandStartSession(true)
        }

        popupBinding.tvBack.setOnClickListener {
            saveDataandStartSession(false)

        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }

    fun resetPostureAnalysis(){
        _navigateToPostureAnalysis.postValue(false)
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
}
