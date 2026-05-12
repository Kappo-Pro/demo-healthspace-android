package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class BodyPointsResponse(
    @SerializedName("data") val data: List<BodyPoint>? = null,
    @SerializedName("meta") val meta: Meta? = null
){
    data class BodyPoint(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("attributes") val attributes: Attributes? = null
    )

    data class Attributes(
        @SerializedName("name") val name: String? = null,
        @SerializedName("position") val position: String? = null,
        @SerializedName("locale") val locale: String? = null
    )

    data class Meta(
        @SerializedName("pagination") val pagination: Pagination? = null
    )

    data class Pagination(
        @SerializedName("page") val page: Int? = null,
        @SerializedName("pageSize") val pageSize: Int? = null,
        @SerializedName("pageCount") val pageCount: Int? = null,
        @SerializedName("total") val total: Int? = null
    )
}




