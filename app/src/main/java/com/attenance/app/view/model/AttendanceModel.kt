package com.attenance.app.view.model


data class AttendanceModel(
    val date: String = "",
    val address: String = "",
    val imageUrl: String = "",
    val note: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L
)
