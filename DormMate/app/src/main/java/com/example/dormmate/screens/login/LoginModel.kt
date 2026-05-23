package com.example.dormmate.screens.login

import com.example.dormmate.app.CustomApp

class LoginModel(private val app: CustomApp) {
    fun isValidCredentials(username: String, password: String): Boolean {
        val user = app.getUser()
        return user.username.equals(username, false)
                && user.password.equals(password, false)
    }
}