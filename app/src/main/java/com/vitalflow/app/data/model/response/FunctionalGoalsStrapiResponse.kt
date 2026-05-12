package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class FunctionalGoalsStrapiResponse(
    @SerializedName("data") val data: List<FunctionalGoalsResponse>? = null,
)

