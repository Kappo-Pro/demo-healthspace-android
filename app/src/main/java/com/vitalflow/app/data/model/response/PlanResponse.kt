package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class PlanResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("planType") val planType: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("userInviteId") val userInviteId: String? = null,
    var isSelected : Boolean ?= false

)
