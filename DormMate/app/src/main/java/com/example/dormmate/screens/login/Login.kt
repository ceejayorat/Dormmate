package com.example.dormmate.screens.login

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dormmate.R
import com.example.dormmate.RoomLandingActivity
import com.example.dormmate.RegisterScreen

class Login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_screen)

        val etEmail = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvCreateAccount = findViewById<TextView>(R.id.tvCreateAccount)

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        // Auto‑login check
        val loggedInUserId = prefs.getString("logged_in_user_id", null)
        if (loggedInUserId != null) {
            goToRoomScreen()
            return
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val registeredEmail = prefs.getString("email", null)
            val registeredPassword = prefs.getString("password", null)
            val registeredUserId = prefs.getString("user_id", null)

            if (registeredEmail != null && registeredPassword != null &&
                email.equals(registeredEmail, ignoreCase = true) && password == registeredPassword) {
                // Store logged‑in user ID
                prefs.edit().putString("logged_in_user_id", registeredUserId).apply()
                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                goToRoomScreen()
                finish()
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
            }
        }

        tvCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterScreen::class.java))
        }
    }

    private fun goToRoomScreen() {
        try {
            startActivity(Intent(this, RoomLandingActivity::class.java))
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading room screen: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}