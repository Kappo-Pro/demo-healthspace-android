package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class EvaluationResponse(
    @SerializedName("data") val data: List<EvaluationSession>? = null,
    @SerializedName("pagination") val pagination: Pagination? = null
)

data class EvaluationSession(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("createdAt") var createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("reportsId") val reportsId: String? = null,
    @SerializedName("painAssessments") var painAssessments: List<PainAssessment>? = null,
    @SerializedName("healthSigns") val healthSigns: HealthSigns? = null,
    @SerializedName("medicalHistories") val medicalHistories: MedicalHistories? = null,
    @SerializedName("activityStream") val activityStream: List<ActivityStream>? = null,
    @SerializedName("activityStreamEvaluation") val activityStreamEvaluation: List<Any>? = null,
    @SerializedName("activityStreamFeedback") val activityStreamFeedback: List<Any>? = null
)

data class PainAssessment(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("strapiBodyPointId") val strapiBodyPointId: Int? = null,
    @SerializedName("strapiAggravatingFactorsIds") val strapiAggravatingFactorsIds: List<Int>? = null,
    @SerializedName("strapiRelievingFactorsIds") val strapiRelievingFactorsIds: List<Int>? = null,
    @SerializedName("strapiPainCausesIds") val strapiPainCausesIds: List<Int>? = null,
    @SerializedName("strapiPainDurationId") val strapiPainDurationId: Int? = null,
    @SerializedName("strapiPainFrequencyId") val strapiPainFrequencyId: Int? = null,
    @SerializedName("strapiPainStatusId") val strapiPainStatusId: Int? = null,
    @SerializedName("painLevel") val painLevel: Int? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("createdAt") var createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("evaluationSessionId") val evaluationSessionId: String? = null,
    @SerializedName("strapiBodyPoint") val strapiBodyPoint: StrapiBodyPoint? = null,
    @SerializedName("strapiAggravatingFactors") val strapiAggravatingFactors: List<StrapiFactor>? = null,
    @SerializedName("strapiRelievingFactors") val strapiRelievingFactors: List<StrapiFactor>? = null,
    @SerializedName("strapiPainCauses") val strapiPainCauses: List<StrapiFactor>? = null,
    @SerializedName("strapiPainDuration") val strapiPainDuration: StrapiFactor? = null,
    @SerializedName("strapiPainFrequency") val strapiPainFrequency: StrapiFactor? = null,
    @SerializedName("strapiPainStatus") val strapiPainStatus: StrapiFactor? = null
)

// Corrected StrapiBodyPoint
data class StrapiBodyPoint(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("position") val position: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null
)

// Corrected StrapiFactor (used for Aggravating, Relieving, Pain Causes, Duration, Frequency, Status)
data class StrapiFactor(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null
)

data class HealthSigns(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("strapiHealthSignsIds") val strapiHealthSignsIds: List<Int>? = null,
    @SerializedName("evaluationSessionId") val evaluationSessionId: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("strapiHealthSigns") val strapiHealthSigns: List<StrapiHealthSign>? = null
)

// Corrected StrapiHealthSign
data class StrapiHealthSign(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null
)

data class MedicalHistories(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("strapiMedicalHistoriesIds") val strapiMedicalHistoriesIds: List<Int>? = null,
    @SerializedName("evaluationSessionId") val evaluationSessionId: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("strapiMedicalHistories") val strapiMedicalHistories: List<StrapiMedicalHistory>? = null
)

// Corrected StrapiMedicalHistory
data class StrapiMedicalHistory(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null
)

data class ActivityStream(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("physioterapistId") val physiotherapistId: String? = null,
    @SerializedName("romSessionId") val romSessionId: String? = null,
    @SerializedName("evaluationSessionId") val evaluationSessionId: String? = null,
    @SerializedName("programId") val programId: String? = null,
    @SerializedName("programSessionId") val programSessionId: String? = null,
    @SerializedName("surveyId") val surveyId: String? = null,
    @SerializedName("surveyResultId") val surveyResultId: String? = null,
    @SerializedName("romProgramId") val romProgramId: String? = null,
    @SerializedName("rehabSessionId") val rehabSessionId: String? = null, // Added missing field
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class Pagination(
    @SerializedName("total") val total: Int? = null,
    @SerializedName("pageCount") val pageCount: Int? = null,
    @SerializedName("currentPage") val currentPage: Int? = null,
    @SerializedName("perPage") val perPage: Int? = null,
    @SerializedName("from") val from: Int? = null,
    @SerializedName("to") val to: Int? = null
)

