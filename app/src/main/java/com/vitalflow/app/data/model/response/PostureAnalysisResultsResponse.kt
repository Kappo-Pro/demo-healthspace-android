package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class PostureAnalysisResultsResponse(
    @SerializedName("coordinates")
    val coordinates: List<Coordinate>? = null
)

data class Coordinate(
    @SerializedName("x")
    val x: Double? = null,

    @SerializedName("y")
    val y: Double? = null,

    @SerializedName("z")
    val z: Double? = null,

    @SerializedName("visibility")
    val visibility: Double? = null
)
