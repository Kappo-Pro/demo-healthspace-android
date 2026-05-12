package com.vitalflow.app.data.model.beam
import com.google.gson.annotations.SerializedName


data class PatientResultsBeam(
    @SerializedName("userId") var userId: String? = null,
    @SerializedName("romSessionId") var romSessionId: String? = null,
    @SerializedName("coordinates") var coordinates: MutableList<Coordinate>? = mutableListOf(),
    @SerializedName("results") var results: Results? = null,
    @SerializedName("screenshot") var screenshot: String? = null,
    @SerializedName("title") var title: String? = null,
){
    data class Coordinate(
        @SerializedName("x") var x: Float? = null,
        @SerializedName("y") var y: Float? = null,
        @SerializedName("z") var z: Float? = null,
        @SerializedName("visibility") var visibility: Float? = null
    )

    data class Results(
        @SerializedName("create") var create: MutableList<ResultItem>? = mutableListOf(),
    )

    data class ResultItem(
        @SerializedName("value") var value: Int? = null,
        @SerializedName("normal") var normal: Int? = null,
        @SerializedName("min") var min: Int? = null,
        @SerializedName("max") var max: Int? = null,
        @SerializedName("wfl") var wfl: Int? = null,
        @SerializedName("outOfRange") var outOfRange: Boolean? = null,
        @SerializedName("romProgramExerciseId") var romProgramExerciseId: String? = null,
    )

}

