package com.privatevault.app.domain.usecase.security

import com.privatevault.app.data.crypto.KeyStoreManager
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.security.VaultSessionManager
import javax.crypto.Cipher

class BiometricAuthUseCase(
    private val keyStoreManager: KeyStoreManager,
    private val securityPrefs: SecurityPreferencesRepository,
    private val sessionManager: VaultSessionManager
) {
    fun canUnlockWithBiometrics(): Boolean {
        return securityPrefs.isBiometricEnrolled() &&
                securityPrefs.getBiometricWrappedKey() != null &&
                securityPrefs.getBiometricIv() != null
    }

    fun prepareCipherForEnrollment(): Cipher {
        keyStoreManager.createBiometricKey()
        return keyStoreManager.initCipherForEncryption()
    }

    fun completeEnrollment(cipher: Cipher): Result<Unit> {
        return try {
            val dbKey = sessionManager.getEncryptionKey()
            val wrapped = keyStoreManager.wrapWithCipher(cipher, dbKey)
            val iv = cipher.iv ?: throw IllegalStateException("Cipher IV cannot be null")

            securityPrefs.saveBiometricRecord(wrapped, iv)
            dbKey.fill(0)
            Result.success(Unit)
        } catch (e: Exception) {
            securityPrefs.clearBiometricRecord()
            Result.failure(e)
        }
    }

    fun prepareCipherForUnlock(): Cipher? {
        val iv = securityPrefs.getBiometricIv() ?: return null
        return try {
            keyStoreManager.initCipherForDecryption(iv)
        } catch (e: Exception) {
            // Key invalidated (e.g. user added/removed fingerprints in OS settings)
            securityPrefs.clearBiometricRecord()
            null
        }
    }

    fun completeUnlock(cipher: Cipher): Result<Unit> {
        return try {
            val wrapped = securityPrefs.getBiometricWrappedKey()
                ?: throw IllegalStateException("No biometric wrapped key stored")

            val dbKey = keyStoreManager.unwrapWithCipher(cipher, wrapped)
            sessionManager.unlock(dbKey)
            dbKey.fill(0)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun disableBiometrics() {
        securityPrefs.clearBiometricRecord()
        keyStoreManager.deleteBiometricKey()
    }
}
