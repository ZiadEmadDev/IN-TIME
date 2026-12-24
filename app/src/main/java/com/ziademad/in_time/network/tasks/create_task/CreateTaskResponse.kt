package com.ziademad.in_time.network.tasks.create_task

import com.google.gson.annotations.SerializedName
import com.ziademad.in_time.network.tasks.Record

data class CreateTaskResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("record")
    val record: Record? = null,

    @SerializedName("status")
    val status: Int? = null,

    @SerializedName("message")
    val message: String? = null
)