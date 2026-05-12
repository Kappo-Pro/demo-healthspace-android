package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class PostureAnalysisCreateSessionResponse(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("userId")
    val userId: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("deletedAt")
    val deletedAt: String? = null,

    @SerializedName("reportsId")
    val reportsId: String? = null
)


