package com.privatevault.app.domain.usecase.security

import com.privatevault.app.data.crypto.AesGcmEncryption
import com.privatevault.app.data.crypto.KeyDerivation
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SetupMasterPasswordUseCase(
    private val securityPrefs: SecurityPreferencesRepository,
    private val sessionManager: VaultSessionManager
) {
    suspend operator fun invoke(passwordChars: CharArray): Result<Unit> = withContext(Dispatchers.Default) {
        try {
            require(passwordChars.size >= 8) { "Master password must be at least 8 characters" }

            val dbKey = AesGcmEncryption.generateRandomDatabaseKey()
            val salt = KeyDerivation.generateSalt()

            // Derive KEK using Argon2id
            val kek = KeyDerivation.deriveKeyArgon2id(passwordChars, salt)

            // Wrap DB key with AES-256-GCM
            val wrappedDbKey = AesGcmEncryption.encrypt(dbKey, kek)

            // Save record
            securityPrefs.saveVaultRecord(
                kdfAlgorithm = KeyDerivation.KDF_ARGON2ID,
                salt = salt,
                wrappedDbKey = wrappedDbKey
            )

            // Unlock session with the dbKey
            sessionManager.unlock(dbKey)

            // Zero intermediate keys
            kek.fill(0)
            dbKey.fill(0)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
