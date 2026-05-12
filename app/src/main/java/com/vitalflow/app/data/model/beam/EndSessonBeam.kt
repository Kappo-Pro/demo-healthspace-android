package com.vitalflow.app.data.model.beam
import com.google.gson.annotations.SerializedName

    data class EndSessonBeam(
        @SerializedName("id") var id: String ? = null,
        @SerializedName("userId") var userId: String ? = null,
        @SerializedName("completed") var completed: Boolean ? = null,
        @SerializedName("createdAt") var createdAt: String ? = null,
        @SerializedName("updatedAt") var updatedAt: String ? = null,
        @SerializedName("reportsId") var reportsId: String? ? = null,
        @SerializedName("romProgram") var romProgram: ROMProgram? ? = null,
        @SerializedName("romProgramId") var romProgramId: String ? = null,
    ) {
        data class ROMProgram(
            @SerializedName("id") var id: String ? = null,
            @SerializedName("userId") var userId: String ? = null,
            @SerializedName("title") var title: String ? = null,
            @SerializedName("description") var description: String? ? = null,
            @SerializedName("status") var status: String ? = null,
            @SerializedName("createdAt") var createdAt: String ? = null,
            @SerializedName("updatedAt") var updatedAt: String ? = null,
        )
    }



