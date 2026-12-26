package com.ziademad.in_time.data.remote.dto.auth.sign_in

import com.google.gson.annotations.SerializedName

data class SignInRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)