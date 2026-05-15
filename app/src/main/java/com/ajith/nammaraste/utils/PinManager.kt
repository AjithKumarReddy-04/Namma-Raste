package com.ajith.nammaraste.utils

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.mindrot.jbcrypt.BCrypt

object PinManager {
    private const val PREFS_NAME = "namma_raste_secure_prefs"
    private const val KEY_ADMIN_PIN = "admin_pin_hash"

    private fun getPrefs(context: Context): android.content.SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun isPinSet(context: Context): Boolean {
        return getPrefs(context).contains(KEY_ADMIN_PIN)
    }

    fun setPin(context: Context, pin: String) {
        val hash = BCrypt.hashpw(pin, BCrypt.gensalt())
        getPrefs(context).edit().putString(KEY_ADMIN_PIN, hash).apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        val hash = getPrefs(context).getString(KEY_ADMIN_PIN, null) ?: return false
        return try {
            BCrypt.checkpw(pin, hash)
        } catch (e: Exception) {
            false
        }
    }
}
