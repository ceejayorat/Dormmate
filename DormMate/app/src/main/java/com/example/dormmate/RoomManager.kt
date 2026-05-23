package com.example.dormmate.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.dormmate.models.Member
import com.example.dormmate.models.Room
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class RoomManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("RoomPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun createRoom(roomName: String, creatorName: String, creatorUserId: String): Room {
        val inviteCode = generateInviteCode()
        val newRoom = Room(
            id = UUID.randomUUID().toString(),
            name = roomName,
            inviteCode = inviteCode,
            members = listOf(Member(creatorUserId, creatorName, getCurrentTimestamp())),
            createdBy = creatorUserId
        )
        saveRoom(newRoom)
        setCurrentRoomId(newRoom.id)
        return newRoom
    }

    fun joinRoom(inviteCode: String, userName: String, userId: String): Room? {
        val allRooms = getAllRooms()
        val targetRoom = allRooms.find { it.inviteCode == inviteCode }
        if (targetRoom == null) return null

        if (targetRoom.members.none { it.userId == userId }) {
            val updatedMembers = targetRoom.members.toMutableList()
            updatedMembers.add(Member(userId, userName, getCurrentTimestamp()))
            val updatedRoom = targetRoom.copy(members = updatedMembers)
            saveRoom(updatedRoom)
            setCurrentRoomId(updatedRoom.id)
            return updatedRoom
        }
        setCurrentRoomId(targetRoom.id)
        return targetRoom
    }

    fun getCurrentRoom(): Room? {
        val currentRoomId = prefs.getString("currentRoomId", null) ?: return null
        return getRoomById(currentRoomId)
    }

    fun setCurrentRoomId(roomId: String) {
        prefs.edit().putString("currentRoomId", roomId).apply()
    }

    // Made public to allow RoomLandingActivity to list all rooms
    fun getAllRooms(): List<Room> {
        val json = prefs.getString("rooms", "[]")
        val type = object : TypeToken<List<Room>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789"
        return (1..6).map { chars.random() }.joinToString("")
    }

    private fun saveRoom(room: Room) {
        val allRooms = getAllRooms().toMutableList()
        val index = allRooms.indexOfFirst { it.id == room.id }
        if (index >= 0) allRooms[index] = room
        else allRooms.add(room)

        val json = gson.toJson(allRooms)
        prefs.edit().putString("rooms", json).apply()
    }

    private fun getRoomById(id: String): Room? {
        return getAllRooms().find { it.id == id }
    }

    private fun getCurrentTimestamp(): String {
        return android.text.format.DateFormat.format("yyyy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString()
    }
}