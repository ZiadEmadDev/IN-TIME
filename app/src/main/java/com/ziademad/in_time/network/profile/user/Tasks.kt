package com.ziademad.in_time.network.profile.user

import com.google.gson.annotations.SerializedName

data class Tasks(
    @SerializedName("completedTasks")
    val completedTasks: Int,

    @SerializedName("onGoingTasks")
    val onGoingTasks: Int
)