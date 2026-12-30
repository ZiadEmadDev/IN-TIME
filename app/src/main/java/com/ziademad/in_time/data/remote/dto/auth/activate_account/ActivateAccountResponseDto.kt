package com.ziademad.in_time.data.remote.dto.auth.activate_account

import com.google.gson.annotations.SerializedName

data class ActivateAccountResponseDto(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String
)