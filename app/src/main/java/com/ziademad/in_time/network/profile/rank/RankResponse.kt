package com.ziademad.in_time.network.profile.rank

import com.google.gson.annotations.SerializedName

data class RankResponse(
    @SerializedName("success")
    val success: Boolean? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("myRank")
    val myRank: Int? = null,

    @SerializedName("rankedUser")
    val rankedUser: List<RankedUser>? = null
)