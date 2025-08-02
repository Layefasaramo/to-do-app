// data/repository/TokenRepository.kt

package com.example.myapplication.data.repository

import android.content.Context
import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenRepository @Inject constructor(
    private val context: Context
) {

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val AUTH_TOKEN_KEY = "auth_token"
        private const val USER_NAME_KEY = "user_name"
    }

    /**
     * Saves the authentication token to shared preferences.
     * @param token The token to be saved.
     */
    fun saveAuthToken(token: String) {
        sharedPreferences.edit().putString(AUTH_TOKEN_KEY, token).apply()
    }

    /**
     * Retrieves the authentication token from shared preferences.
     * @return The saved token or null if it doesn't exist.
     */
    fun getAuthToken(): String? {
        return sharedPreferences.getString(AUTH_TOKEN_KEY, null)
    }

    /**
     * Saves the user's name to shared preferences.
     * @param userName The name to be saved.
     */
    fun saveUserName(userName: String) {
        sharedPreferences.edit().putString(USER_NAME_KEY, userName).apply()
    }

    /**
     * Retrieves the user's name from shared preferences.
     * @return The saved name or an empty string if it doesn't exist.
     */
    fun getUserName(): String {
        return sharedPreferences.getString(USER_NAME_KEY, "") ?: ""
    }

    /**
     * Checks if a user is currently logged in.
     * @return true if a token exists, false otherwise.
     */
    fun isLoggedIn(): Boolean {
        return getAuthToken() != null
    }

    /**
     * Clears all authentication-related data from shared preferences.
     */
    fun clearAuthData() {
        sharedPreferences.edit().clear().apply()
    }
}
