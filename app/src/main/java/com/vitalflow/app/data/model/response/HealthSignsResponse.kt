package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class HealthSignsResponse(  @SerializedName("id") val id: Int?=null,
                                 @SerializedName("attributes") val attributes: AttributeDetails?=null,
                                 var selected: Boolean = false,
){
    data class AttributeDetails(
        @SerializedName("name") var name: String?=null,
        @SerializedName("locale") val locale: String?=null,
    )
}


