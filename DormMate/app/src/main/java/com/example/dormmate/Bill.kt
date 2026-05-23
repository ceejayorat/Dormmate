package com.example.dormmate.models

data class Bill(
    val id: String,
    val name: String,
    val totalAmount: Double,
    val dueDate: String,
    val createdDate: String,
    val paid: Boolean,
    val assignedToUserId: String
)