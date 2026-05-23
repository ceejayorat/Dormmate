package com.example.dormmate

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class ProfileScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_screen)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            finish()
        }

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        val loggedInEmail = prefs.getString("logged_in_email", "unknown@example.com") ?: "unknown@example.com"
        val email = prefs.getString("email", loggedInEmail) ?: loggedInEmail
        val firstName = prefs.getString("firstName", "Not provided") ?: "Not provided"
        val middleName = prefs.getString("middleName", "") ?: ""
        val lastName = prefs.getString("lastName", "Not provided") ?: "Not provided"

        val tvUsername = findViewById<TextView>(R.id.tvUsernameValue)
        val tvFirstName = findViewById<TextView>(R.id.tvFirstNameValue)
        val tvMiddleName = findViewById<TextView>(R.id.tvMiddleNameValue)
        val tvLastName = findViewById<TextView>(R.id.tvLastNameValue)
        val tvEmail = findViewById<TextView>(R.id.tvEmailValue)

        tvUsername.text = loggedInEmail.substringBefore("@")
        tvFirstName.text = firstName
        tvMiddleName.text = if (middleName.isNotEmpty()) middleName else "—"
        tvLastName.text = lastName
        tvEmail.text = email
    }
}