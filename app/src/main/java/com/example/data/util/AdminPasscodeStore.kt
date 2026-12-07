package com.example.data.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.adminLockDataStore by preferencesDataStore(name = "admin_passcode_lock")

data class AdminLockState(
    val hasPasscode: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L
) {
    fun remainingLockoutSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        return if (lockoutUntilMillis > nowMillis) {
            ((lockoutUntilMillis - nowMillis) + 999L) / 1000L
        } else 0L
    }
}

object AdminConfig {
    const val ADMIN_EMAIL = "sumiexttt.11@gmail.com"
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 60_000L

    fun isDesignatedAdmin(email: String?, isVerified: Boolean): Boolean {
        return email != null &&
            email.equals(ADMIN_EMAIL, ignoreCase = true) &&
            isVerified
    }
}

class AdminPasscodeStore(private val context: Context) {
    private val keyHash = stringPreferencesKey("passcode_hash")
    private val keySalt = stringPreferencesKey("passcode_salt")
    private val keyAttempts = intPreferencesKey("failed_attempts")
    private val keyLockoutUntil = longPreferencesKey("lockout_until")

    val lockState: Flow<AdminLockState> = context.adminLockDataStore.data.map { prefs ->
        AdminLockState(
            hasPasscode = !prefs[keyHash].isNullOrBlank(),
            failedAttempts = prefs[keyAttempts] ?: 0,
            lockoutUntilMillis = prefs[keyLockoutUntil] ?: 0L
        )
    }

    fun validatePasscodeStrength(passcode: String): String? {
        if (passcode.length < 8) return "Passcode must be at least 8 characters."
        if (!passcode.any { it.isUpperCase() }) return "Include at least one uppercase letter."
        if (!passcode.any { it.isLowerCase() }) return "Include at least one lowercase letter."
        if (!passcode.any { it.isDigit() }) return "Include at least one number."
        if (!passcode.any { !it.isLetterOrDigit() }) return "Include at least one symbol (e.g. @, #, !)."
        return null
    }

    suspend fun createPasscode(passcode: String): Result<Unit> {
        val validationError = validatePasscodeStrength(passcode)
        if (validationError != null) return Result.failure(IllegalArgumentException(validationError))

        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hash = hashPasscode(passcode, salt)

        context.adminLockDataStore.edit { prefs ->
            prefs[keySalt] = salt
            prefs[keyHash] = hash
            prefs[keyAttempts] = 0
            prefs[keyLockoutUntil] = 0L
        }
        return Result.success(Unit)
    }

    suspend fun verifyPasscode(passcode: String): Result<Boolean> {
        val prefs = context.adminLockDataStore.data.first()
        val now = System.currentTimeMillis()
        val lockoutUntil = prefs[keyLockoutUntil] ?: 0L
        if (lockoutUntil > now) {
            val sec = ((lockoutUntil - now) + 999L) / 1000L
            return Result.failure(IllegalStateException("Locked out. Try again in ${sec}s."))
        }

        val salt = prefs[keySalt] ?: return Result.success(false)
        val expectedHash = prefs[keyHash] ?: return Result.success(false)
        val actualHash = hashPasscode(passcode, salt)

        return if (MessageDigest.isEqual(expectedHash.toByteArray(), actualHash.toByteArray())) {
            context.adminLockDataStore.edit {
                it[keyAttempts] = 0
                it[keyLockoutUntil] = 0L
            }
            Result.success(true)
        } else {
            val nextAttempts = (prefs[keyAttempts] ?: 0) + 1
            context.adminLockDataStore.edit {
                if (nextAttempts >= AdminConfig.MAX_FAILED_ATTEMPTS) {
                    it[keyAttempts] = 0
                    it[keyLockoutUntil] = now + AdminConfig.LOCKOUT_DURATION_MS
                } else {
                    it[keyAttempts] = nextAttempts
                }
            }
            if (nextAttempts >= AdminConfig.MAX_FAILED_ATTEMPTS) {
                Result.failure(IllegalStateException("Too many failed attempts. Locked for 60 seconds."))
            } else {
                val left = AdminConfig.MAX_FAILED_ATTEMPTS - nextAttempts
                Result.failure(IllegalArgumentException("Incorrect passcode. $left attempt(s) remaining."))
            }
        }
    }

    private fun hashPasscode(passcode: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$passcode".toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
