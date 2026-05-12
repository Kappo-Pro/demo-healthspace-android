package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class RegisterationResponse(
    @SerializedName("refreshToken")
    val refreshToken: String? = null,
    @SerializedName("refreshTokenId")
    val refreshTokenId: String? = null,
    @SerializedName("registration")
    val registration: Registration? = null, // might not always be present
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("tokenExpirationInstant")
    val tokenExpirationInstant: Long? = null,
    @SerializedName("user")
    val user: User? = null,
)

data class Registration(
    @SerializedName("applicationId")
    val applicationId: String? = null,
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("insertInstant")
    val insertInstant: Long? = null,
    @SerializedName("lastLoginInstant")
    val lastLoginInstant: Long? = null,
    @SerializedName("lastUpdateInstant")
    val lastUpdateInstant: Long? = null,
    @SerializedName("roles")
    val roles: List<String>? = null,
    @SerializedName("usernameStatus")
    val usernameStatus: String? = null,
    @SerializedName("verified")
    val verified: Boolean? = false,
    @SerializedName("verifiedInstant")
    val verifiedInstant: Long? = null,
    @SerializedName("data")
    val data: Map<String, Any>? = null,
    @SerializedName("preferredLanguages")
    val preferredLanguages: List<String>? = null,
    @SerializedName("tokens")
    val tokens: Map<String, Any>? = null
)

data class User(
    @SerializedName("active")
    val active: Boolean? = false,
    @SerializedName("birthDate")
    val birthDate: String? = null,
    @SerializedName("connectorId")
    val connectorId: String? = null,
    @SerializedName("data")
    val data: UserData? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("firstName")
    val firstName: String? = null,
    @SerializedName("fullName")
    val fullName: String? = null,
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("insertInstant")
    val insertInstant: Long? = null,
    @SerializedName("lastLoginInstant")
    val lastLoginInstant: Long? = null,
    @SerializedName("lastName")
    val lastName: String? = null,
    @SerializedName("lastUpdateInstant")
    val lastUpdateInstant: Long? = null,
    @SerializedName("memberships")
    val memberships: List<String>? = null,
    @SerializedName("mobilePhone")
    val mobilePhone: String? = null,
    @SerializedName("passwordChangeRequired")
    val passwordChangeRequired: Boolean? = false,
    @SerializedName("passwordLastUpdateInstant")
    val passwordLastUpdateInstant: Long? = null,
    @SerializedName("preferredLanguages")
    val preferredLanguages: List<String>? = null,
    @SerializedName("registrations")
    val registrations: List<Registration>? = null,
    @SerializedName("tenantId")
    val tenantId: String? = null,
    @SerializedName("twoFactor")
    val twoFactor: Map<String, Any>? = null,
    @SerializedName("usernameStatus")
    val usernameStatus: String? = null,
    @SerializedName("verified")
    val verified: Boolean? = false,
    @SerializedName("verifiedInstant")
    val verifiedInstant: Long? = null
)

data class UserData(
    @SerializedName("consentPolicyRead")
    val consentPolicyRead: Boolean? = false,
    @SerializedName("functionalGoals")
    val functionalGoals: List<Int>? = null,
    @SerializedName("gender")
    val gender: String? = null,
    @SerializedName("height")
    val height: Int? = null,
    @SerializedName("isPregnant")
    val isPregnant: Boolean? = false,
    @SerializedName("patientId")
    val patientId: String? = null,
    @SerializedName("weight")
    val weight: Int? = null,
    @SerializedName("avatarColor")
    val avatarColor: String? = null
)


