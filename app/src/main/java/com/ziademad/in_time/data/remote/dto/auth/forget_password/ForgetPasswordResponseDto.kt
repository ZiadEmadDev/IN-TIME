package com.ziademad.in_time.data.remote.dto.auth.forget_password

import com.google.gson.annotations.SerializedName

data class ForgetPasswordResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null
)