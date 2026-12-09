package com.privatevault.app.data.crypto

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * High-security AES-256-GCM authenticated encryption implementation.
 * Produces combined payloads with 12-byte random IVs and 128-bit authentication tags.
 */
object AesGcmEncryption {

    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH_BYTES = 12 // 96 bits recommended for GCM
    private const val TAG_LENGTH_BITS = 128
    const val KEY_LENGTH_BYTES = 32 // 256 bits

    private val secureRandom = SecureRandom()

    /**
     * Generates a cryptographically strong 256-bit random database key.
     */
    fun generateRandomDatabaseKey(): ByteArray {
        val key = ByteArray(KEY_LENGTH_BYTES)
        secureRandom.nextBytes(key)
        return key
    }

    /**
     * Generates a 12-byte (96-bit) cryptographically secure initialization vector.
     */
    fun generateIv(): ByteArray {
        val iv = ByteArray(IV_LENGTH_BYTES)
        secureRandom.nextBytes(iv)
        return iv
    }

    /**
     * Encrypts plaintext bytes using AES-256-GCM with a fresh random IV.
     * Returns: [12-byte IV] + [Ciphertext + 16-byte GCM Auth Tag]
     */
    fun encrypt(plainText: ByteArray, keyBytes: ByteArray): ByteArray {
        val iv = generateIv()
        val keySpec: SecretKey = SecretKeySpec(keyBytes, ALGORITHM)
        val parameterSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, parameterSpec)

        val cipherTextWithTag = cipher.doFinal(plainText)

        // Combine IV + CipherTextWithTag
        val result = ByteArray(iv.size + cipherTextWithTag.size)
        System.arraycopy(iv, 0, result, 0, iv.size)
        System.arraycopy(cipherTextWithTag, 0, result, iv.size, cipherTextWithTag.size)
        return result
    }

    /**
     * Decrypts combined payload: [12-byte IV] + [Ciphertext + Tag] using keyBytes.
     * Throws an exception if authentication tag fails or data is tampered.
     */
    fun decrypt(combinedPayload: ByteArray, keyBytes: ByteArray): ByteArray {
        require(combinedPayload.size >= IV_LENGTH_BYTES + (TAG_LENGTH_BITS / 8)) {
            "Invalid ciphertext length: payload is too short"
        }

        val iv = ByteArray(IV_LENGTH_BYTES)
        System.arraycopy(combinedPayload, 0, iv, 0, IV_LENGTH_BYTES)

        val cipherTextSize = combinedPayload.size - IV_LENGTH_BYTES
        val cipherTextWithTag = ByteArray(cipherTextSize)
        System.arraycopy(combinedPayload, IV_LENGTH_BYTES, cipherTextWithTag, 0, cipherTextSize)

        val keySpec: SecretKey = SecretKeySpec(keyBytes, ALGORITHM)
        val parameterSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keySpec, parameterSpec)

        return cipher.doFinal(cipherTextWithTag)
    }

    /**
     * Encrypts a string using UTF-8 encoding and returns a Base64-encoded representation.
     */
    fun encryptStringToBase64(plainText: String, keyBytes: ByteArray): String {
        val plainBytes = plainText.toByteArray(Charsets.UTF_8)
        val encrypted = encrypt(plainBytes, keyBytes)
        return java.util.Base64.getEncoder().encodeToString(encrypted)
    }

    /**
     * Decrypts a Base64-encoded ciphertext string into plaintext string.
     */
    fun decryptStringFromBase64(base64Payload: String, keyBytes: ByteArray): String {
        val combined = java.util.Base64.getDecoder().decode(base64Payload)
        val decrypted = decrypt(combined, keyBytes)
        return String(decrypted, Charsets.UTF_8)
    }
}
