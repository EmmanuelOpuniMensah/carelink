package com.example.as4

// stores a record of every key action in the app
data class AuditLog(
    val id: Int = 0,
    val requestId: Int,              // which request this is about
    val userId: Int,                 // who did it
    val action: String,              // what they did e.g VERIFIED or ASSIGNED
    val timestamp: String            // when it happened
)
