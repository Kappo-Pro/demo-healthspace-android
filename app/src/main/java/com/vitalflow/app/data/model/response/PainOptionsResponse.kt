package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class PainOptionsResponse(
@SerializedName("data") val data: ArrayList<PainFactor>,
val type: String? = null
){
    data class PainFactor(
        @SerializedName("id") val id: Int,
       // @SerializedName("attributes") val attributes: AttributeDetails?=null,
        @SerializedName("name") val name: String,
        @SerializedName("createdAt") val createdAt: String?=null,
        @SerializedName("updatedAt") val updatedAt: String?=null,
        @SerializedName("publishedAt") val publishedAt: String?=null,
        @SerializedName("locale") val locale: String?=null,
        @SerializedName("VitalFlowId") val VitalFlowId: String?=null,
        @SerializedName("documentId") val documentId: String?=null,
        @Transient
        var selected: Boolean = false,
    )

    data class AttributeDetails(
        @SerializedName("name") val name: String,
        @SerializedName("createdAt") val createdAt: String?=null,
        @SerializedName("updatedAt") val updatedAt: String?=null,
        @SerializedName("publishedAt") val publishedAt: String?=null,
        @SerializedName("locale") val locale: String?=null,
        @SerializedName("VitalFlowId") val VitalFlowId: String,
        @SerializedName("documentId") val documentId: String
    )

}

