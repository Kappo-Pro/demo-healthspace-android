package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class EndSessionResponse(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("completed") val completed: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("status") val status: String,
    @SerializedName("reportsId") val reportsId: String?,
    @SerializedName("romProgramId") val romProgramId: String,
    @SerializedName("strapiOmniRomExerciseGroupId") val strapiOmniRomExerciseGroupId: String?,
    @SerializedName("strapiOmniRomProgramId") val strapiOmniRomProgramId: Int,
    @SerializedName("romProgram") val romProgram: RomProgram
){
    data class RomProgram(



        @SerializedName("id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("title") val title: String,
        @SerializedName("description") val description: String?,
        @SerializedName("active") val active: Boolean,
        @SerializedName("finishAt") val finishAt: String?,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: String?,
        @SerializedName("createdById") val createdById: String?
    )
}

