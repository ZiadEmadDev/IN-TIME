package com.ziademad.in_time.data.remote.dto.auth.reset_password

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("confirmPassword") val confirmPassword: String
)