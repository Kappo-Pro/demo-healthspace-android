package com.vitalflow.app.ui.home.omnirom.results

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.webkit.URLUtil
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.beam.RomSectionNameRequest
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.OmniRomEmailTemplateResponse
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.ResultSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.data.repository.OmniRomRepository
import com.vitalflow.app.databinding.BottomsheetChooseCameraBinding
import com.vitalflow.app.databinding.BottomsheetTimerSelectionBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.ui.home.omnirom.bodypoints.TimerAdapter
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.UPDATE_ROM
import com.vitalflow.app.utils.asLRValueOrNull
import com.vitalflow.app.utils.extractValueForExercise
import com.vitalflow.app.utils.formatDate
import com.vitalflow.app.utils.parseTimerString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

@HiltViewModel
class DatesViewModel @Inject constructor(
    private val application: Application,
    private val evaluationRepository: IOmniRomRepository,
    private val repository: OmniRomRepository,
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel() {



    private val _sessions = MutableLiveData<List<DaumSum>>(emptyList())
    val sessions: LiveData<List<DaumSum>> = _sessions

    private val _exercisesList = MutableLiveData<ArrayList<ProgramResponse.Exercise>>()
    val exercisesList: LiveData<ArrayList<ProgramResponse.Exercise>> = _exercisesList

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _showEmptyState = MutableLiveData<Boolean>(false)
    val showEmptyState: LiveData<Boolean> = _showEmptyState

     val _showQRCode = MutableLiveData<Boolean>(false)
    val showQRCode: LiveData<Boolean> = _showQRCode

    val _emailTemplateResponse = MutableLiveData<OmniRomEmailTemplateResponse>()
    val emailTemplateResponse: LiveData<OmniRomEmailTemplateResponse> = _emailTemplateResponse

    val _downloadEmailTemplatePdf = MutableLiveData("")
    val downloadEmailTemplatePdf: LiveData<String> = _downloadEmailTemplatePdf


    var currentPage = 1
    private var isLastPage = false
    private var isLoadingMore = false
    private val pageSize = 10
    var pdfUrl : String?=null
    private var isAutoSelectionDone = false


    private val allSessions = mutableListOf<DaumSum>()
    var currentProgramId: String?
        get() = savedStateHandle["CURRENT_PROGRAM_ID"]
        set(value) {
            savedStateHandle["CURRENT_PROGRAM_ID"] = value
        }

    internal val exerciseList = mutableSetOf<String?>()

    var selectedSession : DaumSum ?= null
    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userDetails = SelectedUserDetails()
    var selectedTimer: String? = null
     val _onSectionNameSaved = MutableLiveData<Boolean>()
    val onSectionNameSaved: LiveData<Boolean> = _onSectionNameSaved

    val _isCompleted = MutableLiveData<Boolean>(true)
    val isCompleted: LiveData<Boolean> = _isCompleted



    init {
        viewModelScope.launch {
                val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
                if (!userDetailsString.isNullOrEmpty()) {
                    userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)

                }
        }
    }



    private val _navigateToOmni = MutableLiveData<Boolean>()
    val navigateToOmni: LiveData<Boolean> = _navigateToOmni

    fun loadDates(itemId: String, resetPagination: Boolean = true,isCompleted : Boolean) {

        if (resetPagination) {
            resetPagination()
            currentProgramId = itemId
        } else if (currentProgramId != itemId) {
            resetPagination()
            currentProgramId = itemId
        }

        if (isLoadingMore) return
        _isLoading.value = true
//        if (currentPage == 1) {
//            _showEmptyState.value = false
//        }

        isLoadingMore = true

        viewModelScope.launch {
            val response = makeApiCall {
             val isComplete =    if (isCompleted) "true" else "false"

                evaluationRepository.getOmniRomPrograms(itemId, pageSize, currentPage, isComplete)
            }

            isLoadingMore = false
            _isLoading.value = false

            when (response) {
                is ApiResponse.Success -> {
                    val formattedSessions = response.data.data?.map { daumSum ->
                        daumSum.copy(
                            createdAt = formatDate(daumSum.createdAt),
                            updatedAt = formatDate(daumSum.updatedAt)
                        )
                    } ?: emptyList()

                    if (formattedSessions.size < pageSize) {
                        isLastPage = true
                    }

                    if (currentPage == 1) {
                        allSessions.clear()
                        allSessions.addAll(formattedSessions)
                    } else {
                        allSessions.addAll(formattedSessions)
                    }
                    _sessions.value = allSessions
                  //  _showEmptyState.value = allSessions.isEmpty()
                    currentPage++
                }
                is ApiResponse.Error -> {
                    if (currentPage == 1) {
                        allSessions.clear()
                        _sessions.value = emptyList()
                        _showEmptyState.value = true
                    }
                    showMessage(response.message)
                    Log.d("dates error","dates eeror ${response.message}")
                }
            }
        }
    }


    private fun resetPagination() {
        currentPage = 1
        isLastPage = false
        allSessions.clear()
    }

    fun loadNextPage() {
        if (!isLastPage && !isLoadingMore && currentProgramId != null) {
            loadDates(currentProgramId!!, false, isCompleted = isCompleted.value == true)
        }
    }

     fun getProgramDetailsOfSession(romProgramId: String?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.omniRomProgramDetails(romProgramId) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()


                        response.data?.exercises?.let { exerciseList ->
                            exerciseList.forEach {
                                it.id?.let { id ->
                                    val latestPair = getLatestResultPairForExercise(id)

                                    latestPair?.let { (latestResult, parentPatientResult) ->

                                        val exerciseName = it.name
                                        val rawValue = extractValueForExercise(
                                            parentPatientResult,
                                            exerciseName,
                                            latestResult.value
                                        )

                                        val calculatedScore = calculateScore(
                                            latestResult,
                                            parentPatientResult,
                                            exerciseName
                                        )

                                        it.reference?.value = if(rawValue?.isNaN() == true) 0 else rawValue?.roundToInt()
                                        it.reference?.score = calculatedScore
                                        it.resultId = parentPatientResult.id
                                    }

                                }
                            }
                            _exercisesList.postValue(ArrayList(exerciseList))
                        }

                    }

                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }
    private fun getLatestResultForExercise(exerciseId: String): ResultSum? {


        val allPatientResults = selectedSession?.romPatientResults?.flatMap { patientResult ->
            patientResult.results ?: emptyList()
        } ?: emptyList()

        val matchingResults = allPatientResults.filter { result ->
            result.romProgramExerciseId == exerciseId
        }

        return matchingResults.maxByOrNull {
            it.createdAt?.toString() ?: ""
        }
    }

    private fun calculateScore(
        result: ResultSum?,
        parent: RomPatientResultSum,
        exerciseName: String?
    ): Int {

        if (result == null) return 0

        val rawValue = extractValueForExercise(parent, exerciseName, result.value)
        val value = rawValue?.toFloat() ?: 0f
        val normal = result.normal?.toFloat() ?: 0f

        val percentage = if (normal == 0f) {
            max(100f - value, 0f)
        } else {
            (value / normal) * 100f
        }

        return percentage.coerceIn(0f, 100f).toInt()
    }


    fun addOrRemoveExercises(item: ProgramResponse.Exercise) {
        val id = item.id ?: return

        if (item.selectedExercise) {
            if (!exerciseList.contains(id)) {
                exerciseList.add(id)
            }
        } else {
            exerciseList.remove(id)
        }
    }


    private fun markSelectedItems(responseData: ArrayList<ProgramResponse.Exercise>?) {
        responseData?.forEach { medicalSign ->
            medicalSign.selectedExercise = exerciseList.contains(medicalSign.id)
        }
    }

    fun addExercisesWithNullReference(items: List<ProgramResponse.Exercise>) {
        if (isAutoSelectionDone) return

        items.forEach { item ->
            val isEmpty = item.reference?.value == null
            if (isEmpty) {
                item.selectedExercise = true
                item.id?.let { exerciseList.add(it) }
            }
        }

        _exercisesList.value = ArrayList(_exercisesList.value ?: emptyList())
        isAutoSelectionDone = true
    }



    fun hitSaveSectionName(sectionName: String) {

      val romSectionNameRequest= RomSectionNameRequest()
        romSectionNameRequest.title = sectionName
        romSectionNameRequest.romProgramId = selectedSession?.romProgramId
        romSectionNameRequest.title = sectionName
        romSectionNameRequest.userId = userDetails.id

        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.saveOmniRomSessionName(selectedSession?.id,romSectionNameRequest) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {

                        hideProgress()
                        showMessage(application.getString(R.string.successfully_saved_the_data))
                        currentPage = 0
                        _onSectionNameSaved.postValue(true)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

    fun showTimerBottomSheet(context: Context) {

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
                    selectedTimer = "5 Sec"
                    dialog.dismiss()
                    showChooseCameraBottomSheet(context, true)

                } else {
                    selectedTimer = selected
                    showChooseCameraBottomSheet(context, false)
                    dialog.dismiss()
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
                selectedTimer = "${manualTime} Sec" // Store manually entered time


                dialog.dismiss()
                showChooseCameraBottomSheet(context, true)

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

    fun saveSession(){
        val sessionResponse = SessionResponse().apply {
            id = selectedSession?.id
            userId = selectedSession?.userId
            completed = selectedSession?.completed
            createdAt = selectedSession?.createdAt
            updatedAt = selectedSession?.updatedAt
            status = selectedSession?.status
            reportsId = selectedSession?.reportsId
            romProgramId = selectedSession?.romProgramId
            strapiOmniRomExerciseGroupId = selectedSession?.strapiOmniRomExerciseGroupId
            strapiOmniRomProgramId = selectedSession?.strapiOmniRomProgramId
           // romPatientResults = selectedSession?.romPatientResults
            isUpdate = true
        }
        viewModelScope.launch {
            userPreferencesManager.saveSession(sessionResponse)
            val selectedExercises = _exercisesList.value
                ?.filter { it.selectedExercise == true }
            val updatedExercises =selectedExercises?.onEach {
                it.selectedExercise = false
            }
            userPreferencesManager.saveROMExercisesInSession(updatedExercises)

            userPreferencesManager.saveROMCompletedExercisesList(null)
            userPreferencesManager.saveCompletedProgram(null)
            userPreferencesManager.saveSelectedProgramROM(null)
            val time = parseTimerString(selectedTimer).toString() ?: "5000"
            userPreferencesManager.saveTimer(time)
            _navigateToOmni.postValue(true)
        }
    }
    fun saveCameraNavDetails() {
        viewModelScope.launch {
            userPreferencesManager.saveOmniRomCameraNavigation(UPDATE_ROM)
        }

    }


    var lastDownloadId: Long = -1L
     fun startDownload(url: String) {
        try {
            val downloadManager = application.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val fileName = URLUtil.guessFileName(url, null, "application/pdf")

            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle("PDF Download")
                setDescription("Downloading PDF file...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            lastDownloadId = downloadManager.enqueue(request)
            showMessage("Download started!")
        } catch (e: Exception) {
            e.printStackTrace()
           showMessage("Download failed: ${e.message}")
        }
    }

    fun getPdfUrl(id: String?, from: String) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.getPdfFromRomSummary(id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        response.data?.let {
                             pdfUrl = it.body()?.string()?.trim()
                            if (from.equals("PDF")){

                                pdfUrl?.let { it1 -> startDownload(it1) }
                            }else {

                                _showQRCode.postValue(true)
                            }
                        }
                    }
                    is ApiResponse.Error -> {
                        Log.d("pdfissue","pdf issue ${response.message}")
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun getPdfForEmailTemplate(id: String?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.getPdfFromRomSummary(id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        response.data?.let {
                            pdfUrl = it.body()?.string()?.trim()
                            _downloadEmailTemplatePdf.postValue(pdfUrl)
                        }
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun getEmailTemplate() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { repository.getOmniRomSummaryEmailTemplate() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _emailTemplateResponse.postValue(response.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }
    }



    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    fun convertSessionTemplateEmailToMultipart(
        sessionId: String = selectedSession?.id?:"",
        emails: String = "",
        message: String = "",
        name: String = selectedSession?.title?:"",
        assessmentDate: String = selectedSession?.createdAt?:"",
        mustSendEmail: Boolean = true,
        attachment: Uri
    ) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val emailsRb = emails.toRequestBody("text/plain".toMediaTypeOrNull())
                    val messageRb = message.toRequestBody("text/plain".toMediaTypeOrNull())
                    val nameRb = name.toRequestBody("text/plain".toMediaTypeOrNull())
                    val assessmentDateIso = toIsoUtc(assessmentDate)
                    val assessmentDateRb =
                        assessmentDateIso.toRequestBody("text/plain".toMediaType())
                    val mustSendEmailRb = mustSendEmail.toString()
                        .toRequestBody("text/plain".toMediaTypeOrNull())

                    val attachmentPart = createAttachmentPartFromUri(
                        context = application.applicationContext,
                        uri = attachment
                    )

                    sendOmniRomSessionTemplateEmail(
                        sessionId = sessionId,
                        emails = emailsRb,
                        message = messageRb,
                        name = nameRb,
                        assessmentDate = assessmentDateRb,
                        mustSendEmail = mustSendEmailRb,
                        attachment = attachmentPart
                    )
                }
            } catch (e: IOException) {
                e.printStackTrace()
                showMessage("Failed to convert attachment")
            }
        }
    }

    fun createAttachmentPartFromUri(
        context: Context,
        uri: Uri
    ): MultipartBody.Part {

        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/pdf"

        val inputStream = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Unable to open URI")

        val requestBody = inputStream.use {
            it.readBytes().toRequestBody(mimeType.toMediaType())
        }

        return MultipartBody.Part.createFormData(
            name = "attachment",
            filename = "blob", // 🔥 DO NOT CHANGE
            body = requestBody
        )
    }


    private fun sendOmniRomSessionTemplateEmail(
        sessionId: String,
        emails: RequestBody,
        message: RequestBody,
        name: RequestBody,
        assessmentDate: RequestBody,
        mustSendEmail: RequestBody,
        attachment: MultipartBody.Part?
    ) {
        showProgress()

        viewModelScope.launch {
            val response = withContext(Dispatchers.IO) {
                makeApiCall {
                    repository.sendOmniRomSessionTemplateEmail(
                        sessionId,
                        emails,
                        message,
                        name,
                        assessmentDate,
                        mustSendEmail,
                        attachment
                    )
                }
            }

            hideProgress()
            when (response) {
                is ApiResponse.Success -> {
                    showMessage(application.applicationContext.getString(R.string.str_email_send_success))
                }
                is ApiResponse.Error -> {
                    showMessage(response.message)
                }
            }
        }
    }

    fun showChooseCameraBottomSheet(
        context: Context,
        isManualFLow: Boolean,
    ) {
        val dialog = BottomSheetDialog(context)
        val popupBinding =
            BottomsheetChooseCameraBinding.inflate(LayoutInflater.from(context))

        fun saveDataandStartSession(isFrontCam: Boolean) {
            viewModelScope.launch {
                userPreferencesManager.saveCameraType(isFrontCam)
                userPreferencesManager.saveRomManualFlow(isManualFLow)
                if (isManualFLow) {

                    val manual = userPreferencesManager.getRomManualFlow()
                    selectedTimer = "5 Sec"
                }

                 saveSession()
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


    fun toIsoUtc(dateString: String): String {
        // 1️⃣ Normalize input (CRITICAL)
        val normalized = dateString
            .replace("\u00A0", " ")               // non-breaking space
            .replace(Regex("\\s+"), " ")          // multiple spaces
            .trim()
            .uppercase(Locale.ENGLISH)             // AM / PM safety

        // 2️⃣ Case-insensitive formatter
        val formatter = DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("MMMM d, yyyy, h:mm a")
            .toFormatter(Locale.ENGLISH)

        // 3️⃣ Parse safely
        val localDateTime = LocalDateTime.parse(normalized, formatter)

        // 4️⃣ Convert to UTC ISO-8601
        return localDateTime
            .atZone(ZoneId.systemDefault())
            .withZoneSameInstant(ZoneOffset.UTC)
            .format(DateTimeFormatter.ISO_INSTANT)
    }

    private fun getLatestResultPairForExercise(
        exerciseId: String
    ): Pair<ResultSum, RomPatientResultSum>? {

        val pairs = selectedSession?.romPatientResults
            ?.flatMap { parent ->
                (parent.results ?: emptyList()).map { result ->
                    result to parent
                }
            }
            ?.filter { (result, _) ->
                result.romProgramExerciseId == exerciseId
            }
            ?: emptyList()

        return pairs.maxByOrNull {
            it.first.createdAt?.toString() ?: ""
        }
    }



}
