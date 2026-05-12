package com.vitalflow.app.ui.home.evaluation.painassessment

import android.app.Application
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IEvaluationRepository
import com.vitalflow.app.data.domain_repository.ISTRRepository
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.EvaluationResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.PainAssessment
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.databinding.InnerPainAssessementDialogBinding
import com.vitalflow.app.databinding.InnerPainAssessmentSingleSelectionDialogBinding
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.ui.home.evaluation.healthsigns.HealthMedicalAdapter
import com.vitalflow.app.utils.BottomSheetUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PainAssessmentViewModel @Inject constructor(
    private val application: Application,
    private val serApiRepository: ISTRRepository,
    private val evalRepository: IEvaluationRepository
) : BaseViewModel() {




    /*private val _painAssessment = MutableLiveData<PainAssessmentsResponse?>()
    val painAssessment: LiveData<PainAssessmentsResponse?> = _painAssessment*/

     val _aggravatingFacResponse = MutableLiveData<PainOptionsResponse?>()
     val _relievingFacResponse = MutableLiveData<PainOptionsResponse?>()
     val _painCausesResponse =MutableLiveData<PainOptionsResponse?>()
     val _painDurationResponse = MutableLiveData<PainOptionsResponse?>()
     val _painFrequenceResponse = MutableLiveData<PainOptionsResponse?>()
     val  _painStatusResponse = MutableLiveData<PainOptionsResponse?>()


     val _evaluationResponse = MutableLiveData<EvaluationResponse?>()
    val evaluationResponse: LiveData<EvaluationResponse?> = _evaluationResponse

    private val _deleteEvaluationResponse = MutableLiveData<EvaluationSession?>()
    val deleteEvaluationResponse: LiveData<EvaluationSession?> = _deleteEvaluationResponse

    // LiveData for the currently selected body point details
    private val _selectedBodyPointDetails = MutableLiveData<List<PainDetailsItem>>()
    val selectedBodyPointDetails: LiveData<List<PainDetailsItem>> = _selectedBodyPointDetails

    //val bodyPointList = ArrayList<Int>()
    private val _bodyPointList = MutableLiveData<List<Int>>()
    val bodyPointList: LiveData<List<Int>> = _bodyPointList

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var evaluateRequest: EvaluateRequest? = EvaluateRequest()
    var userResponse = SelectedUserDetails()
    val _isFrontBodyVisible = MutableLiveData<Boolean>(true)
    val isFrontBodyVisible: LiveData<Boolean> = _isFrontBodyVisible
    var bodyPartId : String?=null

    private val _intakeValues = MutableLiveData<Triple<String?, String?, Boolean?>>()
    val intakeValues: LiveData<Triple<String?, String?, Boolean?>> = _intakeValues

    //var editBackupPainAssessment: PainAssessment? = null
   var backupPainAssess: MutableList<EvaluateRequest.PainAssessment>?= null

    init {
        //getBodyPoints()
        viewModelScope.launch {
           // getEvaluation("")

            val userDetailsString = userPreferencesManager.selectedUserDetailsFlow.firstOrNull()
            if (!userDetailsString.isNullOrEmpty()) {
                val userDetails = Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                userResponse = userDetails
                getEvaluation(userDetails?.id)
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


    fun toggleBodyView(isFront: Boolean) {
        _isFrontBodyVisible.value = isFront
    }

    fun deleteBodyPointRequest(){
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { evalRepository.evaluate(evaluateRequest) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        showMessage("Selected body point is removed")
                        _deleteEvaluationResponse.postValue(response.data)
                        getEvaluation(userResponse?.id)
                    }
                    is ApiResponse.Error -> {
                        showMessage(response.message)
                    }
                }

            }
        }
    }



    fun painAssessments( bodyPartId: Int?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { evalRepository.painAssessments(bodyPartId.toString()) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        //_painAssessment.postValue(response.data)

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

    fun getAggrevatorFactors( bodyPartId: Int?) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { serApiRepository.getAggravatingFactors(bodyPartId.toString()) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        _aggravatingFacResponse.postValue(response.data)

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }
    }
    suspend  fun loadAllPainOptions(bodyPartId: Int?) {
        showProgress()
      //  viewModelScope.launch {
            val results = fetchAllPainOptions(bodyPartId)
            withContext(Dispatchers.Main) {
                hideProgress()
                results.forEach { (type, painOptions) ->
                    painOptions?.let {
                        when (type) {
                            PainOptionType.AGGRAVATING_FACTORS -> _aggravatingFacResponse.value = it
                            PainOptionType.RELIEVING_FACTORS -> _relievingFacResponse.value = it
                            PainOptionType.PAIN_CAUSES -> _painCausesResponse.value = it
                            PainOptionType.PAIN_DURATIONS -> _painDurationResponse.value = it
                            PainOptionType.PAIN_FREQUENCIES -> _painFrequenceResponse.value = it
                            PainOptionType.PAIN_STATUS -> _painStatusResponse.value = it
                        }
                    }
                }
            }
       // }
    }
    suspend fun fetchAllPainOptions(bodyPartId: Int?): Map<PainOptionType, PainOptionsResponse?> {
        val deferred = mutableMapOf<PainOptionType, Deferred<ApiResponse<PainOptionsResponse>>>()

        for (type in PainOptionType.values()) {
            deferred[type] = CoroutineScope(Dispatchers.IO).async {
                try {
                    makeApiCall {
                        when (type) {
                            PainOptionType.AGGRAVATING_FACTORS -> serApiRepository.getAggravatingFactors(bodyPartId.toString())
                            PainOptionType.RELIEVING_FACTORS -> serApiRepository.getRelievingFactors(bodyPartId.toString())
                            PainOptionType.PAIN_CAUSES -> serApiRepository.getPainCausses(bodyPartId.toString())
                            PainOptionType.PAIN_DURATIONS -> serApiRepository.getPainDurations(bodyPartId.toString())
                            PainOptionType.PAIN_FREQUENCIES -> serApiRepository.getPainFrequencies(bodyPartId.toString())
                            PainOptionType.PAIN_STATUS -> serApiRepository.getsPainStatus(bodyPartId.toString())
                        }
                    }
                } catch (e: Exception) {
                    ApiResponse.Error("Error fetching ${type.name}: ${e.message}")
                }
            }
        }

        val results = mutableMapOf<PainOptionType, PainOptionsResponse?>()
        for ((type, def) in deferred) {
            val response = def.await()
            results[type] = when (response) {
                is ApiResponse.Success -> response.data.copy(type = type.name)
                is ApiResponse.Error -> {
                    withContext(Dispatchers.Main) {
                        hideProgressAndShowMsg(response.message)
                    }
                    null
                }
            }
        }
        return results
    }




    private fun getEvaluation(userID: String?) {

        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { evalRepository.getEvaluation(userID,"1","1")}
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        // _bodyPointList.postValue(null)
                        hideProgress()
                        _evaluationResponse.postValue(response.data)
                        val bodyPointList = ArrayList<Int>()
                        response.data.data?.forEach {
                            it.painAssessments?.forEach {
                                it.strapiBodyPointId?.let { it1 -> bodyPointList.add(it1) }
                            }
                        }

                        _bodyPointList.postValue(bodyPointList)
                        Log.d("evaluation","evaluation api resopnse ${response.data}")
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }
    }
    private fun getBodyPoints() {
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { serApiRepository.getBodyPoints() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        showMessage(response.data.meta.toString())
                    }
                    is ApiResponse.Error -> {
                        showMessage(response.message)
                    }
                }

            }
        }
    }

    fun onAggravatingFactorsSelected(context: Context, title: String): BottomSheetDialog {
        showProgress()
        val data = _aggravatingFacResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        hideProgress()
        return showInnerPainAssementDialog(context, title, data)
    }

    fun onRelievingFactorsSelected(context: Context, title: String): BottomSheetDialog {
        showProgress()
        val data = _relievingFacResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        hideProgress()
        return showInnerPainAssementDialog(context, title, data)
    }

    fun onCausesOfPainSelected(context: Context, title: String): BottomSheetDialog {
        val data = _painCausesResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        return showInnerPainAssementDialog(context, title, data)
    }

    fun onDurationOfPainSelected(context: Context, title: String): BottomSheetDialog {
        val data = _painDurationResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        return showInnerPainAssementSingleDialog(context, title, data)
    }

    fun onFrequencyOfPainSelected(context: Context, title: String): BottomSheetDialog {
        val data = _painFrequenceResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        return showInnerPainAssementSingleDialog(context, title, data)
    }

    fun onPainStatusSelected(context: Context, title: String): BottomSheetDialog {

        val data = _painStatusResponse.value?.data
            ?.map { factor ->
                PainOptionsResponse.PainFactor(
                    id = factor.id,
                    name = factor.name,
                    locale = factor.locale
//                    attributes = factor.attributes?.let { attributes ->
//                        PainOptionsResponse.AttributeDetails(
//                            name = attributes.name,
//                            locale = attributes.locale
//                        )
//                    }
                )
            }.orEmpty()
        return showInnerPainAssementSingleDialog(context, title, data)
    }





    private fun updateMenuItems(
        title: String,
        response: PainOptionsResponse?,
        menuItems: MutableList<PainDetailsItem>
    ) {
        val item = menuItems.find { it.title == title } ?: return
        item.selectedOptions = when (title) {
            "Aggravating Factors" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiAggravatingFactorsIds
                ?.mapNotNull { id ->
                    id?.let { nonNullId ->
                        response?.data?.find { it.id == nonNullId }
                           ?.name?.let { Pair(nonNullId, it) }
                    }
                } ?: emptyList()
            "Relieving Factors" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiRelievingFactorsIds
                ?.mapNotNull { id ->
                    id?.let { nonNullId ->
                        response?.data?.find { it.id == nonNullId }
                            ?.name?.let { Pair(nonNullId, it) }
                    }
                } ?: emptyList()
            "Causes" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainCausesIds
                ?.mapNotNull { id ->
                    id?.let { nonNullId ->
                        response?.data?.find { it.id == nonNullId }
                          ?.name?.let { Pair(nonNullId, it) }
                    }
                } ?: emptyList()
            "Duration" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainDurationId?.let { id ->
                response?.data?.find { it.id == id }?.name?.let { listOf(Pair(id, it)) }
            } ?: emptyList()
            "Frequency" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainFrequencyId?.let { id ->
                response?.data?.find { it.id == id }?.name?.let { listOf(Pair(id, it)) }
            } ?: emptyList()
            "Status" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainStatusId?.let { id ->
                response?.data?.find { it.id == id }?.name?.let { listOf(Pair(id, it)) }
            } ?: emptyList()
            else -> emptyList()
        }
    }
    fun showInnerPainAssementDialog(
        context: Context,
        title: String,
        healthSignsList: List<PainOptionsResponse.PainFactor>
    ): BottomSheetDialog {
        val dialog = BottomSheetDialog(context)
        val popupBinding = InnerPainAssessementDialogBinding.inflate(LayoutInflater.from(context))
        popupBinding.tvTitle.text = title
        popupBinding.rv1.layoutManager = LinearLayoutManager(context)


        val workingList = healthSignsList.map { it.copy() }.toMutableList()


        lateinit var healthSignsAdapter: HealthMedicalAdapter

        healthSignsAdapter = HealthMedicalAdapter(object : HealthMedicalAdapter.ItemClickListener {
            override fun onItemClicked(item: PainOptionsResponse.PainFactor) {

                when {
                    title.equals("Aggravating Factors", ignoreCase = true) -> handleAggravating(item)
                    title.equals("Relieving Factors", ignoreCase = true) -> handleRelieving(item)
                    title.equals("Causes", ignoreCase = true) -> handlePainCauses(item)
                }


                val updatedIds = getSelectedIdsForTitle(title).toSet()
                for (i in workingList.indices) {
                    workingList[i].selected = updatedIds.contains(workingList[i].id)
                }

                try {
                    healthSignsAdapter.submitList(workingList.toList())
                    healthSignsAdapter.notifyDataSetChanged()
                } catch (e: NoSuchMethodError) {
                    healthSignsAdapter.notifyDataSetChanged()
                }
            }
        })


        val selectedIds = getSelectedIdsForTitle(title).toSet()
        for (i in workingList.indices) {
            workingList[i].selected = selectedIds.contains(workingList[i].id)
        }


        popupBinding.rv1.adapter = healthSignsAdapter
        popupBinding.rv1.addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))


        try {
            healthSignsAdapter.submitList(workingList.toList())
        } catch (e: NoSuchMethodError) {
            healthSignsAdapter.notifyDataSetChanged()
        }


        popupBinding.btnSubmit.setOnClickListener { dialog.dismiss() }
        popupBinding.ivLeftArrow.setOnClickListener { dialog.dismiss() }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
        return dialog
    }




    fun showInnerPainAssementSingleDialog(context: Context, title: String, healthSignsList: List<PainOptionsResponse.PainFactor>): BottomSheetDialog {
        val dialog = BottomSheetDialog(context)
        val popupBinding = InnerPainAssessmentSingleSelectionDialogBinding.inflate(LayoutInflater.from(context))

        popupBinding.tvTitle.text = title
        popupBinding.rv1.layoutManager = LinearLayoutManager(context)

        val healthSignsAdapter = HealthMedicalAdapter(object : HealthMedicalAdapter.ItemClickListener {
            override fun onItemClicked(item: PainOptionsResponse.PainFactor) {
                val currentAssessment = getCurrentPainAssessment() ?: return
                when {
                    title.equals("Duration", ignoreCase = true) -> {
                        currentAssessment.strapiPainDurationId = item.id
                    }
                    title.equals("Frequency", ignoreCase = true) -> {
                        currentAssessment.strapiPainFrequencyId = item.id
                    }
                    title.equals("Status", ignoreCase = true) -> {
                        currentAssessment.strapiPainStatusId = item.id
                    }
                }
                dialog.dismiss()
            }
        }, false)

        val selectedIds = getSelectedIdsForTitle(title)
        healthSignsList.forEach { healthSign ->
            healthSign.selected = selectedIds.contains(healthSign.id)
        }
        popupBinding.rv1.adapter = healthSignsAdapter
        healthSignsAdapter.submitList(healthSignsList)

        popupBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        popupBinding.ivLeftArrow.setOnClickListener {
            dialog.dismiss()
        }

        dialog.setContentView(popupBinding.root)
        dialog.show()
        return dialog
    }



    fun handleAggravating(item: PainOptionsResponse.PainFactor) {
        val currentAssessment = getCurrentPainAssessment() ?: return

        val aggravatingFactors = currentAssessment.strapiAggravatingFactorsIds ?: mutableListOf()

        toggleItemInList(item.id, aggravatingFactors)
        currentAssessment.strapiAggravatingFactorsIds = aggravatingFactors // Save the updated list
        Log.d("handleAggravating", "Updated Aggravating Factors List: $aggravatingFactors")
        // Save updated evaluateRequest here if necessary (e.g., in repository or view model)
    }

    fun handleRelieving(item: PainOptionsResponse.PainFactor) {
        val currentAssessment = getCurrentPainAssessment() ?: return
        val relievingFactors = currentAssessment.strapiRelievingFactorsIds ?: mutableListOf()

        val noneOption = _relievingFacResponse.value?.data?.firstOrNull {
            it.name.equals("None of the above", ignoreCase = true)
        }?.id

        if (noneOption != null && item.id == noneOption) {
            relievingFactors.clear()
            relievingFactors.add(noneOption)
        } else {
            if (noneOption != null && relievingFactors.contains(noneOption)) {
                relievingFactors.remove(noneOption)
            }
            toggleItemInList(item.id, relievingFactors)
        }
        currentAssessment.strapiRelievingFactorsIds = relievingFactors
        Log.d("handleRelieving", "Updated Relieving Factors List: $relievingFactors")
    }



    fun handlePainCauses(item: PainOptionsResponse.PainFactor) {
        val currentAssessment = getCurrentPainAssessment() ?: return

        val painCauses = currentAssessment.strapiPainCausesIds ?: mutableListOf()

        val noneOption = _painCausesResponse.value?.data?.firstOrNull {
            it.name.equals("No obvious reason", ignoreCase = true)
        }?.id
        if (noneOption != null && item.id == noneOption) {
            painCauses.clear()
            painCauses.add(noneOption)
        } else {
            if (noneOption != null && painCauses.contains(noneOption)) {
                painCauses.remove(noneOption)
            }
            toggleItemInList(item.id, painCauses)
        }

        currentAssessment.strapiPainCausesIds = painCauses
        Log.d("handlePainCauses", "Updated Pain Causes List: $painCauses")
    }

    fun toggleItemInList(itemId: Int?, list: MutableList<Int?>) {
        if (itemId == null) return

        if (list.contains(itemId)) {
            list.remove(itemId)
            Log.d("toggleItemInList", "Removed ID: $itemId")
        } else {
            list.add(itemId)
            Log.d("toggleItemInList", "Added ID: $itemId")
        }
    }

    fun getCurrentPainAssessment(): EvaluateRequest.PainAssessment? {
        if (evaluateRequest == null) {
            Log.e("getCurrentPainAssessment", "evaluateRequest is null")
            return null
        }

        // Ensure painAssessments is not empty
        val painAssessments = evaluateRequest?.painAssessments ?: mutableListOf()

        // If it's empty, initialize a new PainAssessment and add it
        if (painAssessments.isEmpty()) {
            val newPainAssessment = EvaluateRequest.PainAssessment()
            painAssessments.add(newPainAssessment)
            evaluateRequest?.painAssessments = painAssessments
        }

        return painAssessments.firstOrNull()
    }

    fun getSelectedIdsForTitle(title: String): List<Int> {
        // This function will return the list of selected IDs based on the category (title)
        return when (title) {
            "Aggravating Factors" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiAggravatingFactorsIds
                ?.filterNotNull() ?: emptyList()
            "Relieving Factors" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiRelievingFactorsIds
                ?.filterNotNull() ?: emptyList()
            "Causes" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainCausesIds
                ?.filterNotNull() ?: emptyList()
            "Duration" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainDurationId
                ?.let { listOf(it) } ?: emptyList()
            "Frequency" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainFrequencyId
                ?.let { listOf(it) } ?: emptyList()
            "Status" -> evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainStatusId
                ?.let { listOf(it) } ?: emptyList()
            else -> emptyList()
        }
    }


    fun getEvalutionJsonString(): String? {
        transFormResponseToReqeust()
        updateMedicalAndHealthData()

     evaluateRequest?.painAssessments?.removeDuplicatesByBodyPoint()

        val gson = Gson()
        return gson.toJson(evaluateRequest)
    }


    fun updateEvaluateLogic(progress: Int, bodyPartId: Int?) {
        evaluateRequest?.painAssessments?.get(0)?.strapiBodyPointId = bodyPartId
        evaluateRequest?.painAssessments?.get(0)?.userId = userResponse.id
        evaluateRequest?.painAssessments?.get(0)?.painLevel = progress
        evaluateRequest?.userId = userResponse.id
        this.bodyPartId = bodyPartId.toString()

        val bodyPointIdsList = bodyPointList.value?.toMutableList() ?: mutableListOf()

        if (bodyPartId != null && bodyPointIdsList.find { it == bodyPartId } == null) {
            bodyPointIdsList.add(bodyPartId)
           _bodyPointList.postValue(bodyPointIdsList)
       }

        updateToEvaluateResponse()

      //  transFormResponseToReqeust(bodyPartId.toString())
    }

    fun MutableList<EvaluateRequest.PainAssessment>.removeDuplicatesByBodyPoint() {
        val uniqueMap = LinkedHashMap<Int, EvaluateRequest.PainAssessment>()

        for (item in this) {
            val key = item.strapiBodyPointId ?: continue
            uniqueMap[key] = item
        }

        clear()
        addAll(uniqueMap.values)
    }


    /* fun updateEvaluateLogic(progress: Int, bodyPartId: Int?) {
         if (bodyPartId == null) return

         // Update RESPONSE only (single source of truth)
         updateToEvaluateResponse()

         // Track selected body points (UI purpose)
         val bodyPointIdsList = bodyPointList.value?.toMutableList() ?: mutableListOf()
         if (!bodyPointIdsList.contains(bodyPartId)) {
             bodyPointIdsList.add(bodyPartId)
             _bodyPointList.value = bodyPointIdsList
         }
     }*/



    fun updateToEvaluateResponse() {
        val clientList = evaluateRequest?.painAssessments.orEmpty()
            .mapNotNull { req -> mapRequestToResponsePainAssessment(req) }

        viewModelScope.launch(Dispatchers.Main) {
            val current = _evaluationResponse.value
            val baseResponse = current ?: EvaluationResponse(
                data = listOf(
                    EvaluationSession(
                        id = null,
                        userId = evaluateRequest?.userId,
                        painAssessments = emptyList()
                    )
                ),
                pagination = null
            )

            val sessions = baseResponse.data?.toMutableList() ?: mutableListOf()
            if (sessions.isEmpty()) {
                sessions.add(
                    EvaluationSession(
                        id = null,
                        userId = evaluateRequest?.userId,
                        painAssessments = emptyList()
                    )
                )
            }

            val first = sessions[0]
            val existing = first.painAssessments?.toMutableList() ?: mutableListOf()

            val existingById = existing
                .mapNotNull { pa -> pa.strapiBodyPointId?.toString()?.let { it to pa } }
                .toMap()
                .toMutableMap()

            clientList.forEach { clientPain ->
                val key = clientPain.strapiBodyPointId?.toString()
                if (key == null) {

                    existing.add(clientPain)
                } else {
                    if (existingById.containsKey(key)) {

                        val idx = existing.indexOfFirst { it.strapiBodyPointId?.toString() == key }
                        if (idx >= 0) existing[idx] = clientPain
                        existingById[key] = clientPain
                    } else {
                        existing.add(clientPain)
                        existingById[key] = clientPain
                    }
                }
            }


            val updatedFirst = first.copy(painAssessments = existing.toList())
            sessions[0] = updatedFirst


            val updatedResponse = baseResponse.copy(data = sessions.toList())

         //   evaluateRequest = EvaluateRequest()
            _evaluationResponse.value = updatedResponse
            Log.d("evaluationRsponse","evaluation response ${evaluationResponse.value}")
        }
    }




    fun mapRequestToResponsePainAssessment(req: EvaluateRequest.PainAssessment?): PainAssessment? {
        if (req == null) return null

        return PainAssessment(
            id = req.id,
            userId = req.userId,
            strapiBodyPointId = req.strapiBodyPointId,
            strapiAggravatingFactorsIds = req.strapiAggravatingFactorsIds?.filterNotNull(),
            strapiRelievingFactorsIds = req.strapiRelievingFactorsIds?.filterNotNull(),
            strapiPainCausesIds = req.strapiPainCausesIds?.filterNotNull(),
            strapiPainDurationId = req.strapiPainDurationId,
            strapiPainFrequencyId = req.strapiPainFrequencyId,
            strapiPainStatusId = req.strapiPainStatusId,
            painLevel = req.painLevel,
            notes = req.notes,
            createdAt = null,
            updatedAt = null,
            evaluationSessionId = null,
            strapiBodyPoint = null,
            strapiAggravatingFactors = null,
            strapiRelievingFactors = null,
            strapiPainCauses = null,
            strapiPainDuration = null,
            strapiPainFrequency = null,
            strapiPainStatus = null
        )
    }


    fun transFormResponseToReqeust() {

        // Always rebuild request from scratch
       // Log.d("evaluate.pain", "as ${evaluateRequest?.painAssessments}")
        evaluateRequest?.painAssessments = mutableListOf()

        val response = evaluationResponse.value ?: return
        val sessions = response.data ?: return

        // These are fine to re-create every time
        evaluateRequest?.healthSigns = EvaluateRequest.HealthSigns()
        evaluateRequest?.medicalHistories = EvaluateRequest.MedicalHistories()

        // Used ONLY to avoid duplicates
        val seenBodyPointIds = mutableSetOf<String>()

        for (session in sessions) {
            val painAssessments = session.painAssessments ?: continue

            for (painData in painAssessments) {
                val bodyPointId = painData.strapiBodyPointId ?: continue
                val key = bodyPointId.toString()

                // Prevent duplicates across sessions
                if (seenBodyPointIds.contains(key)) continue

                val painAssessment = EvaluateRequest.PainAssessment().apply {
                    userId = painData.userId
                    strapiBodyPointId = bodyPointId
                    painLevel = painData.painLevel
                    strapiAggravatingFactorsIds =
                        painData.strapiAggravatingFactorsIds?.toMutableList() ?: mutableListOf()
                    strapiRelievingFactorsIds =
                        painData.strapiRelievingFactorsIds?.toMutableList() ?: mutableListOf()
                    strapiPainCausesIds =
                        painData.strapiPainCausesIds?.toMutableList() ?: mutableListOf()
                    strapiPainDurationId = painData.strapiPainDurationId
                    strapiPainFrequencyId = painData.strapiPainFrequencyId
                    strapiPainStatusId = painData.strapiPainStatusId
                    id = painData.id
                }

                evaluateRequest?.painAssessments?.add(painAssessment)
                seenBodyPointIds.add(key)
            }
        }

        // Optional safety log
        Log.d(
            "EvaluateRequest",
            "Final painAssessments count = ${evaluateRequest?.painAssessments?.size}"
        )
    }




    fun transformSelectedPainAssessment(painAssessmentSelected: PainAssessment?) {
        painAssessmentSelected?.let { painData ->
            val painAssessment = EvaluateRequest.PainAssessment().apply {
                userId = painData.userId
                strapiBodyPointId = painData.strapiBodyPointId
                painLevel = painData.painLevel
                strapiAggravatingFactorsIds = painData.strapiAggravatingFactorsIds?.toMutableList() ?: mutableListOf()
                strapiRelievingFactorsIds = painData.strapiRelievingFactorsIds?.toMutableList() ?: mutableListOf()
                strapiPainCausesIds = painData.strapiPainCausesIds?.toMutableList() ?: mutableListOf()
                strapiPainDurationId = painData.strapiPainDurationId
                strapiPainFrequencyId = painData.strapiPainFrequencyId
                strapiPainStatusId = painData.strapiPainStatusId
                id = painData.id
                isNew = true
            }

            evaluateRequest = EvaluateRequest()
            evaluateRequest?.painAssessments?.add(painAssessment)
        }
    }
        fun updateMedicalAndHealthData(){
            evaluateRequest?.userId = userResponse.id
            if ((evaluationResponse.value?.data?.size ?: 0) > 0) {
                val painAssessmentData = evaluationResponse.value?.data?.get(0)
                if (painAssessmentData != null) {
                    evaluateRequest?.healthSigns?.strapiHealthSignsIds =
                        painAssessmentData.healthSigns?.strapiHealthSignsIds?.toMutableList()
                            ?: mutableListOf()
                    evaluateRequest?.healthSigns?.id = painAssessmentData.healthSigns?.id
                    evaluateRequest?.healthSigns?.userId = userResponse.id

                    evaluateRequest?.medicalHistories?.strapiMedicalHistoriesIds =
                        painAssessmentData.medicalHistories?.strapiMedicalHistoriesIds?.toMutableList()
                            ?: mutableListOf()
                    evaluateRequest?.medicalHistories?.id = painAssessmentData.medicalHistories?.id
                    evaluateRequest?.medicalHistories?.userId = userResponse.id
                }
            }
        }

    fun removeBodyPoint(bodyPartId: Int?) {
        val currentList = _bodyPointList.value.orEmpty()


        if (currentList.contains(bodyPartId)) {

            val updatedList = currentList.toMutableList().apply {
                remove(bodyPartId)
            }
            _bodyPointList.value = updatedList
        } else {

            Log.w("ViewModel", "Body part $bodyPartId not found in list")
        }
    }

    fun removePainAssessmentLocally(bodyPartId: Int?) {
        viewModelScope.launch(Dispatchers.Main) {
            val current = _evaluationResponse.value

            if (current == null) {
                removeBodyPoint(bodyPartId)
                transFormResponseToReqeust()
                updateMedicalAndHealthData()
                showMessage("Deleted the selected body point")
                return@launch
            }


            val sessions = current.data?.toMutableList() ?: mutableListOf()
            for (i in sessions.indices) {
                val session = sessions[i]
                val filtered = session.painAssessments
                    ?.filterNot { it.strapiBodyPointId == bodyPartId }
                    ?: emptyList()
                sessions[i] = session.copy(painAssessments = filtered)
            }

            val updatedResponse = current.copy(data = sessions.toList())
            _evaluationResponse.value = updatedResponse


            evaluateRequest = EvaluateRequest()
            transFormResponseToReqeust()
            updateMedicalAndHealthData()


            removeBodyPoint(bodyPartId)

            showMessage("Deleted the selected body point")
        }
    }
}
enum class PainOptionType {
    AGGRAVATING_FACTORS,
    RELIEVING_FACTORS,
    PAIN_CAUSES,
    PAIN_DURATIONS,
    PAIN_FREQUENCIES,
    PAIN_STATUS
}
