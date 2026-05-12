package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class AnnotationResponse(
    @SerializedName("annotations")
    val annotations: List<AnnotationItem?>? = null,

    @SerializedName("landmarks")
    val landmarks: List<Landmark?>? = null
)

data class AnnotationItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("romPatientResultId")
    val romPatientResultId: String? = null,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("color")
    val color: String? = null,

    @SerializedName("thickness")
    val thickness: Int? = null,

    @SerializedName("points")
    val points: List<Point?>? = null,

    @SerializedName("text")
    val text: String? = null,

    @SerializedName("fontSize")
    val fontSize: Int? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)

data class Point(
    @SerializedName("x")
    val x: Float? = null,

    @SerializedName("y")
    val y: Float? = null
)

data class Landmark(
    @SerializedName("x")
    val x: Float? = null,

    @SerializedName("y")
    val y: Float? = null,

    @SerializedName("z")
    val z: Float? = null,

    @SerializedName("visible")
    val visible: Boolean? = null,

    @SerializedName("visibility")
    val visibility: Float? = null
)

