package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class LoginBeam(
    @SerializedName("email")
    var email: String ?= null,

    @SerializedName("password")
    var password: String ?= null,

    @SerializedName("inviteCode")
    var inviteCode: String ?= "",
    )

