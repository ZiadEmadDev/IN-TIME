package com.ziademad.in_time.data.remote.dto.auth.reset_password

import com.google.gson.annotations.SerializedName

data class ResetPasswordResponseDto(
    @SerializedName("success") val success: String,
    @SerializedName("message") val message: String
)