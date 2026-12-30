package com.ziademad.in_time.data.remote.dto.auth.forget_password

import com.google.gson.annotations.SerializedName

data class ForgetPasswordRequestDto(
    @SerializedName("email") val email: String
)