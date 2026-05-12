package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class PostureReportResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("clientId")
    val clientId: String,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("sessionId")
    val sessionId: String,

    @SerializedName("front")
    val front: FrontPostureAssessment? = null,

    @SerializedName("left")
    val left: SidePostureAssessment? = null,

    @SerializedName("right")
    val right: SidePostureAssessment? = null,

    @SerializedName("back")
    val back: BackPostureAssessment? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null,

    @SerializedName("report")
    val report: PostureReportResponse? = null
)

data class FrontPostureAssessment(
    @SerializedName("roundedShoulders")
    val roundedShoulders: AngleBasedAssessment,

    @SerializedName("kneeValgus")
    val kneeValgus: LegBasedAssessment,

    @SerializedName("kneeVarus")
    val kneeVarus: LegBasedAssessment
)

data class SidePostureAssessment(
    @SerializedName("roundedShoulders")
    val roundedShoulders: AngleBasedAssessment,

    @SerializedName("kyphosis")
    val kyphosis: AngleBasedAssessment,

    @SerializedName("lordosis")
    val lordosis: AngleBasedAssessment,

    @SerializedName("forwardHead")
    val forwardHead: AngleBasedAssessment,

    @SerializedName("flatBack")
    val flatBack: AngleBasedAssessment,

    @SerializedName("anteriorPelvicTilt")
    val anteriorPelvicTilt: AngleBasedAssessment,

    @SerializedName("posteriorPelvicTilt")
    val posteriorPelvicTilt: AngleBasedAssessment
)

data class BackPostureAssessment(
    @SerializedName("kneeValgus")
    val kneeValgus: KneeBackAssessment,

    @SerializedName("scoliosis")
    val scoliosis: AngleBasedAssessment
)

data class AngleBasedAssessment(
    @SerializedName("angle")
    val angle: Double? = null,

    @SerializedName("assessment")
    val assessment: Map<String, Boolean>
)

data class LegBasedAssessment(
    @SerializedName("leftLeg")
    val leftLeg: AngleBasedAssessment,

    @SerializedName("rightLeg")
    val rightLeg: AngleBasedAssessment
)

data class KneeBackAssessment(
    @SerializedName("kneeToHipRatio")
    val kneeToHipRatio: Double? = null,

    @SerializedName("assessment")
    val assessment: Map<String, Boolean>
)

