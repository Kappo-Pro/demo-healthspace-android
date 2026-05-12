package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ActivityStreamResponse(
    @SerializedName("data") val data: List<DataItem>? = null,
    @SerializedName("pagination") val pagination: Pagination? = null
) {
    data class DataItem(
        @SerializedName("id") val id: String? = null,
        @SerializedName("userId") val userId: String? = null,
        @SerializedName("physioterapistId") val physiotherapistId: String? = null,
        @SerializedName("activityStreamId") val activityStreamId: String? = null,
        @SerializedName("activityStreamFeedbackId") val activityStreamFeedbackId: String? = null,
        @SerializedName("activityStreamEvaluationId") val activityStreamEvaluationId: String? = null,
        @SerializedName("activityStreamPostId") val activityStreamPostId: String? = null,
        @SerializedName("read") val read: Boolean? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("physioterapist") val physiotherapist: Physiotherapist? = null,
        @SerializedName("activityStream") val activityStream: ActivityStream? = null,
        @SerializedName("activityStreamFeedback") val activityStreamFeedback: Any? = null,
        @SerializedName("activityStreamEvaluation") val activityStreamEvaluation: Any? = null,
        @SerializedName("activityStreamPost") val activityStreamPost: ActivityStreamPost? = null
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
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null
    )

    data class ActivityStreamPost(
        @SerializedName("id") val id: String? = null,
        @SerializedName("userId") val userId: String? = null,
        @SerializedName("physioterapistId") val physiotherapistId: String? = null,
        @SerializedName("message") val message: String? = null,
        @SerializedName("activityStreamId") val activityStreamId: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("activityStreamPostMedia") val activityStreamPostMedia: List<ActivityStreamMedia>? = null
    )

    data class ActivityStreamMedia(
        @SerializedName("id") val id: String? = null,
        @SerializedName("activityStreamPostId") val activityStreamPostId: String? = null,
        @SerializedName("image") val image: String? = null,
        @SerializedName("video") val video: String? = null,
        @SerializedName("jobId") val jobId: String? = null,
        @SerializedName("processing") val processing: Boolean? = false,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null
    )

    data class Physiotherapist(
        @SerializedName("id") val id: String? = null,
        @SerializedName("clientId") val clientId: String? = null,
        @SerializedName("fusionAuthUserId") val fusionAuthUserId: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("active") val active: Boolean? = null,
        @SerializedName("isPhysiotherapistAssociated") val isPhysiotherapistAssociated: Boolean? = null,
        @SerializedName("isPatientAssociated") val isPatientAssociated: Boolean? = null,
        @SerializedName("profile") val profile: Profile? = null
    )

    data class Profile(
        @SerializedName("id") val id: String? = null,
        @SerializedName("userId") val userId: String? = null,
        @SerializedName("clientId") val clientId: String? = null,
        @SerializedName("email") val email: String? = null,
        @SerializedName("firstName") val firstName: String? = null,
        @SerializedName("lastName") val lastName: String? = null,
        @SerializedName("fullName") val fullName: String? = null,
        @SerializedName("imageUrl") val imageUrl: String? = null,
        @SerializedName("mobilePhone") val mobilePhone: String? = null,
        @SerializedName("preferredLanguages") val preferredLanguages: List<String>? = null,
        @SerializedName("birthDate") val birthDate: String? = null,
        @SerializedName("gender") val gender: String? = null,
        @SerializedName("isPregnant") val isPregnant: Boolean? = null,
        @SerializedName("imperialHeight") val imperialHeight: String? = null,
        @SerializedName("metricHeight") val metricHeight: String? = null,
        @SerializedName("imperialWeight") val imperialWeight: String? = null,
        @SerializedName("metricWeight") val metricWeight: String? = null,
        @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean? = null,
        @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean? = null,
        @SerializedName("patientId") val patientId: String? = null,
        @SerializedName("role") val role: String? = null,
        @SerializedName("avatarColor") val avatarColor: String? = null,
        @SerializedName("measurementSystem") val measurementSystem: String? = null,
        @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean? = null
    )

    data class Pagination(
        @SerializedName("hasNextPage") val hasNextPage: Boolean? = null,
        @SerializedName("hasPreviousPage") val hasPreviousPage: Boolean? = null,
        @SerializedName("startCursor") val startCursor: String? = null,
        @SerializedName("endCursor") val endCursor: String? = null
    )
}

