package com.example.sooul.utils

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sooul_supabase_session", Context.MODE_PRIVATE)

    val userId: String
        get() = prefs.getString(KEY_USER_ID, "") ?: ""

    val accessToken: String
        get() = prefs.getString(KEY_ACCESS_TOKEN, "") ?: ""

    val authorizationHeader: String
        get() = "Bearer $accessToken"

    fun hasSession(): Boolean = userId.isNotBlank() && accessToken.isNotBlank()

    private companion object {
        const val KEY_USER_ID = "supabase_user_id"
        const val KEY_ACCESS_TOKEN = "supabase_access_token"
    }
}

