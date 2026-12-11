package com.ethiostem.bridge.util

import android.content.Context
import android.content.SharedPreferences
import java.io.File
import java.security.MessageDigest
import java.util.regex.Pattern

enum class PasswordStrength(val label: String, val score: Int) {
    WEAK("Weak (Needs length >= 8, number & symbol)", 1),
    MEDIUM("Medium (Good, add special symbols)", 2),
    STRONG("Strong (Payment Grade Security)", 3)
}

object SecurityHelper {

    private const val PREF_LOCKOUT = "ethiostem_security_lockout"
    private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
    private const val KEY_LOCKOUT_TIME = "lockout_timestamp"
    private const val MAX_FAILED_ATTEMPTS = 5
    private const val LOCKOUT_DURATION_MS = 30_000L // 30 seconds lockout

    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    )

    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        return EMAIL_PATTERN.matcher(email.trim()).matches()
    }

    fun isValidFullName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.length < 3) return false
        val parts = trimmed.split(Regex("\\s+"))
        return parts.size >= 2 // Requires First Name + Last Name
    }

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        if (password.length < 8) return PasswordStrength.WEAK

        var hasUpper = false
        var hasLower = false
        var hasDigit = false
        var hasSpecial = false

        for (ch in password) {
            when {
                ch.isUpperCase() -> hasUpper = true
                ch.isLowerCase() -> hasLower = true
                ch.isDigit() -> hasDigit = true
                else -> hasSpecial = true
            }
        }

        val criteriaMet = listOf(hasUpper, hasLower, hasDigit, hasSpecial).count { it }

        return when {
            criteriaMet >= 4 -> PasswordStrength.STRONG
            criteriaMet >= 2 && password.length >= 8 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.WEAK
        }
    }

    fun hashSha256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            input.hashCode().toString()
        }
    }

    fun isAccountLocked(context: Context): Pair<Boolean, Long> {
        val prefs = context.getSharedPreferences(PREF_LOCKOUT, Context.MODE_PRIVATE)
        val lockoutTimestamp = prefs.getLong(KEY_LOCKOUT_TIME, 0L)
        val now = System.currentTimeMillis()

        if (lockoutTimestamp > 0 && now < lockoutTimestamp + LOCKOUT_DURATION_MS) {
            val remainingSec = (lockoutTimestamp + LOCKOUT_DURATION_MS - now) / 1000
            return Pair(true, remainingSec)
        }

        if (lockoutTimestamp > 0 && now >= lockoutTimestamp + LOCKOUT_DURATION_MS) {
            // Lockout expired, reset attempts
            prefs.edit().clear().apply()
        }

        return Pair(false, 0L)
    }

    fun recordFailedAttempt(context: Context): Pair<Boolean, String> {
        val prefs = context.getSharedPreferences(PREF_LOCKOUT, Context.MODE_PRIVATE)
        val currentAttempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1

        return if (currentAttempts >= MAX_FAILED_ATTEMPTS) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, currentAttempts)
                .putLong(KEY_LOCKOUT_TIME, System.currentTimeMillis())
                .apply()
            Pair(true, "Too many failed attempts! Security lockout active for 30 seconds.")
        } else {
            prefs.edit().putInt(KEY_FAILED_ATTEMPTS, currentAttempts).apply()
            val remaining = MAX_FAILED_ATTEMPTS - currentAttempts
            Pair(false, "Invalid credentials. $remaining attempt(s) remaining before lockout.")
        }
    }

    fun resetFailedAttempts(context: Context) {
        context.getSharedPreferences(PREF_LOCKOUT, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun isDeviceRooted(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su"
        )
        return paths.any { File(it).exists() }
    }
}
