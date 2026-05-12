package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class SessionResponse(
    @SerializedName("id") var id: String?=null,
    @SerializedName("userId") var userId: String?=null,
    @SerializedName("completed") var completed: Boolean?=false,
    @SerializedName("createdAt") var createdAt: String?=null,
    @SerializedName("updatedAt") var updatedAt: String?=null,
    @SerializedName("status") var status: String?=null,
    @SerializedName("reportsId") var reportsId: String?=null,
    @SerializedName("romProgramId") var romProgramId: String?=null,
    @SerializedName("strapiOmniRomExerciseGroupId") var strapiOmniRomExerciseGroupId: String?=null,
    @SerializedName("strapiOmniRomProgramId") var strapiOmniRomProgramId: Long?=null,
  //  @SerializedName("romPatientResults") var romPatientResults: List<RomPatientResultSum>?=null,
    var isUpdate : Boolean ?= false
)

