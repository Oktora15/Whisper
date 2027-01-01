package com.whisper.anonchat.data

data class User(
    val userId: String = "",
    val username: String = "",
    val name: String = "",
    val email: String = "",
    val profileLink: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Message(
    val messageId: String,
    val senderId: String?, // null if anonymous
    val receiverId: String,
    val messageContent: String,
    val isAnonymous: Boolean,
    val senderName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class Report(
    val reportId: String,
    val messageId: String,
    val reporterId: String,
    val reason: String,
    val status: String = "Pending", // Pending, Reviewed, Dismissed
    val createdAt: Long = System.currentTimeMillis()
)
