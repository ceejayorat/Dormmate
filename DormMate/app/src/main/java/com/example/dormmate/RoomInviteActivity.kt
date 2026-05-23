package com.example.dormmate

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RoomInviteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_invite)

        val inviteCode = intent.getStringExtra("INVITE_CODE") ?: ""
        findViewById<TextView>(R.id.tvInviteCode).text = inviteCode

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Join my DormMate room with code: $inviteCode")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share Invite Code"))
        }

        findViewById<Button>(R.id.btnContinueToDashboard).setOnClickListener {
            startActivity(Intent(this, DashboardScreen::class.java))
            finish()
        }
    }
}