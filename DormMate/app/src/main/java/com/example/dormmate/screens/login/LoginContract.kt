package com.example.dormmate.screens.login

class LoginContract {
    interface View {
        fun showEmptyMessage()
        fun showSuccessMessage()
        fun showDashboardScreen()
        fun showInvalidCredentials()
    }

    interface Presenter {
        fun validateCredentials(username: String, password: String )
    }
}