package com.privatevault.app.data.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Manages hardware-backed encryption keys in AndroidKeyStore for biometric authentication.
 * Wraps the database master key so biometric authentication can unlock the vault without storing
 * the master password.
 */
class KeyStoreManager {

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val BIOMETRIC_KEY_ALIAS = "PrivateVault_Biometric_WrapKey_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_LENGTH_BITS = 128
    }

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
        load(null)
    }

    /**
     * Checks if the biometric wrapping key exists in Keystore.
     */
    fun hasBiometricKey(): Boolean {
        return keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)
    }

    /**
     * Deletes existing biometric key from Keystore.
     */
    fun deleteBiometricKey() {
        if (keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)) {
            keyStore.deleteEntry(BIOMETRIC_KEY_ALIAS)
        }
    }

    /**
     * Generates a new hardware-backed AES-256 key requiring biometric authentication.
     */
    fun createBiometricKey() {
        deleteBiometricKey()

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val builder = KeyGenParameterSpec.Builder(
            BIOMETRIC_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(
                0, // 0 = every use requires authentication
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
        }

        keyGenerator.init(builder.build())
        keyGenerator.generateKey()
    }

    private fun getBiometricKey(): SecretKey {
        return (keyStore.getEntry(BIOMETRIC_KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
            ?: throw IllegalStateException("Biometric key not found in Keystore")
    }

    /**
     * Initializes a Cipher in ENCRYPT mode to be wrapped in a BiometricPrompt.CryptoObject.
     */
    fun initCipherForEncryption(): Cipher {
        val key = getBiometricKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return cipher
    }

    /**
     * Initializes a Cipher in DECRYPT mode with the specified IV for BiometricPrompt.CryptoObject.
     */
    fun initCipherForDecryption(iv: ByteArray): Cipher {
        val key = getBiometricKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        return cipher
    }

    /**
     * Encrypts the database key with an authenticated cipher obtained from successful biometric prompt.
     */
    fun wrapWithCipher(cipher: Cipher, rawKey: ByteArray): ByteArray {
        return cipher.doFinal(rawKey)
    }

    /**
     * Decrypts the database key with an authenticated cipher obtained from successful biometric prompt.
     */
    fun unwrapWithCipher(cipher: Cipher, wrappedKey: ByteArray): ByteArray {
        return cipher.doFinal(wrappedKey)
    }
}
