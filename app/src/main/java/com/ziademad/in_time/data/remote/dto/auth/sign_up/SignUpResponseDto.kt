package com.ziademad.in_time.data.remote.dto.auth.sign_up

import com.google.gson.annotations.SerializedName

data class SignUpResponseDto(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null
)

fun SignUpResponseDto.toDomain(): String? {
    return if (message.isNullOrBlank()) null else message
}