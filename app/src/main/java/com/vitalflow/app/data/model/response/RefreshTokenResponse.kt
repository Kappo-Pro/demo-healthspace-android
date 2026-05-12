package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class RefreshTokenResponse(
    @SerializedName("refreshToken")
    var refreshToken: String ?= null,

    @SerializedName("refreshTokenId")
    var refreshTokenId: String ?= null,

    @SerializedName("token")
    var token: String ?=null,
)

