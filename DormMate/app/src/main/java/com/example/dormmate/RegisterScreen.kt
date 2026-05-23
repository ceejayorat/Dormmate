package com.example.dormmate

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dormmate.screens.login.Login
import java.util.UUID

class RegisterScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_screen)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            finish()
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etFirstName = findViewById<EditText>(R.id.etFirstName)
        val etMiddleName = findViewById<EditText>(R.id.etMiddleName)
        val etLastName = findViewById<EditText>(R.id.etLastName)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etRePassword = findViewById<EditText>(R.id.etRePassword)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnSubmit.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val firstName = etFirstName.text.toString().trim()
            val middleName = etMiddleName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val rePassword = etRePassword.text.toString().trim()

            when {
                email.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                        password.isEmpty() || rePassword.isEmpty() -> {
                    Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                }
                password != rePassword -> {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    val userId = UUID.randomUUID().toString()
                    val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    with(prefs.edit()) {
                        putString("email", email)
                        putString("firstName", firstName)
                        putString("middleName", middleName)
                        putString("lastName", lastName)
                        putString("password", password)
                        putString("user_id", userId)
                        apply()
                    }
                    Toast.makeText(this, "Registration successful!", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, Login::class.java))
                    finish()
                }
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
            finish()
        }
    }
}