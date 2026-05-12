package com.vitalflow.app.data.model.beam

import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName

data class RegisterationBeam(
    @SerializedName("password")
    var password: String ?= null,

    @Transient
    var confirmPassword: String ?= null,

    @SerializedName("lastName")
    var lastName: String ?= null,

    @SerializedName("clientId")
    var clientId: String ?= null,

    @SerializedName("firstName")
    var firstName: String ?= null,

    @SerializedName("birthDate")
    var birthDate: String ?= "",

    @SerializedName("email")
    var email: String ?= null,

    @SerializedName("data")
    var data: UserData = UserData(),

    @SerializedName("measurementSystem") var measurementSystem: String? = null,
) : BaseObservable() {

    data class UserData(
        @SerializedName("metricHeight")
        var metricHeight: Double? = null,

        @SerializedName("metricWeight")
        var metricWeight: Double? = null,
        @SerializedName("imperialHeight") var imperialHeight: Double?=null,
        @SerializedName("imperialWeight") var imperialWeight: Double?=null,
        @SerializedName("gender")
        var gender: String? = null,

        @SerializedName("patientId")
        var patientId: String? = null,

        @SerializedName("isPregnant")
        var isPregnant: Boolean? = false,

        @SerializedName("consentPolicyRead")
        var consentPolicyRead: Boolean? = false,

        @Transient var measurementSystem: String? = null,
    )

}

