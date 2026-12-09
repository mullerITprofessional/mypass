package com.privatevault.app.domain.usecase.security

import com.privatevault.app.data.crypto.AesGcmEncryption
import com.privatevault.app.data.crypto.KeyDerivation
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UnlockVaultUseCase(
    private val securityPrefs: SecurityPreferencesRepository,
    private val sessionManager: VaultSessionManager
) {
    suspend operator fun invoke(passwordChars: CharArray): Result<Unit> = withContext(Dispatchers.Default) {
        try {
            val salt = securityPrefs.getSalt()
            val wrappedDbKey = securityPrefs.getWrappedDbKey()
            val kdfAlgo = securityPrefs.getKdfAlgorithm()

            val kek = when (kdfAlgo) {
                KeyDerivation.KDF_ARGON2ID -> KeyDerivation.deriveKeyArgon2id(passwordChars, salt)
                KeyDerivation.KDF_PBKDF2 -> KeyDerivation.deriveKeyPbkdf2(passwordChars, salt)
                else -> KeyDerivation.deriveKeyArgon2id(passwordChars, salt)
            }

            val dbKey = try {
                AesGcmEncryption.decrypt(wrappedDbKey, kek)
            } catch (e: Exception) {
                throw SecurityException("Incorrect master password")
            } finally {
                kek.fill(0)
            }

            sessionManager.unlock(dbKey)
            dbKey.fill(0)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
