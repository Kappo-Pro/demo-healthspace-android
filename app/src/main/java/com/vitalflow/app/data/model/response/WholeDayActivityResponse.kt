package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class WholeDayActivityResponse(
    @SerializedName("id") var id: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("sitting") var sitting: Int? = null,
    @SerializedName("standing") var standing: Int? = null,
    @SerializedName("bending") var bending: Int? = null,
    @SerializedName("lifting") var lifting: Int? = null,
    @SerializedName("walking") var walking: Int? = null,
    @SerializedName("sleeping") var sleeping: Int? = null,
)
