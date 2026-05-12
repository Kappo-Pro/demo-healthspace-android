package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class ForgotPasswordBeam(
    @SerializedName("email")
    var email: String ?= null,

    @SerializedName("clientId")
    var clientId: String ?= null,
)



