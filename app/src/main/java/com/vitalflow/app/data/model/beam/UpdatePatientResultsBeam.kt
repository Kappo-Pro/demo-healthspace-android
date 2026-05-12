package com.vitalflow.app.data.model.beam
import com.google.gson.annotations.SerializedName


data class UpdatePatientResultsBeam(
    @SerializedName("userId") var userId: String? = null,
    @SerializedName("romSessionId") var romSessionId: String? = null,
    @SerializedName("coordinates") var coordinates: MutableList<PatientResultsBeam.Coordinate>? = mutableListOf(),
    @SerializedName("result") var results: PatientResultsBeam.Results? = null,
    @SerializedName("screenshot") var screenshot: String? = null,
    @SerializedName("title") var title: String? = null,
)

