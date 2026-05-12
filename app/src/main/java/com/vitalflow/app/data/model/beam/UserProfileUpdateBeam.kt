package com.vitalflow.app.data.model.beam

import androidx.databinding.ObservableField
import com.google.gson.annotations.SerializedName

data class UserProfileUpdateBeam(
    @SerializedName("active") var active: Boolean? = true,
    @SerializedName("firstName") var firstName: String? = null,
    @SerializedName("lastName") var lastName: String? = null,
    @SerializedName("email") var email: String? = null,
  //  @SerializedName("imageUrl") var imageUrl: String? = null,
    @SerializedName("birthDate") var birthDate: String? = null,
    @SerializedName("gender") var gender: String? = null,
    @SerializedName("imperialHeight") var imperialHeight: Double? = null,
    @SerializedName("metricHeight") var metricHeight: Double? = null,
    @SerializedName("imperialWeight") var imperialWeight: Double? = null,
    @SerializedName("metricWeight") var metricWeight: Double? = null,
    @SerializedName("isPregnant") var isPregnant: Boolean? = null,
    @SerializedName("consentPolicyRead") var consentPolicyRead: Boolean? = false,
    @SerializedName("measurementSystem") var measurementSystem: String? = null,

    @SerializedName("role") var role: String? = null,
    //@SerializedName("planType") var planType: String? = null,
    @SerializedName("mobilePhone") var mobilePhone: String? = null,

    )

