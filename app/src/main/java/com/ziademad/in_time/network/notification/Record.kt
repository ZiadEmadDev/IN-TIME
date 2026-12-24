package com.ziademad.in_time.network.notification

import com.google.gson.annotations.SerializedName

data class Record(
    @SerializedName("notifications")
    val notifications: List<Notification>
)