package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class OmniRomEmailTemplateResponse(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("templateBody")
    val templateBody: String? = null,

    @SerializedName("clientId")
    val clientId: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null,
)
