package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SelectedUserDetails(
    @SerializedName("id") var id: String?=null,
    @SerializedName("clientId") var clientId: String?=null,
    @SerializedName("fusionAuthUserId") var fusionAuthUserId: String?=null,
    @SerializedName("createdAt") var createdAt: String?=null,
    @SerializedName("updatedAt") var updatedAt: String?=null,
    @SerializedName("active") var active: Boolean?=null,
    @SerializedName("profile") var data: UserDataDetails?=null
)
{
    data class UserDataDetails(
        @SerializedName("email") var email: String?=null,
        @SerializedName("mobile") var mobile: String?=null,
        @SerializedName("firstName") var firstName: String?=null,
        @SerializedName("fullName") var fullName: String?=null,
        @SerializedName("lastName") var lastName: String?=null,
        @SerializedName("birthDate") var birthDate: String?=null,
        @SerializedName("gender") var gender: String?=null,
        @SerializedName("role") var role: String?=null,
        @SerializedName("imperialHeight") val imperialHeight: Double?=null,
        @SerializedName("imperialWeight") val imperialWeight: Double?=null,
        @SerializedName("isPregnant") val isPregnant: Boolean?=null,
        @SerializedName("metricHeight") val metricHeight: Double?=null,
        @SerializedName("metricWeight") val metricWeight: Double?=null,
        @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean?=null,
        @SerializedName("weight") val weight: ArrayList<UserResponse.WeightEntry>?= arrayListOf(),
        var imperialHeightFeet: Double? = null,
        var imperialHeightInches: Double? = null,
        var measurementSystem: String? = "imperial",
    )

}
