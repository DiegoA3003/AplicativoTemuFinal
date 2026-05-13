package com.example.proyectofinal.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun saveUser(email: String, name: String, method: String) {
        prefs.edit().apply {
            putString("user_email", email)
            putString("user_name", name)
            putString("login_method", method) // "email", "google", "facebook"
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun saveDiscount(discount: Int) {
        prefs.edit().putInt("current_discount", discount).apply()
    }

    fun getDiscount(): Int = prefs.getInt("current_discount", 0)

    fun clearDiscount() {
        prefs.edit().remove("current_discount").apply()
    }

    fun getUserName(): String = prefs.getString("user_name", "Usuario") ?: "Usuario"
    fun getUserEmail(): String = prefs.getString("user_email", "invitado@andes.com") ?: "invitado@andes.com"
    fun getLoginMethod(): String = prefs.getString("login_method", "email") ?: "email"
    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun logout() {
        prefs.edit().clear().apply()
    }
}
