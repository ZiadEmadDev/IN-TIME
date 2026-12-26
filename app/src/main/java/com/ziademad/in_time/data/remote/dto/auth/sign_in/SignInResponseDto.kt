package com.ziademad.in_time.data.remote.dto.auth.sign_in

import com.google.gson.annotations.SerializedName
import com.ziademad.in_time.domain.model.auth.AuthSession

data class SignInResponseDto(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null
)

fun SignInResponseDto.toDomain(): AuthSession? {
    if (success != true || accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) return null

    return AuthSession(
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}
