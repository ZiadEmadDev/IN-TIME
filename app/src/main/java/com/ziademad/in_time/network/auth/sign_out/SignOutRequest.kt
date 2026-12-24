package com.ziademad.in_time.network.auth.sign_out

import com.google.gson.annotations.SerializedName

data class SignOutRequest(
    @SerializedName("refreshToken")
    val refreshToken: String
)