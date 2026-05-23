package com.example.dormmate.app

import android.app.Application
import android.util.Log
import com.example.dormmate.data.User

class CustomApp: Application() {

    private val user = User("test", "1111")

    override fun onCreate() {
        super.onCreate()
    }

    fun getUser() = this.user
}
