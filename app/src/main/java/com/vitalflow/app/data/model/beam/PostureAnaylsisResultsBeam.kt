package com.vitalflow.app.data.model.beam
import com.google.gson.annotations.SerializedName

data class PostureAnaylsisResultsBeam(
    @SerializedName("userId")
    var userId: String? = null,

    @SerializedName("view")
    var view: String? = null,

    @SerializedName("postureAnalyticsSessionId")
    var postureAnalyticsSessionId: String? = null,

    @SerializedName("head")
    var head: Int? = null,

    @SerializedName("ear")
    var ear: Int? = null,

    @SerializedName("shoulder")
    var shoulder: Int? = null,

    @SerializedName("elbow")
    var elbow: Int? = null,

    @SerializedName("hip")
    var hip: Int? = null,

    @SerializedName("knee")
    var knee: Int? = null,

    @SerializedName("ankle")
    var ankle: Int? = null,

    @SerializedName("screenshot")
    var screenshot: String? = null,

    @SerializedName("coordinates")
    var coordinates:  MutableList<Coordinate>? = mutableListOf(),
){
    data class Coordinate(
        @SerializedName("x")
        var x: Float? = null,

        @SerializedName("y")
        var y: Float? = null,

        @SerializedName("z")
        var z: Float? = null,

        @SerializedName("visibility")
        var visibility: Float? = null
    )
}


