package com.ziademad.in_time.data.remote.dto.auth.refresh_token

import com.google.gson.annotations.SerializedName

data class RefreshTokenRequestDto(
    @SerializedName("refreshToken") val refreshToken: String
)