package com.example.as4

// data class for a welfare request
data class WelfareRequest(
    val title: String,
    val description: String,
    val category: String,
    val address: String,
    val notes: String = "",
    val status: String = "DRAFT",    // starts as draft until resident submits
    val priority: String = "",       // LOW, MEDIUM or HIGH - set by coordinator
    val deadline: String = "",       // dd/MM/yyyy - set by coordinator
    val residentId: Int,
    val assignedWorkerId: Int = 0,   // 0 means not assigned yet
    val createdAt: String = "",
    val updatedAt: String = "",
    val updatedByUserId: Int = 0,
    val id: Int = 0                  // sqlite generates this
)
