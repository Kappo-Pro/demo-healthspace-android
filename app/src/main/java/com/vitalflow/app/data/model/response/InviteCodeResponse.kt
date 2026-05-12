package com.vitalflow.app.data.model.response

import com.google.gson.annotations.SerializedName

data class InviteCodeResponse(
    @SerializedName("id")
    val id: String ?= null,

    @SerializedName("name")
    val name: String ?= null,


    @SerializedName("domain")
    val domain: String ?= null,


    @SerializedName("fusionAuthAppId")
    val fusionAuthAppId: String ?= null,


    @SerializedName("fusionAuthTenantId")
    val fusionAuthTenantId: String ?= null,


    @SerializedName("inviteCode")
    val inviteCode: String ?= null,


    @SerializedName("active")
    val active: Boolean ?= false,


    @SerializedName("createdAt")
    val createdAt: String ?= null,


    @SerializedName("updatedAt")
    val updatedAt: String ?= null,

    )

