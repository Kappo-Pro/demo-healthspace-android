package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class FunctionalGoalsResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("clientId") val clientId: String? = null,
    @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
    @SerializedName("documentId") val documentId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("planType") val planType: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("functionalGoalId") val functionalGoalId: Int? = null,
    var isSelected : Boolean ?= false
)

