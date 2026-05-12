package com.vitalflow.app.data.model.response
import com.google.gson.annotations.SerializedName

data class PainAssessmentsResponse(
    @SerializedName("aggravatingFactors") val aggravatingFactors: List<PainFactor>,
    @SerializedName("relievingFactors") val relievingFactors: List<PainFactor>,
    @SerializedName("painCauses") val painCauses: List<PainFactor>,
    @SerializedName("painDurations") val painDurations: List<PainFactor>,
    @SerializedName("painStatuses") val painStatuses: List<PainFactor>,
    @SerializedName("painFrequencies") val painFrequencies: List<PainFactor>
){
    data class PainFactor(
        @SerializedName("id") val id: Int,
        @SerializedName("attributes") val attributes: FactorAttributes
    )

    data class FactorAttributes(
        @SerializedName("name") val name: String,
        @SerializedName("createdAt") val createdAt: String,
        @SerializedName("updatedAt") val updatedAt: String,
        @SerializedName("publishedAt") val publishedAt: String,
        @SerializedName("locale") val locale: String
    )

}


