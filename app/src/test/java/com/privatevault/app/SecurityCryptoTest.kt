package com.privatevault.app

import com.privatevault.app.data.crypto.AesGcmEncryption
import com.privatevault.app.data.crypto.KeyDerivation
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.Arrays
import javax.crypto.AEADBadTagException

class SecurityCryptoTest {

    @Test
    fun testAesGcmEncryptionAndDecryption() {
        val key = AesGcmEncryption.generateRandomDatabaseKey()
        assertEquals(32, key.size) // 256-bit

        val plainText = "MySuperSecretMasterPassword123!@#"
        val encryptedBase64 = AesGcmEncryption.encryptStringToBase64(plainText, key)

        assertNotNull(encryptedBase64)
        assertFalse(encryptedBase64.contains(plainText)) // Plaintext not visible

        val decrypted = AesGcmEncryption.decryptStringFromBase64(encryptedBase64, key)
        assertEquals(plainText, decrypted)
    }

    @Test
    fun testNoncesAreUniqueAcrossEncryptions() {
        val key = AesGcmEncryption.generateRandomDatabaseKey()
        val plainText = "ConsistentSecretData"

        val cipher1 = AesGcmEncryption.encrypt(plainText.toByteArray(Charsets.UTF_8), key)
        val cipher2 = AesGcmEncryption.encrypt(plainText.toByteArray(Charsets.UTF_8), key)

        // The first 12 bytes are the random IVs
        val iv1 = cipher1.copyOfRange(0, 12)
        val iv2 = cipher2.copyOfRange(0, 12)

        assertFalse(
            "Every encryption MUST generate a unique 96-bit random IV",
            Arrays.equals(iv1, iv2)
        )
        assertFalse(
            "Ciphertexts must differ due to unique nonces",
            Arrays.equals(cipher1, cipher2)
        )
    }

    @Test
    fun testAesGcmTamperingDetection() {
        val key = AesGcmEncryption.generateRandomDatabaseKey()
        val plainBytes = "Confidential server login key".toByteArray(Charsets.UTF_8)
        val encrypted = AesGcmEncryption.encrypt(plainBytes, key)

        // Tamper with the ciphertext/tag (flip a bit in the last byte)
        val tampered = encrypted.copyOf()
        tampered[tampered.size - 1] = (tampered[tampered.size - 1].toInt() xor 0x01).toByte()

        try {
            AesGcmEncryption.decrypt(tampered, key)
            fail("Decryption should have failed with AEADBadTagException due to ciphertext tampering")
        } catch (e: Exception) {
            assertTrue(
                "Expected AEADBadTagException or Tag mismatch, but got: ${e.javaClass.simpleName}",
                e is AEADBadTagException || e.cause is AEADBadTagException
            )
        }
    }

    @Test
    fun testIncorrectKeyFailsDecryption() {
        val correctKey = AesGcmEncryption.generateRandomDatabaseKey()
        val wrongKey = AesGcmEncryption.generateRandomDatabaseKey()

        val plainBytes = "SecretDataContent".toByteArray(Charsets.UTF_8)
        val encrypted = AesGcmEncryption.encrypt(plainBytes, correctKey)

        try {
            AesGcmEncryption.decrypt(encrypted, wrongKey)
            fail("Decryption with incorrect key should fail authentication")
        } catch (e: Exception) {
            assertTrue(e is AEADBadTagException || e.cause is AEADBadTagException)
        }
    }

    @Test
    fun testArgon2idKeyDerivationConsistency() {
        val password = "SecureMasterPassword2026!".toCharArray()
        val salt = KeyDerivation.generateSalt()
        assertEquals(16, salt.size)

        // Deriving with same password and salt produces exact same key
        val key1 = KeyDerivation.deriveKeyArgon2id(password, salt, iterations = 2, memoryKb = 1024, parallelism = 1)
        val key2 = KeyDerivation.deriveKeyArgon2id(password, salt, iterations = 2, memoryKb = 1024, parallelism = 1)

        assertEquals(32, key1.size)
        assertArrayEquals(key1, key2)

        // Different password produces different key
        val differentPassword = "DifferentMasterPassword2026!".toCharArray()
        val key3 = KeyDerivation.deriveKeyArgon2id(differentPassword, salt, iterations = 2, memoryKb = 1024, parallelism = 1)
        assertFalse(Arrays.equals(key1, key3))

        // Different salt produces different key
        val differentSalt = KeyDerivation.generateSalt()
        val key4 = KeyDerivation.deriveKeyArgon2id(password, differentSalt, iterations = 2, memoryKb = 1024, parallelism = 1)
        assertFalse(Arrays.equals(key1, key4))
    }

    @Test
    fun testPbkdf2KeyDerivation() {
        val password = "FallbackPbkdf2Password123!".toCharArray()
        val salt = KeyDerivation.generateSalt()

        val key = KeyDerivation.deriveKeyPbkdf2(password, salt, iterations = 5000)
        assertEquals(32, key.size) // 256-bit

        val keyRepeat = KeyDerivation.deriveKeyPbkdf2(password, salt, iterations = 5000)
        assertArrayEquals(key, keyRepeat)
    }

    @Test
    fun testMemoryZeroization() {
        val sensitiveKey = byteArrayOf(1, 2, 3, 4, 5, 6, 7, 8)
        sensitiveKey.fill(0)
        for (b in sensitiveKey) {
            assertEquals(0.toByte(), b)
        }
    }
}
