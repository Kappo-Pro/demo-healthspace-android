package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class OmniROMProgramResponse(
    @SerializedName("data") val data: List<ScanData>? = null,
    @SerializedName("meta") val meta: Meta? = null
) {
    data class ScanData(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("title") val title: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
        @SerializedName("estimatedMinutes") val estimatedMinutes: Int? = null,
        @SerializedName("estimatedSeconds") val estimatedSeconds: Int? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("documentId") val documentId: String? = null,
        @SerializedName("exercises") val exercises: List<Exercise>? = null,
        @SerializedName("omniRomJoints") val omniRomJoints: List<OmniRomJoints>? = null,

        var isSelected: Boolean = false,

        val imageViews: MutableList<Int> = mutableListOf()
    )

    data class Exercise(
        @SerializedName("order") val order: Int? = null,
        @SerializedName("id") val id: Int? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("documentId") val documentId: String? = null,
        @SerializedName("OmniRomExerciseId") val OmniRomExerciseId: OmniRomExerciseId? = null,
        @Transient var isClicked: Boolean = false,
    )

    data class OmniRomExerciseId(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("order") val order: Int? = null,
        @SerializedName("function") val function: String? = null,
        @SerializedName("description") val description: String? = null,
        @SerializedName("locale") val locale: String? = null,
        @SerializedName("mobilityMapper") val mobilityMapper: String? = null,
        @SerializedName("bodySideTitle") val bodySideTitle: String? = null,
        @SerializedName("movementTitle") val movementTitle: String? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("documentId") val documentId: String? = null,
        @SerializedName("image") val image: Media? = null,
        @SerializedName("video") val video: Media? = null,
        @SerializedName("pointsToCalculateAngle") val pointsToCalculateAngle: AnglePoints? = null,
        @SerializedName("pointsToValidatePosition") val pointsToValidatePosition: AnglePoints? = null,
        @SerializedName("reference") val reference: Reference? = null
    )

    data class Media(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("alternativeText") val alternativeText: String? = null,
        @SerializedName("caption") val caption: String? = null,
        @SerializedName("width") val width: Int? = null,
        @SerializedName("height") val height: Int? = null,
        @SerializedName("formats") val formats: Formats? = null,
        @SerializedName("hash") val hash: String? = null,
        @SerializedName("ext") val ext: String? = null,
        @SerializedName("mime") val mime: String? = null,
        @SerializedName("size") val size: Double? = null,
        @SerializedName("url") val url: String? = null,
        @SerializedName("previewUrl") val previewUrl: String? = null,
        @SerializedName("provider") val provider: String? = null,
        @SerializedName("provider_metadata") val provider_metadata: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("documentId") val documentId: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null
    )

    data class Formats(
        @SerializedName("large") val large: FormatDetails? = null,
        @SerializedName("small") val small: FormatDetails? = null,
        @SerializedName("medium") val medium: FormatDetails? = null,
        @SerializedName("thumbnail") val thumbnail: FormatDetails? = null
    )

    data class FormatDetails(
        @SerializedName("ext") val ext: String? = null,
        @SerializedName("url") val url: String? = null,
        @SerializedName("hash") val hash: String? = null,
        @SerializedName("mime") val mime: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("path") val path: String? = null,
        @SerializedName("size") val size: Double? = null,
        @SerializedName("width") val width: Int? = null,
        @SerializedName("height") val height: Int? = null,
        @SerializedName("sizeInBytes") val sizeInBytes: Int? = null
    )

    data class AnglePoints(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("a") val a: PointDetails? = null,
        @SerializedName("b") val b: PointDetails? = null,
        @SerializedName("c") val c: PointDetails? = null
    )

    data class PointDetails(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("value") val value: Int? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
        @SerializedName("locale") val locale: String? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("documentId") val documentId: String? = null
    )

    data class Reference(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("locale") val locale: String? = null,
        @SerializedName("min") val min: Int? = null,
        @SerializedName("normal") val normal: Int? = null,
        @SerializedName("wfl") val wfl: Int? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("documentId") val documentId: String? = null
    )

    data class OmniRomJoints(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("documentId") val documentId: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("VitalFlowId") val VitalFlowId: Int? = null,
        @SerializedName("createdAt") val createdAt: String? = null,
        @SerializedName("updatedAt") val updatedAt: String? = null,
        @SerializedName("publishedAt") val publishedAt: String? = null,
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

