package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class RefreshTokenBeam(
    @SerializedName("refreshToken")
    var refreshToken: String ?= null,

    @SerializedName("token")
    var token: String ?= null,
)

