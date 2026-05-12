package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ConsentPolicyResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
)

