package com.vitalflow.app.ui.home.omnirom.status

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.CountDownTimer
import android.util.Base64
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.beam.PatientResultsBeam
import com.vitalflow.app.data.model.beam.UpdatePatientResultsBeam
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import kotlin.text.toFloat

@HiltViewModel
class OmniRomStatusViewModel  @Inject constructor(
    private val application : Application,
    private val repository: IOmniRomRepository
) : BaseViewModel() {

    val _patientResultBeam = MutableLiveData<PatientResultsBeam?>()
    val patientResultBeam: LiveData<PatientResultsBeam?> = _patientResultBeam
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var sessionResponseDat = SessionResponse()
    var userDetails = SelectedUserDetails()
    var currentProgram = ProgramResponse.Exercise()
    var isLastProgram = false
    var patienBeam = PatientResultsBeam()
    val _navigateToREsults = MutableLiveData<Boolean?>(null)
    val navigateToREsults: LiveData<Boolean?> = _navigateToREsults

    val _timerSeconds = MutableLiveData<Int?>()
    val timerSeconds: LiveData<Int?> = _timerSeconds

    private val _progressValue = MutableLiveData<Int>()
    val progressValue: LiveData<Int> get() = _progressValue

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    private val _uploadProgress = MutableLiveData<Int>()
    val uploadProgress: LiveData<Int> = _uploadProgress

    private val _screenshotBitmap = MutableLiveData<Bitmap?>()
    val screenshotBitmap: LiveData<Bitmap?> = _screenshotBitmap
    val isManualFlow: StateFlow<Boolean> = userPreferencesManager.romManualFlow
        .onEach { Log.d("DATASHOT", "DataStore emitted: $it") } 
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    init {
        viewModelScope.launch {
          //  _isManualFlow.value = userPreferencesManager.getRomManualFlow()

         /*   launch {
                val isManualFlow: StateFlow<Boolean> = userPreferencesManager.romManualFlow
                    .stateIn(
                        scope = viewModelScope,
                        started = SharingStarted.WhileSubscribed(5000),
                        initialValue = false
                    )
            }*/
            launch {
                userPreferencesManager.sessionDetailsFlow.distinctUntilChanged().collectLatest { sessionResponseString ->
                    if (sessionResponseString!=null){
                        sessionResponseDat = Gson().fromJson(sessionResponseString, SessionResponse::class.java)
                    }
                }

            }
            launch {
                isLastProgram = userPreferencesManager.getIsLastProgram()
            }

            launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                     userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)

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
    fun setData(patientResults: String?, program: String?, timerSeconds: String?) {
        val gson = Gson()
        val patientResultsData: PatientResultsBeam? = gson.fromJson(patientResults, PatientResultsBeam::class.java)

        if (patientResultsData != null) {
            patienBeam = patientResultsData
            val bitmap = BitmapFactory.decodeFile(patientResultsData.screenshot)
            _screenshotBitmap.postValue(bitmap)
            _patientResultBeam.postValue(patientResultsData)
            Log.d("_patientResultBeam","_patientResultBeam ${_patientResultBeam.value}")
        }
        val gson2 = Gson()
        val currentProgramData:  ProgramResponse.Exercise ? = gson2.fromJson(program, ProgramResponse.Exercise::class.java)
        if (currentProgramData != null) {
            currentProgram =currentProgramData
        }

        if (currentProgram.function !=null){
            val firstResultItem = patientResultsData?.results?.create?.getOrNull(0)
            val value = firstResultItem?.value
            val min = firstResultItem?.min
            if (value != null && min != null) {

                viewModelScope.launch {
                    val isManual = userPreferencesManager.getRomManualFlow()
                    if (!isManual) {
                        hitSubmitPatientResults()
                        startTimer(timerSeconds)
                    }
                }

            }
            }
        if (currentProgram.function ==null){
            hitSubmitPatientResults()
            startTimer(timerSeconds)
        }
    }

    fun navigateToOmniRomScan() {
        viewModelScope.launch {
            userPreferencesManager.saveSelectedProgramROM(currentProgram)
            _navigateToREsults.postValue(true)
        }
    }

    fun hitSubmitPatientResults() {
        showProgress()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Convert image to base64 (backend requirement)
                val screenshotPath = patienBeam.screenshot
                patienBeam.screenshot = screenshotBitmap.value?.let {
                    "data:image/png;base64,${bitmapToBase64(it)}"
                }
                screenshotPath?.let { File(it).delete() }

                val gson = Gson()

                val payload: Any = if (!currentProgram.resultId.isNullOrEmpty()) {
                    UpdatePatientResultsBeam().apply {
                        userId = patienBeam.userId
                        romSessionId = patienBeam.romSessionId
                        coordinates = patienBeam.coordinates
                        results = patienBeam.results
                        screenshot = patienBeam.screenshot
                        title = patienBeam.title
                    }
                } else {
                    patienBeam
                }

                val body = StreamingProgressJsonBody(
                    gson = gson,
                    data = payload
                ) { percent, seconds->
                    _uploadProgress.postValue(percent)
                }

                val response = makeApiCall {
                    if (sessionResponseDat.isUpdate == true) {
                        repository.updateOmniPatientResult(body, currentProgram.resultId)
                    } else {
                        repository.omniPatientResult(body)
                    }
                }

                withContext(Dispatchers.Main) {
                    when (response) {
                        is ApiResponse.Success -> {
                            userPreferencesManager.completedRomExerciseFlow
                                .map { json ->
                                    if (json.isNullOrEmpty()) mutableListOf()
                                    else Gson().fromJson(json, Array<String>::class.java)?.toMutableList()
                                        ?: mutableListOf()
                                }
                                .distinctUntilChanged()
                                .firstOrNull()
                                ?.let { list ->
                                    list.add(currentProgram.id.toString())
                                    userPreferencesManager.saveROMCompletedExercisesList(list)
                                    currentProgram.tryAgain = false
                                    currentProgram.isExercisePerformed = true
                                    userPreferencesManager.saveSelectedProgramROM(null)
                                    showMessage("successfully saved")
                                    hideProgress()

                                    if (isLastProgram) {
                                        if (sessionResponseDat.isUpdate == true) {
                                            userPreferencesManager.saveROMExercisesInSession(null)
                                            userPreferencesManager.saveROMCompletedExercisesList(null)
                                            userPreferencesManager.saveSelectedProgramROM(null)
                                            userPreferencesManager.clearProgramDetails()
                                            _navigateToREsults.postValue(false)
                                            hitEndSessions()
                                        } else {
                                            hitEndSessions()
                                        }
                                    } else {
                                        _navigateToREsults.postValue(true)
                                    }
                                }
                        }

                        is ApiResponse.Error -> {
                            hideProgressAndShowMsg(response.message)
                        }
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressAndShowMsg("An error occurred: ${e.message}")
                }
            }
        }
    }


    fun hitEndSessions() {

        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.omniRomEndSession(sessionResponseDat.id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        showMessage("successfully saved the data")
                        //_navigateToHome.value = true
                        userPreferencesManager.saveROMExercisesInSession(null)
                        userPreferencesManager.saveROMCompletedExercisesList(null)
                        userPreferencesManager.saveSelectedProgramROM(null)
                        userPreferencesManager.clearProgramDetails()
                        intakeValues.value?.first?.let { saveIntakeValues(it,"OMNIROM",false) }

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

    fun startTimer(timerSeconds: String?) {
        val total = timerSeconds?.toLong() ?: return
        val totalSeconds = (total / 1000).toInt()

        object : CountDownTimer(total, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val remaining = (millisUntilFinished / 1000).toInt()
                val elapsed = totalSeconds - remaining
                val progress = (elapsed * 100) / totalSeconds

                _timerSeconds.postValue(remaining)
                _progressValue.postValue(progress)

                Log.d("timer_seconds", "remaining=$remaining progress=$progress")
            }

            override fun onFinish() {
                _timerSeconds.postValue(0)
                _progressValue.postValue(100) // complete

            }
        }.start()
    }

    fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,
    ) {
        if (intakeValues.value?.third != true){
            viewModelScope.launch {
                userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
                _navigateToREsults.postValue(false)
            }
        }else {
            _navigateToREsults.postValue(false)
        }

    }

}
