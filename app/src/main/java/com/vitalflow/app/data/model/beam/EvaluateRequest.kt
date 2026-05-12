package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class EvaluateRequest(
    @SerializedName("userId") var userId: String? = null,
    @SerializedName("painAssessments") var painAssessments: MutableList<PainAssessment> = mutableListOf(),
    @SerializedName("healthSigns") var healthSigns: HealthSigns? = null,
    @SerializedName("medicalHistories") var medicalHistories: MedicalHistories? = null
){


data class PainAssessment(
    @SerializedName("userId") var userId: String? = null,
    @SerializedName("painLevel") var painLevel: Int? = null,
    @SerializedName("strapiBodyPointId") var strapiBodyPointId: Int? = null,
    @SerializedName("strapiAggravatingFactorsIds") var strapiAggravatingFactorsIds: MutableList<Int?> = mutableListOf(),
    @SerializedName("strapiRelievingFactorsIds") var strapiRelievingFactorsIds: MutableList<Int?> = mutableListOf(),
    @SerializedName("strapiPainCausesIds") var strapiPainCausesIds: MutableList<Int?> = mutableListOf(),
    @SerializedName("strapiPainDurationId") var strapiPainDurationId: Int? = null,
    @SerializedName("strapiPainFrequencyId") var strapiPainFrequencyId: Int? = null,
    @SerializedName("strapiPainStatusId") var strapiPainStatusId: Int? = null,
    @SerializedName("notes") var notes: String? = "",
    @SerializedName("id") var id: String? = null,
    @SerializedName("isNew") var isNew: Boolean? = false
)

data class HealthSigns(
    @SerializedName("strapiHealthSignsIds") var strapiHealthSignsIds: MutableList<Int?> = mutableListOf(),
    @SerializedName("notes") var notes: String? = "",
    @SerializedName("id") var id: String? = null,
    @SerializedName("userId") var userId: String? = null
)

data class MedicalHistories(
    @SerializedName("strapiMedicalHistoriesIds") var strapiMedicalHistoriesIds: MutableList<Int?> = mutableListOf(),
    @SerializedName("notes") var notes: String? = "",
    @SerializedName("id") var id: String? = null,
    @SerializedName("userId") var userId: String? = null
)

}
