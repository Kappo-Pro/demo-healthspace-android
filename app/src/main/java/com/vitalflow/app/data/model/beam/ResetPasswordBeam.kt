package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class ResetPasswordBeam(
    @SerializedName("password") var password: String? = null,
    @SerializedName("confirmPassword") var confirmPassword: String? = null,
    @SerializedName("forceChangePassword") val forceChangePassword: Boolean? = false
)
