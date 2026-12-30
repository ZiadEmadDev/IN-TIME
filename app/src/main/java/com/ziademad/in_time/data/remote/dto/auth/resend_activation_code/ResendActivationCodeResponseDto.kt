package com.ziademad.in_time.data.remote.dto.auth.resend_activation_code

import com.google.gson.annotations.SerializedName

data class ResendActivationCodeResponseDto(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)