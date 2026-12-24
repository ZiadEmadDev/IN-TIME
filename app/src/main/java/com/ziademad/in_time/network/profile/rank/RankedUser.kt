package com.ziademad.in_time.network.profile.rank

import com.google.gson.annotations.SerializedName
import com.ziademad.in_time.network.notification.Notification
import com.ziademad.in_time.network.profile.user.Points
import com.ziademad.in_time.network.profile.user.Tasks

data class RankedUser(
    @SerializedName("points")
    val points: Points,

    @SerializedName("tasks")
    val tasks: Tasks,

    @SerializedName("webSubscription")
    val webSubscription: WebSubscription,

    @SerializedName("_id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("phone")
    val phone: Long,

    @SerializedName("avatar")
    val avatar: String,

    @SerializedName("isActive")
    val isActive: Boolean,

    @SerializedName("role")
    val role: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("about")
    val about: String,

    @SerializedName("notifications")
    val notifications: List<Notification>,

    @SerializedName("__v")
    val v: Int
)