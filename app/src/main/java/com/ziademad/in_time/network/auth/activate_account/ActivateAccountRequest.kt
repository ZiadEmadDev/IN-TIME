package com.ziademad.in_time.network.auth.activate_account

import com.google.gson.annotations.SerializedName

data class ActivateAccountRequest(
    @SerializedName("email")
    val email: String
)