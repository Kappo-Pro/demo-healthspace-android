package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class PatientResponse(
    @SerializedName("coordinates")
    val coordinates: List<BodyCoordinate>,
    @SerializedName("id")
    val id: String,
    @SerializedName("userId")
    val userId: String,
    @SerializedName("romProgramExerciseId")
    val romProgramExerciseId: String?,
    @SerializedName("title")
    val title: String,
    @SerializedName("screenshot")
    val screenshot: String,
    @SerializedName("value")
    val value: Double?,
    @SerializedName("outOfRange")
    val outOfRange: Boolean,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt:")
    val updatedAt: String,
    @SerializedName("romSessionId")
    val romSessionId: String,
    @SerializedName("reportsId")
    val reportsId: String?,
    @SerializedName("strapiOmniRomExerciseId")
    val strapiOmniRomExerciseId: String?=null,

    ){
    data class BodyCoordinate(
        val x: Double,
        val y: Double,
        val z: Double,
        val visibility: Double
    )
}

