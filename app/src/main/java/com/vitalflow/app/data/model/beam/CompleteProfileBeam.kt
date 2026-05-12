package com.vitalflow.app.data.model.beam

import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName

data class CompleteProfileBeam (
    @SerializedName("firstName")
    var firstName: String ?= null,

    @SerializedName("lastName")
    var lastName: String ?= null,

    @SerializedName("birthDate")
    var birthDate: String ?= null,

    @SerializedName("email")
    var email: String ?= null,

    @SerializedName("data")
    var data: UserData = UserData(),

    @SerializedName("measurementSystem") var measurementSystem: String? = null,
) : BaseObservable() {

    data class UserData(
        @SerializedName("metricHeight")
        var metricHeight: Long? = null,

        @SerializedName("metricWeight")
        var metricWeight: Long? = null,
        @SerializedName("imperialHeight") var imperialHeight: Long?=null,
        @SerializedName("imperialWeight") var imperialWeight: Long?=null,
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

