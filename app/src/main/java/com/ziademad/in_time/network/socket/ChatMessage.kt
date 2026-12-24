package com.ziademad.in_time.network.socket

data class ChatMessage(
    val senderName: String,
    val messageText: String,
    val senderImageResource: String
)