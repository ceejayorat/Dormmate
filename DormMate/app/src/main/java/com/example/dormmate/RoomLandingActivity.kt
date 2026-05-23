package com.example.dormmate

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dormmate.models.Room
import com.example.dormmate.utils.RoomManager

class RoomLandingActivity : AppCompatActivity() {

    private lateinit var roomManager: RoomManager
    private lateinit var currentUserId: String
    private lateinit var currentUserName: String
    private lateinit var lvRooms: ListView
    private lateinit var roomsList: MutableList<Room>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_landing)

        try {
            roomManager = RoomManager(this)

            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            currentUserId = prefs.getString("logged_in_user_id", null) ?: run {
                Toast.makeText(this, "Not logged in. Please log in again.", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            // Safely get user name – default to "User" if missing
            currentUserName = prefs.getString("firstName", null) ?: "User"

            lvRooms = findViewById(R.id.lvRooms)
            findViewById<Button>(R.id.btnCreateRoom).setOnClickListener { showCreateRoomDialog() }
            findViewById<Button>(R.id.btnJoinRoom).setOnClickListener { showJoinRoomDialog() }

            loadUserRooms()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun loadUserRooms() {
        try {
            val allRooms = roomManager.getAllRooms()
            roomsList = allRooms.filter { it.members.any { member -> member.userId == currentUserId } }.toMutableList()

            if (roomsList.isEmpty()) {
                // Show empty state
                val adapter = SimpleAdapter(this, emptyList<Map<String, String>>(), android.R.layout.simple_list_item_1, arrayOf("title"), intArrayOf(android.R.id.text1))
                lvRooms.adapter = adapter
                Toast.makeText(this, "You are not in any room yet. Create or join one!", Toast.LENGTH_LONG).show()
            } else {
                val data = roomsList.map { mapOf("title" to it.name) }
                val adapter = SimpleAdapter(this, data, android.R.layout.simple_list_item_1, arrayOf("title"), intArrayOf(android.R.id.text1))
                lvRooms.adapter = adapter
                lvRooms.setOnItemClickListener { _, _, position, _ ->
                    val selectedRoom = roomsList[position]
                    roomManager.setCurrentRoomId(selectedRoom.id)
                    startDashboard()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading rooms: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCreateRoomDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_create_room, null)
        val etRoomName = dialogView.findViewById<EditText>(R.id.etRoomName)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                val roomName = etRoomName.text.toString().trim()
                if (roomName.isBlank()) {
                    Toast.makeText(this, "Please enter room name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                try {
                    val newRoom = roomManager.createRoom(roomName, currentUserName, currentUserId)
                    showInviteScreen(newRoom.inviteCode)
                } catch (e: Exception) {
                    Toast.makeText(this, "Failed to create room: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showJoinRoomDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_join_room, null)
        val etInviteCode = dialogView.findViewById<EditText>(R.id.etInviteCode)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Join") { _, _ ->
                val inviteCode = etInviteCode.text.toString().trim().uppercase()
                if (inviteCode.isBlank()) {
                    Toast.makeText(this, "Please enter invite code", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                try {
                    val room = roomManager.joinRoom(inviteCode, currentUserName, currentUserId)
                    if (room != null) {
                        loadUserRooms()  // refresh list
                        Toast.makeText(this, "Joined ${room.name}!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Invalid invite code", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error joining room: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showInviteScreen(inviteCode: String) {
        val intent = Intent(this, RoomInviteActivity::class.java)
        intent.putExtra("INVITE_CODE", inviteCode)
        startActivity(intent)
    }

    private fun startDashboard() {
        val intent = Intent(this, DashboardScreen::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}