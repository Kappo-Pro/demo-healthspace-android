package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class LetsMoveSessionResultsReponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("programSessionId") val programSessionId: String? = null,
    @SerializedName("programExerciseId") val programExerciseId: String? = null,
    @SerializedName("video") val video: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("processing") val processing: Boolean? = null,
    @SerializedName("jobId") val jobId: String? = null,
    @SerializedName("exerciseDifficultyLevel") val exerciseDifficultyLevel: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("reportsId") val reportsId: String? = null,
    @SerializedName("rehabPatientResultExerciseId") val rehabPatientResultExerciseId: String? = null
)

