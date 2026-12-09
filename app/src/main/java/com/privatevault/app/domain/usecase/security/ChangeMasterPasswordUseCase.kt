package com.privatevault.app.domain.usecase.security

import com.privatevault.app.data.crypto.AesGcmEncryption
import com.privatevault.app.data.crypto.KeyDerivation
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChangeMasterPasswordUseCase(
    private val securityPrefs: SecurityPreferencesRepository,
    private val sessionManager: VaultSessionManager
) {
    suspend operator fun invoke(
        currentPasswordChars: CharArray,
        newPasswordChars: CharArray
    ): Result<Unit> = withContext(Dispatchers.Default) {
        try {
            require(newPasswordChars.size >= 8) { "New password must be at least 8 characters" }

            // Verify current password first
            val currentSalt = securityPrefs.getSalt()
            val currentWrappedKey = securityPrefs.getWrappedDbKey()
            val currentKdf = securityPrefs.getKdfAlgorithm()

            val currentKek = when (currentKdf) {
                KeyDerivation.KDF_ARGON2ID -> KeyDerivation.deriveKeyArgon2id(currentPasswordChars, currentSalt)
                KeyDerivation.KDF_PBKDF2 -> KeyDerivation.deriveKeyPbkdf2(currentPasswordChars, currentSalt)
                else -> KeyDerivation.deriveKeyArgon2id(currentPasswordChars, currentSalt)
            }

            val dbKey = try {
                AesGcmEncryption.decrypt(currentWrappedKey, currentKek)
            } catch (e: Exception) {
                throw SecurityException("Current master password is incorrect")
            } finally {
                currentKek.fill(0)
            }

            // Generate new salt and derive new KEK
            val newSalt = KeyDerivation.generateSalt()
            val newKek = KeyDerivation.deriveKeyArgon2id(newPasswordChars, newSalt)
            val newWrappedDbKey = AesGcmEncryption.encrypt(dbKey, newKek)

            // Save new master record
            securityPrefs.saveVaultRecord(
                kdfAlgorithm = KeyDerivation.KDF_ARGON2ID,
                salt = newSalt,
                wrappedDbKey = newWrappedDbKey
            )

            // Clean up
            newKek.fill(0)
            dbKey.fill(0)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
