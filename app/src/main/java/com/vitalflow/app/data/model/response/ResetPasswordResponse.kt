package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ResetPasswordResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("isPhysiotherapistAssociated") val isPhysiotherapistAssociated: Boolean? = null,
    @SerializedName("isPatientAssociated") val isPatientAssociated: Boolean? = null,
    @SerializedName("profile") val profile: Profile? = null
) {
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
        @SerializedName("imperialHeight") val imperialHeight: Double? = null,
        @SerializedName("metricHeight") val metricHeight: Long? = null,
        @SerializedName("imperialWeight") val imperialWeight: Long? = null,
        @SerializedName("metricWeight") val metricWeight: Long? = null,
        @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean? = null,
        @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean? = null,
        @SerializedName("patientId") val patientId: String? = null,
        @SerializedName("role") val role: String? = null,
        @SerializedName("avatarColor") val avatarColor: String? = null,
        @SerializedName("measurementSystem") val measurementSystem: String? = null,
        @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean? = null,
        @SerializedName("weight") val weight: List<Weight>? = null
    )

    data class Weight(
        @SerializedName("id") val id: String? = null,
        @SerializedName("imperialWeight") val imperialWeight: Long? = null,
        @SerializedName("metricWeight") val metricWeight: Long? = null,
        @SerializedName("profileId") val profileId: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null
    )
}

