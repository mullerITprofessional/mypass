package com.privatevault.app.domain.repository

import com.privatevault.app.domain.model.AppThemeMode
import com.privatevault.app.domain.model.SecuritySettings
import kotlinx.coroutines.flow.Flow

interface SecurityPreferencesRepository {
    fun isVaultInitialized(): Boolean
    fun saveVaultRecord(
        kdfAlgorithm: String,
        salt: ByteArray,
        wrappedDbKey: ByteArray
    )
    fun getKdfAlgorithm(): String
    fun getSalt(): ByteArray
    fun getWrappedDbKey(): ByteArray

    fun isBiometricEnrolled(): Boolean
    fun saveBiometricRecord(wrappedKey: ByteArray, iv: ByteArray)
    fun getBiometricWrappedKey(): ByteArray?
    fun getBiometricIv(): ByteArray?
    fun clearBiometricRecord()

    fun getSecuritySettings(): Flow<SecuritySettings>
    suspend fun updateTheme(mode: AppThemeMode)
    suspend fun updateAutoLockDuration(seconds: Int)
    suspend fun updateClipboardClearDuration(seconds: Int)
    suspend fun setBiometricEnabled(enabled: Boolean)
}
