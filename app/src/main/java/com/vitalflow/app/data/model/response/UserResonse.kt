package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("active") val isActive: Boolean? = null,
    @SerializedName("isPhysiotherapistAssociated") val isPhysiotherapistAssociated: Boolean? = null,
    @SerializedName("isPatientAssociated") val isPatientAssociated: Boolean? = null,
    @SerializedName("client") val client: ClientDetails? = null,
    @SerializedName("functionalGoals") val functionalGoals: List<FunctionalGoal>? = listOf(),
    @SerializedName("profile") val data: UserDataDetails? = null,
    @SerializedName("physiotherapistPatientAssociationPatientIdRelation")
    val physiotherapistRelations: List<PhysioPatientRelation>? = null,
    @SerializedName("dailyActivityDistribution") val dailyActivityDistribution: DailyActivityDistribution? = null,
    @SerializedName("tags") val tags: List<String>? = null,

    ){



data class ClientDetails(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("domain") val domain: String? = null,
    @SerializedName("authorizedRedirectURLs") val authorizedRedirectURLs: List<String>? = null,
    @SerializedName("fusionAuthAppId") val fusionAuthAppId: String? = null,
    @SerializedName("fusionAuthTenantId") val fusionAuthTenantId: String? = null,
    @SerializedName("inviteCode") val inviteCode: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class UserDataDetails(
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
    @SerializedName("metricHeight") val metricHeight: Double? = null,
    @SerializedName("imperialWeight") val imperialWeight: Double? = null,
    @SerializedName("metricWeight") val metricWeight: Double? = null,
    @SerializedName("consentPolicyRead") val consentPolicyRead: Boolean? = null,
    @SerializedName("consentPolicyAcceptedAt") val consentPolicyAcceptedAt: String? = null,
    @SerializedName("preExistingConditionsRead") val preExistingConditionsRead: Boolean? = null,
    @SerializedName("patientId") val patientId: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("avatarColor") val avatarColor: String? = null,
    @SerializedName("measurementSystem") val measurementSystem: String? = null,
    @SerializedName("isWellnessCheck") val isWellnessCheck: Boolean? = null,
    @SerializedName("weight") val weight: ArrayList<WeightEntry>?= arrayListOf(),
    @Transient var password : String ?= null
)

data class FunctionalGoal(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("functionalGoalsIds") val functionalGoalsIds: List<Int>? = null,
    @SerializedName("active") val isActive: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
)

data class WeightEntry(
    @SerializedName("id") val id: String? = null,
    @SerializedName("imperialWeight") val imperialWeight: Double? = null,
    @SerializedName("metricWeight") val metricWeight: Double? = null,
    @SerializedName("profileId") val profileId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class PhysioPatientRelation(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("physiotherapistId") val physiotherapistId: String? = null,
    @SerializedName("patientId") val patientId: String? = null,
    @SerializedName("showPopup") val showPopup: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("deletedAt") val deletedAt: String? = null,
    @SerializedName("physiotherapist") val physiotherapist: PhysioProfile? = null
)

data class PhysioProfile(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("active") val active: Boolean? = null,
    @SerializedName("isPhysiotherapistAssociated") val isPhysiotherapistAssociated: Boolean? = null,
    @SerializedName("isPatientAssociated") val isPatientAssociated: Boolean? = null,
    @SerializedName("profile") val profile: UserDataDetails? = null
)

data class DailyActivityDistribution(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("sitting") val sitting: Int? = null,
    @SerializedName("standing") val standing: Int? = null,
    @SerializedName("bending") val bending: Int? = null,
    @SerializedName("lifting") val lifting: Int? = null,
    @SerializedName("walking") val walking: Int? = null,
    @SerializedName("sleeping") val sleeping: Int? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

}

