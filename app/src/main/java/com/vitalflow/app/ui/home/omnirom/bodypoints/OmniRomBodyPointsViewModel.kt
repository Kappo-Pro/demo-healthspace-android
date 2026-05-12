package com.vitalflow.app.ui.home.omnirom.bodypoints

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
import com.vitalflow.app.data.model.response.OmniROMProgramResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.repository.OmniRomRepository
import com.vitalflow.app.data.repository.STRRepository
import com.vitalflow.app.databinding.BottomsheetChooseCameraBinding
import com.vitalflow.app.databinding.BottomsheetTimerSelectionBinding
import com.vitalflow.app.databinding.OmniromSamplevideosDialogBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.STATNDARD_ROM
import com.vitalflow.app.utils.parseTimerString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

const val DEFAULT = "Default"
const val REGION = "Region"
const val SPECIALITY = "Speciality"
val DEFAULT_CHOOSE_SCAN_IDS = setOf(9, 55)

@HiltViewModel
class OmniRomBodyPointsViewModel @Inject constructor(
    private val application: Application,
    private val repository: OmniRomRepository,
    private val strRepository: STRRepository,
): BaseViewModel() {

     val _bodyPoints = MutableLiveData<List<OmniROMProgramResponse.ScanData>?>()
    val bodyPoints: LiveData<List<OmniROMProgramResponse.ScanData>?> = _bodyPoints

    private val _bodyPointList = MutableLiveData<List<String>>()
    val bodyPointList: LiveData<List<String>> = _bodyPointList

//    private val _bodyPointNameList = MutableLiveData<List<String>>()
//    val bodyPointNameList: LiveData<List<String>> = _bodyPointNameList

     val _navigateToOmni = MutableLiveData<Boolean>(false)
    val navigateToOmni: LiveData<Boolean> = _navigateToOmni
 //   var selectedBodyPointTitle :String?=null
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = SelectedUserDetails()

     var selectedTimer: String? = null
    private val _selectedScanType = MutableLiveData<String>()
    val selectedScanType: LiveData<String> get() = _selectedScanType
    var selectedBodyPosition :OmniROMProgramResponse.ScanData?=null
    var selectedProgram :OmniROMProgramResponse.ScanData?=null

    init {
     //   resetImageViews()
        loadOmniROMPrograms()

      //  viewModelScope.launch {
            // getEvaluation("")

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

       // }
    }

    // Keep a reference at class level
    private var sampleVideoDialog: BottomSheetDialog? = null
    fun showSampleVideos(
        item: OmniROMProgramResponse.ScanData?,
        context: Context
    ) {
        if (item == null) return
        if (sampleVideoDialog?.isShowing == true) return

        val dialog = BottomSheetDialog(context)
        sampleVideoDialog = dialog

        val binding = OmniromSamplevideosDialogBinding.inflate(LayoutInflater.from(context))
        binding.tvExerciseName.text = item.title
        binding.ivBack.setOnClickListener {
            dialog.dismiss()
        }

        binding.estimatedTime.apply {
            text = "${item.estimatedMinutes ?: 0} min ${item.estimatedSeconds ?: 0} secs"
            visibility = View.VISIBLE
        }

        binding.btnStartScan.setOnClickListener {
            dialog.dismiss()
            showTimerBottomSheet(context)
        }

        binding.rv1.apply {
            setHasFixedSize(false)
            itemAnimator = null
            layoutManager = LinearLayoutManager(context)
        }
        binding.pbLoading.visibility = View.VISIBLE
        binding.rv1.visibility = View.INVISIBLE
        dialog.setContentView(binding.root)
        dialog.setOnDismissListener {
            sampleVideoDialog = null
        }
        dialog.show()

        binding.rv1.post {
            item.exercises?.forEach { exercise ->
                exercise.isClicked = false
            }
            val adapter = SplashPageSampleVdeosAdapter(
                item.exercises
            ) { selectedItem ->
                // unchanged
            }

            binding.rv1.adapter = adapter
            binding.pbLoading.visibility = View.GONE
            binding.rv1.visibility = View.VISIBLE
        }
    }






    public fun loadOmniROMPrograms() {

        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { strRepository.getOmniRomProrams() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        val sortedScanList = response.data.data?.filter { it.VitalFlowId in DEFAULT_CHOOSE_SCAN_IDS}
                        _bodyPoints.postValue(sortedScanList as List<OmniROMProgramResponse.ScanData>?)
                        _selectedScanType.value = DEFAULT
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    public fun loadOmniROMProgramByScanType(scanType: String) {

        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { strRepository.getOmniRomProgramByScanType(scanType) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        val sortedScanList = response.data.data?.sortedWith(
                            compareBy(String.CASE_INSENSITIVE_ORDER) { it.title ?: "" }
                        )
                        _bodyPoints.postValue(sortedScanList as List<OmniROMProgramResponse.ScanData>?)
                        _selectedScanType.value = scanType
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

     fun showRequiredBodyPoints(id: Int?){
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { strRepository.getOmniRomProramsBodyPoints(id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()

                        selectedProgram = response.data.data?.get(0);

            val omniromJoints = response.data.data?.find { it.id == id }?.omniRomJoints
                       val titles =  omniromJoints?.mapNotNull { it.name }
                        if (titles!=null){
                            _bodyPointList.postValue(titles!!)
                        }
                       // _bodyPoints.postValue(response.data.data as List<OmniROMProgramResponse.ScanData>?)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }


fun selectedBodyPoint(item: OmniROMProgramResponse.ScanData) {
    val selectedPointsList = mutableListOf<Int?>()
    selectedBodyPosition = item
    if (item.id ==null){
        return
    }
    if (item.id >20){
        selectedPointsList.add(1111)
    }else{
        selectedPointsList.add(item.id)
    }

    _bodyPointList.postValue(selectedPointsList.toList() as List<String>?)

}

    fun showTimerBottomSheet(context: Context) {
        if (selectedBodyPosition==null){
            showMessage(context.getString(R.string.select_body_options))
            return
        }

        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetTimerSelectionBinding.inflate(LayoutInflater.from(context))

        val timerList = mutableListOf(context.getString(R.string.transition_time),
            context.getString(
                R.string._3_sec
            ), context.getString(R.string._5_sec),
            context.getString(R.string._8_sec), context.getString(R.string._10_sec),
            context.getString(
                R.string.manual
            ))
        val adapter = TimerAdapter(timerList) { selected ->
            if (selected != context.getString(R.string.transition_time)){
                if (selected == "Manual") {
                    viewModelScope.launch {

                        selectedTimer = "5 Sec"
                        dialog.dismiss()
                        showChooseCameraBottomSheet(context,true)

                    }

                } else {
                    selectedTimer = selected
                    dialog.dismiss()
                    showChooseCameraBottomSheet(context,false)

                }
            }
        }

        popupBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }

        popupBinding.btnSubmit.setOnClickListener {
            val manualTime = popupBinding.etManualTime.text.toString()
            if (manualTime.isNotEmpty()) {
                if (manualTime.toInt()<3){
                    showMessage(context.getString(R.string.select_minimum_3_sec_duration))
                    return@setOnClickListener
                }
                selectedTimer = "${manualTime} Sec"
                createSession()
                dialog.dismiss()
            } else {
                popupBinding.etManualTime.error = context.getString(R.string.please_enter_time)
            }
        }

        popupBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }


    private fun createSession() {

        val sessionBeam = SessionBeam().apply {
            strapiOmniRomProgramId = selectedBodyPosition?.VitalFlowId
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
                        getProgramDetails(response.data?.romProgramId)
                     //   userPreferencesManager.saveROMExercisesInSession(response.data)

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    private fun getProgramDetails(romProgramId: String?) {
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
    fun saveCameraNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomCameraNavigation(STATNDARD_ROM)
        }

    }

    fun showChooseCameraBottomSheet(context: Context, isManualFLow : Boolean) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam : Boolean){
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                userPreferencesManager.saveRomManualFlow(isManualFLow)

                if (isManualFLow){
                    val manual = userPreferencesManager.getRomManualFlow()
                    Log.d("ismanual","ismanual $manual")
                    selectedTimer = "5 Sec"
                }

                createSession()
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
}

