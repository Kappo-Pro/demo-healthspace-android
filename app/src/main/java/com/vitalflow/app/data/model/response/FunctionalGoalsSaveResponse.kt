package com.vitalflow.app.data.model.response


import com.google.gson.annotations.SerializedName

data class FunctionalGoalsSaveResponse(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("userId")
    val userId: String? = null,

    @SerializedName("functionalGoalsIds")
    val functionalGoalsIds: List<Int> = emptyList(),

    @SerializedName("active")
    val active: Boolean = true,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)


