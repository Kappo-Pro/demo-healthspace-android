package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class PreExistingConditionsResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
)
