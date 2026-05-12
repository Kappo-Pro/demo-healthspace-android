package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class UserProfileUpdateResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("clientId") val clientId: String?,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("active") val active: Boolean?,
    @SerializedName("isPhysiotherapistAssociated") val isPhysiotherapistAssociated: Boolean?,
    @SerializedName("isPatientAssociated") val isPatientAssociated: Boolean?,
    @SerializedName("client") val client: Client?,
    @SerializedName("functionalGoals") val functionalGoals: List<UserResponse.FunctionalGoal>?,
    @SerializedName("profile") val profile: Profile?,
    @SerializedName("physiotherapistPatientAssociationPatientIdRelation") val physiotherapistRelations: List<PhysiotherapistRelation>?,
    @SerializedName("dailyActivityDistribution") val dailyActivityDistribution: DailyActivityDistribution?
)

data class Client(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("domain") val domain: String?,
    @SerializedName("authorizedRedirectURLs") val authorizedRedirectURLs: List<String>?,
    @SerializedName("fusionAuthAppId") val fusionAuthAppId: String?,
    @SerializedName("fusionAuthTenantId") val fusionAuthTenantId: String?,
    @SerializedName("inviteCode") val inviteCode: String?,
    @SerializedName("active") val active: Boolean?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)



data class Profile(
    @SerializedName("id") val id: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("clientId") val clientId: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("mobilePhone") val mobilePhone: String?,
    @SerializedName("preferredLanguages") val preferredLanguages: List<String>?,
    @SerializedName("birthDate") val birthDate: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("isPregnant") val isPregnant: Boolean?,
    @SerializedName("imperialHeight") val imperialHeight: Double?,
    @SerializedName("metricHeight") val metricHeight: Double?,
    @SerializedName("imperialWeight") val imperialWeight: Double?,
    @SerializedName("metricWeight") val metricWeight: Double?,
    @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean?,
    @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean?,
    @SerializedName("patientId") val patientId: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("avatarColor") val avatarColor: String?,
    @SerializedName("measurementSystem") val measurementSystem: String?,
    @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean?,
    @SerializedName("weight") val weight: ArrayList<UserResponse.WeightEntry>?= arrayListOf(),
)



data class PhysiotherapistRelation(
    @SerializedName("id") val id: String?,
    @SerializedName("clientId") val clientId: String?,
    @SerializedName("physiotherapistId") val physiotherapistId: String?,
    @SerializedName("patientId") val patientId: String?,
    @SerializedName("showPopup") val showPopup: Boolean?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("deletedAt") val deletedAt: String?,
    @SerializedName("physiotherapist") val physiotherapist: PhysiotherapistProfile?
)

data class PhysiotherapistProfile(
    @SerializedName("id") val id: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("clientId") val clientId: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("mobilePhone") val mobilePhone: String?,
    @SerializedName("preferredLanguages") val preferredLanguages: List<String>?,
    @SerializedName("birthDate") val birthDate: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("isPregnant") val isPregnant: Boolean?,
    @SerializedName("imperialHeight") val imperialHeight: Int?,
    @SerializedName("metricHeight") val metricHeight: Int?,
    @SerializedName("imperialWeight") val imperialWeight: Int?,
    @SerializedName("metricWeight") val metricWeight: Int?,
    @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean?,
    @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean?,
    @SerializedName("patientId") val patientId: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("avatarColor") val avatarColor: String?,
    @SerializedName("measurementSystem") val measurementSystem: String?,
    @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean?
)

data class DailyActivityDistribution(
    @SerializedName("id") val id: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("sitting") val sitting: Int?,
    @SerializedName("standing") val standing: Int?,
    @SerializedName("bending") val bending: Int?,
    @SerializedName("lifting") val lifting: Int?,
    @SerializedName("walking") val walking: Int?,
    @SerializedName("sleeping") val sleeping: Int?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

