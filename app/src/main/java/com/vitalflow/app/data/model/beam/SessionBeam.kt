package com.vitalflow.app.data.model.beam

import com.google.gson.annotations.SerializedName

data class SessionBeam(
    @SerializedName("strapiOmniRomProgramId") var strapiOmniRomProgramId: Int? = null, // for standard ROM
    @SerializedName("romProgramId") var romProgramId: String? = null, // for custom ROM
    @SerializedName("userId") var userId: String? = null,
    )

