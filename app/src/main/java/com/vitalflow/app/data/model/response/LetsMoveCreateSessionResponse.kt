package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class LetsMoveCreateSessionResponse(
    @SerializedName("id") val id: String?=null,
    @SerializedName("programId") val programId: String?=null,
    @SerializedName("createdAt") val createdAt: String?=null,
    @SerializedName("updatedAt") val updatedAt: String?=null,
    @SerializedName("overallCondition") val overallCondition: String?=null,
    @SerializedName("painLevel") val painLevel: Int?=null,
    @SerializedName("status") val status: String?=null,
    @SerializedName("completed") val completed: Boolean?=null,
    @SerializedName("reportsId") val reportsId: String?=null,
    @SerializedName("rehabExerciseListSessionId") val rehabExerciseListSessionId: String?=null,
    @SerializedName("program") val program: Program?=null,
    @SerializedName("programSessionResult") val programSessionResult: List<Any>?=null,
){
    data class Program(
        @SerializedName("id") val id: String?=null,
        @SerializedName("userId") val userId: String?=null,
        @SerializedName("name") val name: String?=null,
        @SerializedName("description") val description: String?=null,
        @SerializedName("thumbnail") val thumbnail: String?=null,
        @SerializedName("active") val active: Boolean?=null,
        @SerializedName("duration") val duration: Int?=null,
        @SerializedName("durationType") val durationType: String?=null,
        @SerializedName("startAt") val startAt: String?=null,
        @SerializedName("finishAt") val finishAt: String?=null,
        @SerializedName("createdAt") val createdAt: String?=null,
        @SerializedName("updatedAt") val updatedAt: String?=null,
        @SerializedName("deletedAt") val deletedAt: String?=null,
        @SerializedName("status") val status: String?=null,
        @SerializedName("originType") val originType: String?=null,
        @SerializedName("programTemplateId") val programTemplateId: String?=null,
        @SerializedName("strapiProgramTemplateId") val strapiProgramTemplateId: String?=null,
        @SerializedName("rehabPatientListExercisesId") val rehabPatientListExercisesId: String?=null,
    )

}

