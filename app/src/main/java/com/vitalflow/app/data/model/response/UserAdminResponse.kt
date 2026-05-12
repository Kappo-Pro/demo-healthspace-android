package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class UserAdminResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("clientId") val clientId: String?,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("active") val active: Boolean?,
    @SerializedName("profile") val profile: Profile?
) {

    data class Profile(
        @SerializedName("id") val id: String?,
        @SerializedName("userId") val userId: String?,
        @SerializedName("clientId") val clientId: String?,
        @SerializedName("email") val email: String?,
        @SerializedName("mobile") var mobile: String?=null,
        @SerializedName("firstName") val firstName: String?,
        @SerializedName("lastName") val lastName: String?,
        @SerializedName("fullName") val fullName: String?,
        @SerializedName("imageUrl") val imageUrl: String?,
        @SerializedName("mobilePhone") val mobilePhone: String?,
        @SerializedName("preferredLanguages") val preferredLanguages: List<Any?>?,
        @SerializedName("birthDate") val birthDate: String?,
        @SerializedName("gender") val gender: String?,
        @SerializedName("isPregnant") val isPregnant: Boolean?,
        @SerializedName("imperialHeight") val imperialHeight: Double?,
        @SerializedName("metricHeight") val metricHeight: Long?,
        @SerializedName("imperialWeight") val imperialWeight: Double?,
        @SerializedName("metricWeight") val metricWeight: Double?,
        @SerializedName("weight") val weight: ArrayList<UserResponse.WeightEntry>?= arrayListOf(),
        @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean?,
        @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean?,
        @SerializedName("patientId") val patientId: String?,
        @SerializedName("role") val role: String?,
        @SerializedName("avatarColor") val avatarColor: String?,
        @SerializedName("measurementSystem") val measurementSystem: String?,
        @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean?
    )

}
