package com.ziademad.in_time.network.auth.sign_in

import com.google.gson.annotations.SerializedName

data class SignInRequest(
    @SerializedName("email")
    var email: String,

    @SerializedName("password")
    var password: String
)