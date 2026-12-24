package com.ziademad.in_time.network.auth.sign_out

import com.google.gson.annotations.SerializedName

data class SignOutResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("status")
    val status: Int
)