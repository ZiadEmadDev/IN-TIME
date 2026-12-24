package com.ziademad.in_time.network.project.create_project

import com.google.gson.annotations.SerializedName
import com.ziademad.in_time.network.project.Record

data class CreateProjectResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("record")
    val record: Record? = null,

    @SerializedName("status")
    val status: Int? = null,

    @SerializedName("message")
    val message: String? = null,
)