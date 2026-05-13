package com.attenance.app.model

data class AttendanceRecord(
    val id: String = "",
    val date: String = "",
    val timestamp: Long = 0L,
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String = "",
    val note: String = "",
    val status: String = "PRESENT"
)
