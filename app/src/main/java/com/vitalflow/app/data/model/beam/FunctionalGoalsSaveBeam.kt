package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class FunctionalGoalsSaveBeam(
    @SerializedName("functionalGoalsIds") var functionalGoalsIds: List<Int>? = null,
)

