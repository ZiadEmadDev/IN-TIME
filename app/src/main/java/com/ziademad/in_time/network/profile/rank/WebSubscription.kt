package com.ziademad.in_time.network.profile.rank

import com.google.gson.annotations.SerializedName

data class WebSubscription(
    @SerializedName("keys")
    val keys: Keys,

    @SerializedName("endpoint")
    val endpoint: String
)