package com.vitalflow.app.ui.home.omnirom.intro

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
import com.vitalflow.app.data.model.beam.SessionBeam
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.repository.OmniRomRepository
import com.vitalflow.app.databinding.BottomsheetChooseCameraBinding
import com.vitalflow.app.databinding.BottomsheetTimerSelectionBinding
import com.vitalflow.app.databinding.OmniromSamplevideosDialogBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.ui.home.omnirom.bodypoints.TimerAdapter
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.CUSTOM_ROM
import com.vitalflow.app.utils.parseTimerString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OmniRomIntroViewModel @Inject constructor(
    private val application: Application,
    private val repository: OmniRomRepository
) : BaseViewModel() {

    val userPreferencesManager = (application as MyApplication).userPreferencesManager

    private val _programResponse = MutableLiveData<List<OmniRomExerciseResponse.Daum>?>()
    val programResponse: LiveData<List<OmniRomExerciseResponse.Daum>?> = _programResponse

    var userResponse = SelectedUserDetails()
    var selectedTimer: String? = null
    var selectedExercisesList: List<ProgramResponse.Exercise>? = null

    private val _navigateToOmni = MutableLiveData<Boolean>()
    val navigateToOmni: LiveData<Boolean> = _navigateToOmni

    private val _previoudData = MutableLiveData<String?>()
    val previoudData: LiveData<String?> = _previoudData

    // Pagination state
    var currentPage: Int = 1
        private set
    val pageSize: Int = 10
    private var isLastPage: Boolean = false
    private var isLoadingPage: Boolean = false

    private val _navigateToPostureAnalysis = MutableLiveData<Boolean>()
    val navigateToPostureAnalysis: LiveData<Boolean> = _navigateToPostureAnalysis

    private val _showEmptyState = MutableLiveData<Boolean>()
    val showEmptyState: LiveData<Boolean> = _showEmptyState

    init {
        viewModelScope.launch {
            val userDetailsString = userPreferencesManager
                .selectedUserDetailsFlow
                .firstOrNull()

            if (!userDetailsString.isNullOrEmpty()) {
                val userDetails =
                    Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                userResponse = userDetails
                loadInitialPrograms()
            } else {
                _showEmptyState.postValue(true)
            }
        }
    }

    /**
     * Reset pagination and load first page
     */
    fun loadInitialPrograms() {
        currentPage = 1
        isLastPage = false
        _programResponse.value = emptyList()
        loadNextPage()
    }

    /**
     * Load next page and append to the list
     */
    fun loadNextPage() {
        if (isLoadingPage || isLastPage) return

        val userId = userResponse.id
        if (userId.isNullOrEmpty()) {
            _showEmptyState.postValue(true)
            return
        }

        isLoadingPage = true
        showProgress()

        viewModelScope.launch(Dispatchers.IO) {
            val response = makeApiCall {
                repository.getOmniRomExercises(
                    userId = userId,
                    limit = pageSize,
                    page = currentPage
                )
            }

            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        val newItems = response.data.data ?: emptyList()
                        val currentList = _programResponse.value ?: emptyList()
                        val updatedList =
                            if (currentPage == 1 || currentList.isEmpty()) {
                                newItems
                            } else {
                                currentList + newItems
                            }

                        _showEmptyState.postValue(updatedList.isEmpty())
                        _programResponse.value = updatedList

                        // If we got less than a full page, assume no more data
                        isLastPage = newItems.size < pageSize
                        if (!isLastPage) {
                            currentPage++
                        }
                        hideProgress()
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                        _showEmptyState.postValue(true)
                    }
                }
                isLoadingPage = false
            }
        }
    }

    fun showSampleVideos(item: OmniRomExerciseResponse.Daum, context: Context) {
        val dialog = BottomSheetDialog(context)
        val popupBinding =
            OmniromSamplevideosDialogBinding.inflate(LayoutInflater.from(context))

        item.exercises.forEach { exercise ->
            exercise.isClicked = false
        }

        val sampleVideoAdapter = SampleVideosAdapter(
            item.exercises
        ) { selectedItem ->
            // Handle item click if needed
        }

        popupBinding.ivBack.setOnClickListener {
            dialog.cancel()
        }

        popupBinding.estimatedTime.visibility = View.GONE

        popupBinding.btnStartScan.setOnClickListener {
            dialog.dismiss()
            showTimerBottomSheet(item.id, context)
        }

        popupBinding.tvExerciseName.text = item.title
        popupBinding.rv1.adapter = sampleVideoAdapter

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }

    fun showTimerBottomSheet(programId: String, context: Context) {
        val dialog = BottomSheetDialog(context)
        val popupBinding =
            BottomsheetTimerSelectionBinding.inflate(LayoutInflater.from(context))

        val timerList = mutableListOf(
            context.getString(R.string.transition_time),
            context.getString(R.string._3_sec),
            context.getString(R.string._5_sec),
            context.getString(R.string._8_sec),
            context.getString(R.string._10_sec),
            context.getString(R.string.manual)
        )

        val adapter = TimerAdapter(timerList) { selected ->
            if (selected != context.getString(R.string.transition_time)) {
                if (selected == "Manual") {
                    viewModelScope.launch {
                        selectedTimer = "5 Sec"
                        dialog.dismiss()
                        showChooseCameraBottomSheet(context, true, programId)

                    }
                } else {
                    selectedTimer = selected
                    dialog.dismiss()
                    showChooseCameraBottomSheet(context, false, programId)
                }
            }
        }

        popupBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
            addItemDecoration(
                DividerItemDecoration(
                    context,
                    DividerItemDecoration.VERTICAL
                )
            )
        }

        popupBinding.btnSubmit.setOnClickListener {
            val manualTime = popupBinding.etManualTime.text.toString()
            if (manualTime.isNotEmpty()) {
                if (manualTime.toInt() < 3) {
                    showMessage(
                        application.applicationContext.getString(
                            R.string.select_minimum_3_sec_duration
                        )
                    )
                    return@setOnClickListener
                }
                selectedTimer = "${manualTime} Sec"
                createSession(programId)
                dialog.dismiss()
            } else {
                popupBinding.etManualTime.error =
                    application.applicationContext.getString(R.string.please_enter_time)
            }
        }

        popupBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }

    private fun createSession(id: String) {
        val sessionBeam = SessionBeam().apply {
            romProgramId = id
            userId = userResponse.id
        }

        showProgress()
        viewModelScope.launch(Dispatchers.IO) {
            val response = makeApiCall { repository.createRomSessions(sessionBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.saveSession(response.data)
                        getProgramDetailsOfSession(response.data?.romProgramId)
                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    private fun getProgramDetailsOfSession(romProgramId: String?) {
        showProgress()
        viewModelScope.launch(Dispatchers.IO) {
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

    fun saveCameraNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomCameraNavigation(CUSTOM_ROM)
        }
    }

    fun getOmniIntroNavPrgoramData() {
        viewModelScope.launch {
            val data = userPreferencesManager.getOmniROmFirstNavigation()
            _previoudData.postValue(data)
        }
    }

    fun showChooseCameraBottomSheet(
        context: Context,
        isManualFLow: Boolean,
        programId: String
    ) {
        val dialog = BottomSheetDialog(context)
        val popupBinding =
            BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam: Boolean) {
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                val cameraType = userPreferencesManager.getCameraType()
                Log.d("cameraType", "cameraType $isFrontCam $cameraType")
                userPreferencesManager.saveRomManualFlow(isManualFLow)

                if (isManualFLow) {

                    selectedTimer = "5 Sec"
                }
                val manual = userPreferencesManager.getRomManualFlow()
                Log.d("ismanual", "ismanual $manual manualflow ${isManualFLow}")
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

        fun saveDataandStartSession(isFrontCam: Boolean) {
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

    fun resetPostureAnalysis() {
        _navigateToPostureAnalysis.postValue(false)
    }

}

