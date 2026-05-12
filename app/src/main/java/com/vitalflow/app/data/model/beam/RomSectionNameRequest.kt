package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class RomSectionNameRequest(
    @SerializedName("romProgramId")
    var romProgramId: String?=null,

    @SerializedName("strapiOmniRomProgramId")
    var strapiOmniRomProgramId: String?=null,

    @SerializedName("title")
    var title: String?=null,

    @SerializedName("userId")
    var userId: String?=null
)

