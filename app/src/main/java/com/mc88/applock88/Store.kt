package com.mc88.applock88

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class Store private constructor(context: Context) {
    val prefs: SharedPreferences = context.getSharedPreferences("AppLockPrefs", Context.MODE_PRIVATE)

    var themeIndex by mutableStateOf(prefs.getInt("theme_index", 0))
        private set
    var graceMs by mutableLongStateOf(prefs.getLong("grace_ms", 15_000L))
        private set
    var relockOnScreenOff by mutableStateOf(prefs.getBoolean("relock_screen_off", true))
        private set
    var biometric by mutableStateOf(prefs.getBoolean("biometric", true))
        private set
    var protectionActive by mutableStateOf(prefs.getBoolean("is_protection_active", false))
        private set
    var lockedApps by mutableStateOf(prefs.getStringSet("locked_apps", emptySet()).orEmpty().toSet())
        private set
    var ignoredApps by mutableStateOf(prefs.getStringSet("ignored_apps", emptySet()).orEmpty().toSet())
        private set
    var lockoutUntil by mutableLongStateOf(prefs.getLong("lockout_until", 0L))
        private set
    private var fails = prefs.getInt("fails", 0)
    private var hasPinState by mutableStateOf(prefs.getString("pin_hash", null) != null)

    init {
        val legacy = prefs.getString("pin", null)
        if (legacy != null) {
            if (!hasPinState && legacy.length >= 4) setPin(legacy)
            prefs.edit().remove("pin").remove("use_accessibility").remove("unlocked_app").remove("unlock_time").remove("timeout_ms").apply()
        }
    }

    fun saveTheme(value: Int) {
        themeIndex = value
        prefs.edit().putInt("theme_index", value).apply()
    }

    fun saveGrace(value: Long) {
        graceMs = value
        prefs.edit().putLong("grace_ms", value).apply()
    }

    fun saveRelockOnScreenOff(value: Boolean) {
        relockOnScreenOff = value
        prefs.edit().putBoolean("relock_screen_off", value).apply()
    }

    fun saveBiometric(value: Boolean) {
        biometric = value
        prefs.edit().putBoolean("biometric", value).apply()
    }

    fun saveProtection(value: Boolean) {
        protectionActive = value
        prefs.edit().putBoolean("is_protection_active", value).apply()
    }

    fun setLocked(pkg: String, locked: Boolean) {
        lockedApps = if (locked) lockedApps + pkg else lockedApps - pkg
        prefs.edit().putStringSet("locked_apps", lockedApps).apply()
    }

    fun addLocked(packages: Collection<String>) {
        lockedApps = lockedApps + packages
        prefs.edit().putStringSet("locked_apps", lockedApps).apply()
    }

    fun setIgnored(pkg: String, ignored: Boolean) {
        ignoredApps = if (ignored) ignoredApps + pkg else ignoredApps - pkg
        prefs.edit().putStringSet("ignored_apps", ignoredApps).apply()
    }

    fun hasPin(): Boolean = hasPinState

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString("pin_salt", Base64.getEncoder().encodeToString(salt))
            .putString("pin_hash", Base64.getEncoder().encodeToString(hash(pin, salt)))
            .apply()
        hasPinState = true
        registerSuccess()
    }

    fun checkPin(pin: String): Boolean {
        val saltText = prefs.getString("pin_salt", null) ?: return false
        val hashText = prefs.getString("pin_hash", null) ?: return false
        val expected = Base64.getDecoder().decode(hashText)
        val actual = hash(pin, Base64.getDecoder().decode(saltText))
        return MessageDigest.isEqual(expected, actual)
    }

    fun registerFailure() {
        fails += 1
        if (fails >= 5) {
            val step = minOf(fails - 5, 5)
            lockoutUntil = System.currentTimeMillis() + minOf(30_000L shl step, 900_000L)
        }
        prefs.edit().putInt("fails", fails).putLong("lockout_until", lockoutUntil).apply()
    }

    fun registerSuccess() {
        fails = 0
        lockoutUntil = 0L
        prefs.edit().putInt("fails", 0).putLong("lockout_until", 0L).apply()
    }

    private fun hash(pin: String, salt: ByteArray): ByteArray =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(pin.toCharArray(), salt, 60_000, 256))
            .encoded

    companion object {
        @Volatile
        private var instance: Store? = null

        fun get(context: Context): Store =
            instance ?: synchronized(this) {
                instance ?: Store(context.applicationContext).also { instance = it }
            }
    }
}
