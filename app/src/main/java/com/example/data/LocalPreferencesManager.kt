package com.example.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.StudyGoal
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.dataStore by preferencesDataStore(name = "stambh_prefs")

sealed class AdminAuthResult {
    data class Success(val mustChangeCredentials: Boolean) : AdminAuthResult()
    data class Invalid(val attemptsLeft: Int) : AdminAuthResult()
    data class LockedOut(val remainingSeconds: Long) : AdminAuthResult()
}

class LocalPreferencesManager(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ADMIN_USERNAME = stringPreferencesKey("admin_username")
        val ADMIN_PASS_HASH = stringPreferencesKey("admin_pass_hash")
        val ADMIN_PASS_SALT = stringPreferencesKey("admin_pass_salt")
        val ADMIN_MUST_CHANGE = booleanPreferencesKey("admin_must_change")
        val ADMIN_FAILED_ATTEMPTS = intPreferencesKey("admin_failed_attempts")
        val ADMIN_LOCKOUT_UNTIL = longPreferencesKey("admin_lockout_until")
        val STUDY_GOALS_JSON = stringPreferencesKey("study_goals_json")
        val CACHED_APP_CONFIG_JSON = stringPreferencesKey("cached_app_config_json")
        val POPUP_SHOW_COUNT = intPreferencesKey("popup_show_count")
        val DEVICE_INSTALL_ID = stringPreferencesKey("device_install_id")
        val ADMIN_PIN_HASH = stringPreferencesKey("admin_pin_hash")
        val ADMIN_PIN_SALT = stringPreferencesKey("admin_pin_salt")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.ENGLISH.name -> AppLanguage.ENGLISH
            else -> AppLanguage.HINDI
        }
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val localGoalsFlow: Flow<List<StudyGoal>> = context.dataStore.data.map { prefs ->
        parseGoalsJson(prefs[Keys.STUDY_GOALS_JSON])
    }

    val cachedConfigFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CACHED_APP_CONFIG_JSON]
    }

    suspend fun cacheConfigJson(json: String) {
        context.dataStore.edit { it[Keys.CACHED_APP_CONFIG_JSON] = json }
    }

    suspend fun getOrCreateDeviceId(): String {
        val prefs = context.dataStore.data.first()
        val existing = prefs[Keys.DEVICE_INSTALL_ID]
        if (!existing.isNullOrBlank()) return existing
        val created = "dev_" + java.util.UUID.randomUUID().toString().take(12)
        context.dataStore.edit { it[Keys.DEVICE_INSTALL_ID] = created }
        return created
    }

    suspend fun getPopupShowCount(): Int = context.dataStore.data.first()[Keys.POPUP_SHOW_COUNT] ?: 0

    suspend fun incrementPopupShowCount() {
        context.dataStore.edit { it[Keys.POPUP_SHOW_COUNT] = (it[Keys.POPUP_SHOW_COUNT] ?: 0) + 1 }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveLocalGoals(goals: List<StudyGoal>) {
        val array = JSONArray()
        goals.forEach { g ->
            array.put(JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("done", g.done)
            })
        }
        context.dataStore.edit { it[Keys.STUDY_GOALS_JSON] = array.toString() }
    }

    private fun parseGoalsJson(raw: String?): List<StudyGoal> {
        if (raw.isNullOrBlank()) {
            return listOf(
                StudyGoal("g1", "गणित / Maths — 10 सवाल अभ्यास", false),
                StudyGoal("g2", "विज्ञान / Science — आज का क्विज़", false)
            )
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                StudyGoal(
                    id = obj.optString("id", "g$i"),
                    title = obj.optString("title", ""),
                    done = obj.optBoolean("done", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // सुनिश्चित करें कि पहली बार डिफ़ॉल्ट क्रेडेंशियल (admin / password) हैश होकर सेव हों
    private suspend fun ensureAdminInitialized() {
        val prefs = context.dataStore.data.first()
        if (prefs[Keys.ADMIN_PASS_HASH] == null) {
            val salt = generateSalt()
            val hash = hashPassword("password", salt)
            context.dataStore.edit {
                it[Keys.ADMIN_USERNAME] = "admin"
                it[Keys.ADMIN_PASS_SALT] = salt
                it[Keys.ADMIN_PASS_HASH] = hash
                it[Keys.ADMIN_MUST_CHANGE] = true
                it[Keys.ADMIN_FAILED_ATTEMPTS] = 0
                it[Keys.ADMIN_LOCKOUT_UNTIL] = 0L
            }
        }
    }

    suspend fun getLockoutRemainingSeconds(): Long {
        val prefs = context.dataStore.data.first()
        val now = System.currentTimeMillis()
        val lockoutUntil = prefs[Keys.ADMIN_LOCKOUT_UNTIL] ?: 0L
        return if (lockoutUntil > now) ((lockoutUntil - now) / 1000L).coerceAtLeast(1L) else 0L
    }

    suspend fun verifyAdminLogin(
        username: String,
        password: String,
        maxAttempts: Int = 5,
        lockoutMinutes: Long = 3L
    ): AdminAuthResult {
        ensureAdminInitialized()
        val prefs = context.dataStore.data.first()
        val now = System.currentTimeMillis()
        val lockoutUntil = prefs[Keys.ADMIN_LOCKOUT_UNTIL] ?: 0L
        if (lockoutUntil > now) {
            return AdminAuthResult.LockedOut(((lockoutUntil - now) / 1000L).coerceAtLeast(1L))
        }

        val savedUser = prefs[Keys.ADMIN_USERNAME] ?: "admin"
        val savedHash = prefs[Keys.ADMIN_PASS_HASH] ?: ""
        val savedSalt = prefs[Keys.ADMIN_PASS_SALT] ?: ""
        val mustChange = prefs[Keys.ADMIN_MUST_CHANGE] ?: true

        val candidateHash = hashPassword(password, savedSalt)
        return if (username.trim() == savedUser && constantTimeEquals(candidateHash, savedHash)) {
            context.dataStore.edit {
                it[Keys.ADMIN_FAILED_ATTEMPTS] = 0
                it[Keys.ADMIN_LOCKOUT_UNTIL] = 0L
            }
            AdminAuthResult.Success(mustChangeCredentials = mustChange)
        } else {
            val attempts = (prefs[Keys.ADMIN_FAILED_ATTEMPTS] ?: 0) + 1
            val limit = maxAttempts.coerceIn(2, 10)
            if (attempts >= limit) {
                val lockDurationMs = lockoutMinutes.coerceIn(1L, 30L) * 60 * 1000L
                context.dataStore.edit {
                    it[Keys.ADMIN_FAILED_ATTEMPTS] = 0
                    it[Keys.ADMIN_LOCKOUT_UNTIL] = now + lockDurationMs
                }
                AdminAuthResult.LockedOut(lockDurationMs / 1000L)
            } else {
                context.dataStore.edit { it[Keys.ADMIN_FAILED_ATTEMPTS] = attempts }
                AdminAuthResult.Invalid(attemptsLeft = limit - attempts)
            }
        }
    }

    suspend fun setAdminPin(pin: String): Result<Unit> {
        val clean = pin.trim()
        if (clean.length !in 4..8 || !clean.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("PIN must be 4–8 digits"))
        }
        val salt = generateSalt()
        val hash = hashPassword(clean, salt)
        context.dataStore.edit {
            it[Keys.ADMIN_PIN_SALT] = salt
            it[Keys.ADMIN_PIN_HASH] = hash
        }
        return Result.success(Unit)
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        val prefs = context.dataStore.data.first()
        val salt = prefs[Keys.ADMIN_PIN_SALT] ?: return false
        val hash = prefs[Keys.ADMIN_PIN_HASH] ?: return false
        return constantTimeEquals(hashPassword(pin.trim(), salt), hash)
    }

    suspend fun hasAdminPin(): Boolean = !context.dataStore.data.first()[Keys.ADMIN_PIN_HASH].isNullOrBlank()

    suspend fun updateAdminCredentials(newUsername: String, newPassword: String): Result<Unit> {
        val trimmedUser = newUsername.trim()
        if (trimmedUser.length < 4) {
            return Result.failure(IllegalArgumentException("Username must be at least 4 characters"))
        }
        if (newPassword.length < 10) {
            return Result.failure(IllegalArgumentException("Password must be at least 10 characters"))
        }
        val salt = generateSalt()
        val hash = hashPassword(newPassword, salt)
        context.dataStore.edit {
            it[Keys.ADMIN_USERNAME] = trimmedUser
            it[Keys.ADMIN_PASS_SALT] = salt
            it[Keys.ADMIN_PASS_HASH] = hash
            it[Keys.ADMIN_MUST_CHANGE] = false
            it[Keys.ADMIN_FAILED_ATTEMPTS] = 0
            it[Keys.ADMIN_LOCKOUT_UNTIL] = 0L
        }
        return Result.success(Unit)
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, 65536, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
