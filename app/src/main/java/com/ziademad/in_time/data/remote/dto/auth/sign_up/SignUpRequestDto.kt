package com.ziademad.in_time.data.remote.dto.auth.sign_up

import com.google.gson.annotations.SerializedName

data class SignUpRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("password") val password: String
)