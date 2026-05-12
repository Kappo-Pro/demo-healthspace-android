package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName


data class DeleteAccountResponse(
    @SerializedName("id") val id: String ?= null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("fusionAuthUserId") val fusionAuthUserId: String ?= null,
@SerializedName("createdAt") val createdAt: String? = null,
@SerializedName("updatedAt") val updatedAt: String ?= null,
@SerializedName("active") val active: Boolean? = false
)

