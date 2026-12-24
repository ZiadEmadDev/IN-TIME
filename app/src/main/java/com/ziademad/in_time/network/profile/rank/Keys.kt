package com.ziademad.in_time.network.profile.rank

import com.google.gson.annotations.SerializedName

data class Keys(
    @SerializedName("p256dh")
    val p256dh: String? = null,

    @SerializedName("auth")
    val auth: String? = null
)