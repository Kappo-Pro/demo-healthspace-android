package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class ActivityStreamImageResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("physioterapistId") val physiotherapistId: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("activityStreamId") val activityStreamId: String?,
    @SerializedName("physioterapist") val physiotherapist: String?,
    @SerializedName("activityStreamPostMedia") val activityStreamPostMedia: List<ActivityStreamPostMedia>?,
    @SerializedName("activityStream") val activityStream: String?
){
    data class ActivityStreamPostMedia(
        @SerializedName("id") val id: String?,
        @SerializedName("activityStreamPostId") val activityStreamPostId: String?,
        @SerializedName("image") val image: String?,
        @SerializedName("video") val video: String?,
        @SerializedName("jobId") val jobId: String?,
        @SerializedName("processing") val processing: Boolean?,
        @SerializedName("createdAt") val createdAt: String?,
        @SerializedName("updatedAt") val updatedAt: String?
    )
}



