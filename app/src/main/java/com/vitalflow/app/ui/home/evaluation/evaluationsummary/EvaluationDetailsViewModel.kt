package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.repository.EvaluationRepository
import com.vitalflow.app.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EvaluationDetailsViewModel  @Inject constructor(
    private val repository: EvaluationRepository
) : BaseViewModel() {



    private val _evaluationDetailsData = MutableLiveData<MutableList<EvaluationDetailsSummary>?>()
    val evaluationDetailsData: LiveData<MutableList<EvaluationDetailsSummary>?> = _evaluationDetailsData

    val medicalResponse = MutableLiveData<String?>()
    val healthSignREsponse =MutableLiveData<String?>()

    init {

    }

    fun updateLogic(evaluation: EvaluationSession?) {

        var evaluationDataList = ArrayList<EvaluationDetailsSummary>()

        for (i in evaluation?.painAssessments?.indices!!){
            var evaluationData =  EvaluationDetailsSummary()

            evaluationData.bodyPartName = evaluation?.painAssessments!![i].strapiBodyPoint?.name
            evaluationData.painLevel = evaluation?.painAssessments!![i].painLevel
            evaluationData.aggravtingFactor =  evaluation?.painAssessments!![i].
            strapiAggravatingFactors?.mapNotNull { it?.name }?.joinToString(", ")
            evaluationData.relievingFactor = evaluation?.painAssessments!![i].
            strapiRelievingFactors?.mapNotNull { it?.name }?.joinToString(", ")
            evaluationData.cause = evaluation?.painAssessments!![i].
            strapiPainCauses?.mapNotNull { it?.name }?.joinToString(", ")
            evaluationData.duration = evaluation?.painAssessments!![i].strapiPainDuration?.name

            evaluationData.frequency = evaluation?.painAssessments!![i].strapiPainFrequency?.name
            evaluationData.status = evaluation?.painAssessments!![i].strapiPainStatus?.name
            evaluationDataList.add(evaluationData)

        }
        _evaluationDetailsData.postValue(evaluationDataList)

        val healthSigns = evaluation.healthSigns?.strapiHealthSigns?.map { it?.name }?.filterNotNull()?.joinToString("\n")?: ""
        val medicalHistories = evaluation.medicalHistories?.strapiMedicalHistories?.map { it?.name }?.filterNotNull()?.joinToString("\n")?: ""

        medicalResponse.postValue(medicalHistories)
        healthSignREsponse.postValue(healthSigns)
    }


}
