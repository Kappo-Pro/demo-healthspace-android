package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class WellnessCheckBeam(
    @SerializedName("isWellnessCheck") var isWellnessCheck: Boolean? = false,
)

