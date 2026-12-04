package com.example.as4

import android.content.Context

// singleton object to manage the login session
// uses SharedPreferences to save details between app restarts
object PrefsHelper {

    // shared prefs file name
    private const val PREFS_NAME = "CareLinkPrefs"

    // keys for storing each value
    private const val KEY_USER_ID = "userId"
    private const val KEY_USER_FULL_NAME = "userFullName"
    private const val KEY_USER_ROLE = "userRole"
    private const val KEY_IS_LOGGED_IN = "isLoggedIn"

    // save the session after a successful login
    fun saveSession(context: Context, userId: Int, fullName: String, role: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_FULL_NAME, fullName)
        editor.putString(KEY_USER_ROLE, role)
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.apply() // use apply not commit so it doesnt block the ui
    }

    // clear session on logout
    fun clearSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    // check if someone is already logged in
    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // get the saved session details
    fun getSession(context: Context): Triple<Int, String, String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userId = prefs.getInt(KEY_USER_ID, 0)
        val fullName = prefs.getString(KEY_USER_FULL_NAME, "") ?: ""
        val role = prefs.getString(KEY_USER_ROLE, "") ?: ""
        return Triple(userId, fullName, role)
    }
}
