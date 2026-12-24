package com.ziademad.in_time.network.project.share_project

import com.google.gson.annotations.SerializedName

data class ShareProjectResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("link")
    val link: String
)