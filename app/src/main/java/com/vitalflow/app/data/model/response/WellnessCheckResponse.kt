package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class WellnessCheckResponse(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("userId")
    val userId: String? = null,

    @SerializedName("clientId")
    val clientId: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("firstName")
    val firstName: String? = null,

    @SerializedName("lastName")
    val lastName: String? = null,

    @SerializedName("fullName")
    val fullName: String? = null,

    @SerializedName("imageUrl")
    val imageUrl: String? = null,

    @SerializedName("mobilePhone")
    val mobilePhone: String? = null,

    @SerializedName("preferredLanguages")
    val preferredLanguages: List<String>? = emptyList(),

    @SerializedName("birthDate")
    val birthDate: String? = null,

    @SerializedName("gender")
    val gender: String? = null,

    @SerializedName("isPregnant")
    val isPregnant: Boolean? = null,

    @SerializedName("imperialHeight")
    val imperialHeight: Double? = null,

    @SerializedName("metricHeight")
    val metricHeight: Int? = null,

    @SerializedName("imperialWeight")
    val imperialWeight: Double? = null,

    @SerializedName("metricWeight")
    val metricWeight: Double? = null,

    @SerializedName("consentPolicyRead")
    val consentPolicyRead: Boolean? = null,

    @SerializedName("consentPolicyAcceptedAt")
    val consentPolicyAcceptedAt: String? = null,

    @SerializedName("preExistingConditionsRead")
    val preExistingConditionsRead: Boolean? = null,

    @SerializedName("patientId")
    val patientId: String? = null,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("avatarColor")
    val avatarColor: String? = null,

    @SerializedName("measurementSystem")
    val measurementSystem: String? = null,

    @SerializedName("isWellnessCheck")
    val isWellnessCheck: Boolean? = null
)
