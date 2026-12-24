package com.ziademad.in_time.network.auth.resend_activation_code

import com.google.gson.annotations.SerializedName

data class ResendActivationCodeRequest(
    @SerializedName("email")
    val email: String,
)