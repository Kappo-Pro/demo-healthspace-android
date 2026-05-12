package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ForgotPasswordResponse(
    @SerializedName("message") val message: String?=null,

    @SerializedName("statusCode") val statusCode: Int?=null,
)

