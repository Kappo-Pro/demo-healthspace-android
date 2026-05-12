package com.vitalflow.app.data.model.beam

import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName

data class UserDetailsUpdateBeam(
//    @SerializedName("password")
//    var password: String? = null,
//
//    @SerializedName("confirmPassword")
//    var confirmPassword: String? = null,

    @SerializedName("lastName")
    var lastName: String? = null,

    @SerializedName("firstName")
    var firstName: String? = null,

    @SerializedName("birthDate")
    var birthDate: String? = null,

    @SerializedName("email")
    var email: String? = null,

    @SerializedName("mobilePhone")
    var mobilePhone: String? = null,

    @SerializedName("imperialHeight")
    var imperialHeight: Double? = null,

    @SerializedName("imperialWeight")
    var imperialWeight: Double? = null,

    @SerializedName("metricHeight")
    var metricHeight: Double? = null,

    @SerializedName("metricWeight")
    var metricWeight: Double? = null,

    @SerializedName("gender")
    var gender: String? = null,

    @SerializedName("isPregnant")
    var isPregnant: Boolean? = false,

    @SerializedName("consentPolicyRead")
    var consentPolicyRead: Boolean? = false,

    @SerializedName("measurementSystem")
    var measurementSystem: String? = null
) : BaseObservable()

