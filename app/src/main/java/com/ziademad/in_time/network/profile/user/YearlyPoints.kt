package com.ziademad.in_time.network.profile.user

import com.google.gson.annotations.SerializedName

data class YearlyPoints(
    @SerializedName("year")
    val year: Int,

    @SerializedName("value")
    val value: Int,

    @SerializedName("_id")
    val id: String
)