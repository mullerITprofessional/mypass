package com.privatevault.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import java.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.privatevault.app.domain.model.AppThemeMode
import com.privatevault.app.domain.model.SecuritySettings
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SecurityPreferencesRepositoryImpl(
    private val context: Context
) : SecurityPreferencesRepository {

    companion object {
        private const val PREFS_FILE_NAME = "private_vault_secure_prefs"
        private const val KEY_IS_INITIALIZED = "key_is_initialized"
        private const val KEY_KDF_ALGO = "key_kdf_algo"
        private const val KEY_SALT = "key_salt"
        private const val KEY_WRAPPED_DB_KEY = "key_wrapped_db_key"
        private const val KEY_BIOMETRIC_ENROLLED = "key_biometric_enrolled"
        private const val KEY_BIOMETRIC_WRAPPED_KEY = "key_biometric_wrapped_key"
        private const val KEY_BIOMETRIC_IV = "key_biometric_iv"
        private const val KEY_THEME = "key_theme"
        private const val KEY_AUTO_LOCK_SEC = "key_auto_lock_sec"
        private const val KEY_CLIPBOARD_CLEAR_SEC = "key_clipboard_clear_sec"
    }

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    override fun isVaultInitialized(): Boolean {
        return prefs.getBoolean(KEY_IS_INITIALIZED, false)
    }

    override fun saveVaultRecord(
        kdfAlgorithm: String,
        salt: ByteArray,
        wrappedDbKey: ByteArray
    ) {
        prefs.edit()
            .putBoolean(KEY_IS_INITIALIZED, true)
            .putString(KEY_KDF_ALGO, kdfAlgorithm)
            .putString(KEY_SALT, Base64.getEncoder().encodeToString(salt))
            .putString(KEY_WRAPPED_DB_KEY, Base64.getEncoder().encodeToString(wrappedDbKey))
            .apply()
    }

    override fun getKdfAlgorithm(): String {
        return prefs.getString(KEY_KDF_ALGO, "ARGON2ID") ?: "ARGON2ID"
    }

    override fun getSalt(): ByteArray {
        val str = prefs.getString(KEY_SALT, null)
            ?: throw IllegalStateException("Vault salt not found")
        return Base64.getDecoder().decode(str)
    }

    override fun getWrappedDbKey(): ByteArray {
        val str = prefs.getString(KEY_WRAPPED_DB_KEY, null)
            ?: throw IllegalStateException("Wrapped DB key not found")
        return Base64.getDecoder().decode(str)
    }

    override fun isBiometricEnrolled(): Boolean {
        return prefs.getBoolean(KEY_BIOMETRIC_ENROLLED, false)
    }

    override fun saveBiometricRecord(wrappedKey: ByteArray, iv: ByteArray) {
        prefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENROLLED, true)
            .putString(KEY_BIOMETRIC_WRAPPED_KEY, Base64.getEncoder().encodeToString(wrappedKey))
            .putString(KEY_BIOMETRIC_IV, Base64.getEncoder().encodeToString(iv))
            .apply()
    }

    override fun getBiometricWrappedKey(): ByteArray? {
        val str = prefs.getString(KEY_BIOMETRIC_WRAPPED_KEY, null) ?: return null
        return Base64.getDecoder().decode(str)
    }

    override fun getBiometricIv(): ByteArray? {
        val str = prefs.getString(KEY_BIOMETRIC_IV, null) ?: return null
        return Base64.getDecoder().decode(str)
    }

    override fun clearBiometricRecord() {
        prefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENROLLED, false)
            .remove(KEY_BIOMETRIC_WRAPPED_KEY)
            .remove(KEY_BIOMETRIC_IV)
            .apply()
    }

    override fun getSecuritySettings(): Flow<SecuritySettings> = callbackFlow {
        fun currentSettings(): SecuritySettings {
            val themeStr = prefs.getString(KEY_THEME, AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name
            val theme = try {
                AppThemeMode.valueOf(themeStr)
            } catch (e: Exception) {
                AppThemeMode.DARK
            }
            val bio = prefs.getBoolean(KEY_BIOMETRIC_ENROLLED, false)
            val autoLock = prefs.getInt(KEY_AUTO_LOCK_SEC, 60)
            val clipClear = prefs.getInt(KEY_CLIPBOARD_CLEAR_SEC, 30)
            val kdf = prefs.getString(KEY_KDF_ALGO, "ARGON2ID") ?: "ARGON2ID"

            return SecuritySettings(
                themeMode = theme,
                isBiometricEnabled = bio,
                autoLockDurationSeconds = autoLock,
                clipboardClearSeconds = clipClear,
                kdfAlgorithm = kdf
            )
        }

        trySend(currentSettings())

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(currentSettings())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    override suspend fun updateTheme(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    override suspend fun updateAutoLockDuration(seconds: Int) {
        prefs.edit().putInt(KEY_AUTO_LOCK_SEC, seconds).apply()
    }

    override suspend fun updateClipboardClearDuration(seconds: Int) {
        prefs.edit().putInt(KEY_CLIPBOARD_CLEAR_SEC, seconds).apply()
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        if (!enabled) {
            clearBiometricRecord()
        } else {
            prefs.edit().putBoolean(KEY_BIOMETRIC_ENROLLED, true).apply()
        }
    }
}
