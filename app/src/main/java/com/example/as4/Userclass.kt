package com.example.as4

// data class to store user info
data class Userclass(
    val fullName: String,
    val email: String,
    val password: String,            // always stored as a hash never plain text
    val role: String,                // RESIDENT, COORDINATOR, WORKER, REVIEWER or ADMIN
    val id: Int = 0                  // sqlite generates this
)
