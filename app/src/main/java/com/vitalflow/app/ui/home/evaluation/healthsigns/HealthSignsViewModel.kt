package com.vitalflow.app.ui.home.evaluation.healthsigns

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IEvaluationRepository
import com.vitalflow.app.data.domain_repository.ISTRRepository
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HealthSignsViewModel @Inject constructor(
    private val evalRepository: IEvaluationRepository,
    private val serApiReposirtoy: ISTRRepository,
) : BaseViewModel() {

    private val _healthSignResponse = MutableLiveData<ArrayList<PainOptionsResponse.PainFactor>?>()
    val healthSignResponse: LiveData<ArrayList<PainOptionsResponse.PainFactor>?> = _healthSignResponse

     var evaluateRequestData: EvaluateRequest? = null
    internal val healthSignsList = mutableSetOf<Int?>()

    init {
        getMedicalSigns()
    }

    fun setEvaluateRequest(request: EvaluateRequest) {
        evaluateRequestData = request
    }

    fun getMedicalSigns() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { serApiReposirtoy.healthSignOptions() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        markSelectedItems(response.data.data)
                        _healthSignResponse.postValue(response.data.data)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun addOrRemoveHealthSign(item: PainOptionsResponse.PainFactor) {
        val isNoneOfTheAbove = item?.name.equals("None of the above", ignoreCase = true)

        if (isNoneOfTheAbove) {
            if (healthSignsList.contains(item.id)) {
                healthSignsList.remove(item.id)
            } else {
                healthSignsList.clear()
                healthSignsList.add(item.id)
                _healthSignResponse.value?.forEach { it.selected = false }
            }
        } else {

            val noneOfTheAboveId = _healthSignResponse.value?.find {
                it?.name.equals("None of the above", ignoreCase = true)
            }?.id

            if (noneOfTheAboveId != null && healthSignsList.contains(noneOfTheAboveId)) {
                healthSignsList.remove(noneOfTheAboveId)
            }

            if (healthSignsList.contains(item.id)) {
                healthSignsList.remove(item.id)
            } else {
                healthSignsList.add(item.id)
            }
        }

        // Update UI
        markSelectedItems(_healthSignResponse.value)
        updateEvaluateRequest()
        _healthSignResponse.value = _healthSignResponse.value?.toList() as ArrayList<PainOptionsResponse.PainFactor>?
    }




    fun setSelectedHealthSigns(selectedIds: List<Int?>) {
        healthSignsList.clear()
        healthSignsList.addAll(selectedIds)
    }

    private fun markSelectedItems(responseData: ArrayList<PainOptionsResponse.PainFactor>?) {
        responseData?.forEach { healthSign ->
            healthSign.selected = healthSignsList.contains(healthSign.id)
        }
    }

    private fun updateEvaluateRequest() {
        if (evaluateRequestData?.healthSigns == null) {
            evaluateRequestData?.healthSigns = EvaluateRequest.HealthSigns()
        }
        evaluateRequestData?.healthSigns?.strapiHealthSignsIds = healthSignsList.toMutableList()
        Log.d("UpdatedEvaluateRequest", "Updated IDs: ${evaluateRequestData?.healthSigns?.strapiHealthSignsIds}")
    }
}

