package com.ethiostem.bridge.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class UserProfile(
    val email: String,
    val name: String,
    val grade: Int,
    val region: String = "Addis Ababa",
    val isAccountVerified: Boolean = true,
    val securityToken: String = ""
)

data class StoredUserRecord(
    val email: String,
    val name: String,
    val grade: Int,
    val region: String,
    val passwordHash: String,
    val securityToken: String
)

object UserSessionManager {
    private const val PREF_NAME = "ethiostem_secure_users_db"
    private const val KEY_REGISTERED_USERS = "registered_users_json"
    private const val KEY_ACTIVE_USER_EMAIL = "active_user_email"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"

    private val gson = Gson()
    private val mapType = object : TypeToken<MutableMap<String, StoredUserRecord>>() {}.type

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private fun loadUsersMap(context: Context): MutableMap<String, StoredUserRecord> {
        val json = getPrefs(context).getString(KEY_REGISTERED_USERS, "{}")
        return try {
            gson.fromJson(json, mapType) ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }
    }

    private fun saveUsersMap(context: Context, map: Map<String, StoredUserRecord>) {
        val json = gson.toJson(map)
        getPrefs(context).edit().putString(KEY_REGISTERED_USERS, json).apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getCurrentUser(context: Context): UserProfile? {
        val prefs = getPrefs(context)
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null
        val activeEmail = prefs.getString(KEY_ACTIVE_USER_EMAIL, "").orEmpty().lowercase().trim()
        if (activeEmail.isEmpty()) return null

        val usersMap = loadUsersMap(context)
        val record = usersMap[activeEmail] ?: return null

        return UserProfile(
            email = record.email,
            name = record.name,
            grade = record.grade,
            region = record.region,
            isAccountVerified = true,
            securityToken = record.securityToken
        )
    }

    sealed class AuthResult {
        object Success : AuthResult()
        object EmailAlreadyExists : AuthResult()
        object AccountNotFound : AuthResult()
        object InvalidPassword : AuthResult()
    }

    fun registerUser(context: Context, profile: UserProfile, rawPassword: String): AuthResult {
        val emailKey = profile.email.lowercase().trim()
        val usersMap = loadUsersMap(context)

        if (usersMap.containsKey(emailKey)) {
            return AuthResult.EmailAlreadyExists
        }

        val passwordHash = SecurityHelper.hashSha256(rawPassword)
        val secToken = SecurityHelper.hashSha256("${emailKey}_${System.currentTimeMillis()}")

        val record = StoredUserRecord(
            email = profile.email.trim(),
            name = profile.name.trim(),
            grade = profile.grade,
            region = profile.region,
            passwordHash = passwordHash,
            securityToken = secToken
        )

        usersMap[emailKey] = record
        saveUsersMap(context, usersMap)

        // Set active session
        getPrefs(context).edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_ACTIVE_USER_EMAIL, emailKey)
            .apply()

        SecurityHelper.resetFailedAttempts(context)
        return AuthResult.Success
    }

    fun signInUser(context: Context, emailInput: String, rawPasswordInput: String): AuthResult {
        val emailKey = emailInput.lowercase().trim()
        val usersMap = loadUsersMap(context)

        val record = usersMap[emailKey] ?: return AuthResult.AccountNotFound

        val inputHash = SecurityHelper.hashSha256(rawPasswordInput)
        if (record.passwordHash != inputHash) {
            return AuthResult.InvalidPassword
        }

        // Set active session
        getPrefs(context).edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_ACTIVE_USER_EMAIL, emailKey)
            .apply()

        SecurityHelper.resetFailedAttempts(context)
        return AuthResult.Success
    }

    fun logout(context: Context) {
        getPrefs(context).edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .remove(KEY_ACTIVE_USER_EMAIL)
            .apply()
    }
}
