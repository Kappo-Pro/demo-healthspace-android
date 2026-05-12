package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class LetsMoveCreateSessionBeam(
    @SerializedName("programId") var programId: String? = null,
    //@SerializedName("VitalFlowId") var VitalFlowId: String? = null,
    @SerializedName("overallCondition") var overallCondition: String? = null,
    @SerializedName("painLevel") var painLevel: Int? = null,
    @SerializedName("userId") var userId: String? = null,

    )


