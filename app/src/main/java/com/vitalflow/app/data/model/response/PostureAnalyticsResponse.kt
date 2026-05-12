package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class PostureAnalyticsResponse(
    @SerializedName("data")
    val data: List<PostureData>? = null,

    @SerializedName("meta")
    val meta: Meta? = null
){
    data class PostureData(
        @SerializedName("id")
        val id: Int? = null,

        @SerializedName("name")
        val name: String? = null,

        @SerializedName("view")
        val view: String? = null,

        @SerializedName("portraitVideo")
        val video: Video? = null
    )

    data class Video(
        @SerializedName("id")
        val id: Int? = null,

        @SerializedName("url")
        val url: String? = null
    )

    data class Meta(
        @SerializedName("pagination")
        val pagination: Pagination? = null
    )


    data class Pagination(
        @SerializedName("page")
        val page: Int? = null,

        @SerializedName("pageSize")
        val pageSize: Int? = null,

        @SerializedName("pageCount")
        val pageCount: Int? = null,

        @SerializedName("total")
        val total: Int? = null
    )
}


