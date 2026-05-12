package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class PostureAnalysisCreateSessionBeam(
    @SerializedName("userId") var userId: String? = null,
)

