package com.example.proiectcalculmobil.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.proiectcalculmobil.data.remote.LoginRequest
import com.example.proiectcalculmobil.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

/**
 * Data class representing the current user session
 */
data class UserSession(
    val userId: Int,
    val username: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val accessToken: String,
    val isLoggedIn: Boolean = true
)

/**
 * Repository for managing user authentication
 * Supports both local authentication and remote API authentication
 */
class AuthRepository(private val context: Context) {

    private val apiService = RetrofitClient.todoApiService

    // DataStore keys
    private object PreferencesKeys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = intPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val FIRST_NAME = stringPreferencesKey("first_name")
        val LAST_NAME = stringPreferencesKey("last_name")
        val EMAIL = stringPreferencesKey("email")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val USE_LOCAL_AUTH = booleanPreferencesKey("use_local_auth")
    }

    // Flow to observe login state
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.IS_LOGGED_IN] ?: false
    }

    // Flow to observe current user session
    val userSession: Flow<UserSession?> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[PreferencesKeys.IS_LOGGED_IN] ?: false
        if (isLoggedIn) {
            UserSession(
                userId = preferences[PreferencesKeys.USER_ID] ?: 0,
                username = preferences[PreferencesKeys.USERNAME] ?: "",
                firstName = preferences[PreferencesKeys.FIRST_NAME] ?: "",
                lastName = preferences[PreferencesKeys.LAST_NAME] ?: "",
                email = preferences[PreferencesKeys.EMAIL] ?: "",
                accessToken = preferences[PreferencesKeys.ACCESS_TOKEN] ?: "",
                isLoggedIn = true
            )
        } else {
            null
        }
    }

    /**
     * Login with DummyJSON API
     * Uses test credentials from DummyJSON: https://dummyjson.com/users
     * Example: username: "emilys", password: "emilyspass"
     */
    suspend fun loginWithApi(username: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            try {
                val loginRequest = LoginRequest(username, password)
                val response = apiService.login(loginRequest)

                if (response.isSuccessful) {
                    val loginResponse = response.body()!!
                    val session = UserSession(
                        userId = loginResponse.id,
                        username = loginResponse.username,
                        firstName = loginResponse.firstName,
                        lastName = loginResponse.lastName,
                        email = loginResponse.email,
                        accessToken = loginResponse.accessToken
                    )

                    // Save session to DataStore
                    saveSession(session, useLocalAuth = false)

                    Result.success(session)
                } else {
                    Result.failure(Exception("Login failed: ${response.code()} ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Local authentication (demo mode)
     * Accepts any non-empty username/password
     */
    suspend fun loginLocal(username: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            try {
                // Simple validation
                if (username.isBlank() || password.isBlank()) {
                    return@withContext Result.failure(Exception("Username and password are required"))
                }

                if (password.length < 4) {
                    return@withContext Result.failure(Exception("Password must be at least 4 characters"))
                }

                // Create local session
                val session = UserSession(
                    userId = username.hashCode(),
                    username = username,
                    firstName = username.replaceFirstChar { it.uppercase() },
                    lastName = "User",
                    email = "$username@local.app",
                    accessToken = "local_token_${System.currentTimeMillis()}"
                )

                // Save session to DataStore
                saveSession(session, useLocalAuth = true)

                Result.success(session)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private suspend fun saveSession(session: UserSession, useLocalAuth: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = true
            preferences[PreferencesKeys.USER_ID] = session.userId
            preferences[PreferencesKeys.USERNAME] = session.username
            preferences[PreferencesKeys.FIRST_NAME] = session.firstName
            preferences[PreferencesKeys.LAST_NAME] = session.lastName
            preferences[PreferencesKeys.EMAIL] = session.email
            preferences[PreferencesKeys.ACCESS_TOKEN] = session.accessToken
            preferences[PreferencesKeys.USE_LOCAL_AUTH] = useLocalAuth
        }
    }

    /**
     * Logout and clear session
     */
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * Check if user is currently logged in
     */
    suspend fun isUserLoggedIn(): Boolean {
        return context.dataStore.data.first()[PreferencesKeys.IS_LOGGED_IN] ?: false
    }

    /**
     * Get current access token
     */
    suspend fun getAccessToken(): String? {
        return context.dataStore.data.first()[PreferencesKeys.ACCESS_TOKEN]
    }

    /**
     * Get current user ID
     */
    suspend fun getCurrentUserId(): Int? {
        val isLoggedIn = context.dataStore.data.first()[PreferencesKeys.IS_LOGGED_IN] ?: false
        return if (isLoggedIn) {
            context.dataStore.data.first()[PreferencesKeys.USER_ID]
        } else {
            null
        }
    }
}
