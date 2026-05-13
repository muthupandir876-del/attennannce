package com.attenance.app.view.model

data class NotificationModel(
    val id: String = "",
    val message: String = "",
    val timestamp: Long = 0,
    val sender: String = "Admin",
    val receiverId: String = ""
)