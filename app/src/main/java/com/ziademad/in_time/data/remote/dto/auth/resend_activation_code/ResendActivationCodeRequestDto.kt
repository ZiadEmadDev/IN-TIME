package com.ziademad.in_time.data.remote.dto.auth.resend_activation_code

import com.google.gson.annotations.SerializedName

data class ResendActivationCodeRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)