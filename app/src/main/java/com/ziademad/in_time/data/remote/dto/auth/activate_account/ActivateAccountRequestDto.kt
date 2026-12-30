package com.ziademad.in_time.data.remote.dto.auth.activate_account

import com.google.gson.annotations.SerializedName

data class ActivateAccountRequestDto(
    @SerializedName("email") val email: String
)