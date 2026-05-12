package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class PostureSummaryResponse(
    @SerializedName("data") val data: List<PostureDaum>,
    @SerializedName("pagination") val pagination: Pagination
) {
    data class PostureDaum(
        @SerializedName("id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("status") val status: String,
        @SerializedName("deletedAt") val deletedAt: Any?,
        @SerializedName("reportsId") val reportsId: Any?,
        @SerializedName("postureAnalytics") val postureAnalytics: List<PostureAnalytic>
    )

    data class PostureAnalytic(
        @SerializedName("coordinates") val coordinates: List<Coordinate>,
        @SerializedName("id") val id: String,
        @SerializedName("userId") val userId: String,
        @SerializedName("view") val view: String,
        @SerializedName("head") val head: Long,
        @SerializedName("ear") val ear: Long,
        @SerializedName("shoulder") val shoulder: Long,
        @SerializedName("elbow") val elbow: Long,
        @SerializedName("hip") val hip: Long,
        @SerializedName("knee") val knee: Long,
        @SerializedName("ankle") val ankle: Long,
        @SerializedName("screenshot") val screenshot: String,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("deletedAt") val deletedAt: Any?,
        @SerializedName("postureAnalyticsSessionId") val postureAnalyticsSessionId: String
    )

    data class Coordinate(
        @SerializedName("x") val x: Double,
        @SerializedName("y") val y: Double,
        @SerializedName("z") val z: Double,
        @SerializedName("visibility") val visibility: Double
    )

    data class Pagination(
        @SerializedName("isFirstPage") val isFirstPage: Boolean,
        @SerializedName("isLastPage") val isLastPage: Boolean,
        @SerializedName("currentPage") val currentPage: Long,
        @SerializedName("previousPage") val previousPage: Any?,
        @SerializedName("nextPage") val nextPage: Any?,
        @SerializedName("pageCount") val pageCount: Long,
        @SerializedName("totalCount") val totalCount: Long
    )
}

