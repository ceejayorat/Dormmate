package com.example.dormmate.models

import java.util.UUID

data class Room(
    val id: String,
    val name: String,
    val inviteCode: String,
    val members: List<Member>,
    val createdBy: String
)

data class Member(
    val userId: String,
    val displayName: String,
    val joinedAt: String
)

interface AssignableItem {
    val assignedToUserId: String
}