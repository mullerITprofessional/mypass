package com.privatevault.app.security

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.privatevault.app.data.local.AppDatabase
import com.privatevault.app.data.local.DatabaseFactory
import com.privatevault.app.domain.model.VaultState
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Arrays

class VaultSessionManager(
    private val context: Context,
    private val securityPrefs: SecurityPreferencesRepository
) {
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private val _vaultState = MutableStateFlow<VaultState>(VaultState.Uninitialized)
    val vaultState: StateFlow<VaultState> = _vaultState.asStateFlow()

    private var activeDatabase: AppDatabase? = null
    private var activeEncryptionKey: ByteArray? = null

    private var lastInteractionTime: Long = System.currentTimeMillis()
    private var clipboardClearJob: Job? = null
    private var autoLockJob: Job? = null

    init {
        checkInitialStatus()
    }

    fun checkInitialStatus() {
        if (!securityPrefs.isVaultInitialized()) {
            _vaultState.value = VaultState.Uninitialized
        } else {
            if (_vaultState.value !is VaultState.Unlocked) {
                _vaultState.value = VaultState.Locked
            }
        }
    }

    @Synchronized
    fun unlock(encryptionKey: ByteArray) {
        // Zero-fill previous key if any
        activeEncryptionKey?.fill(0)
        activeDatabase?.close()

        val keyCopy = encryptionKey.copyOf()
        activeEncryptionKey = keyCopy

        activeDatabase = DatabaseFactory.createEncryptedDatabase(context, keyCopy)
        _vaultState.value = VaultState.Unlocked
        lastInteractionTime = System.currentTimeMillis()

        startAutoLockMonitor()
    }

    @Synchronized
    fun lock() {
        try {
            activeDatabase?.close()
        } catch (_: Exception) {}
        activeDatabase = null

        activeEncryptionKey?.let {
            Arrays.fill(it, 0.toByte())
        }
        activeEncryptionKey = null

        autoLockJob?.cancel()
        autoLockJob = null

        if (securityPrefs.isVaultInitialized()) {
            _vaultState.value = VaultState.Locked
        } else {
            _vaultState.value = VaultState.Uninitialized
        }
    }

    @Synchronized
    fun getDatabase(): AppDatabase {
        return activeDatabase ?: throw IllegalStateException("Vault is locked. Database access denied.")
    }

    @Synchronized
    fun getEncryptionKey(): ByteArray {
        return activeEncryptionKey?.copyOf()
            ?: throw IllegalStateException("Vault is locked. Encryption key unavailable.")
    }

    fun recordUserInteraction() {
        lastInteractionTime = System.currentTimeMillis()
    }

    fun onAppBackgrounded() {
        scope.launch {
            val settings = securityPrefs.getSecuritySettings().first()
            if (settings.autoLockDurationSeconds == 0) {
                // Immediate lock on backgrounding
                lock()
            }
        }
    }

    fun checkAutoLockCondition() {
        if (_vaultState.value !is VaultState.Unlocked) return

        scope.launch {
            val settings = securityPrefs.getSecuritySettings().first()
            val timeoutSec = settings.autoLockDurationSeconds
            if (timeoutSec > 0) {
                val elapsed = (System.currentTimeMillis() - lastInteractionTime) / 1000
                if (elapsed >= timeoutSec) {
                    lock()
                }
            }
        }
    }

    private fun startAutoLockMonitor() {
        autoLockJob?.cancel()
        autoLockJob = scope.launch {
            while (_vaultState.value is VaultState.Unlocked) {
                delay(10_000) // Check every 10 seconds
                checkAutoLockCondition()
            }
        }
    }

    /**
     * Copies text to clipboard and schedules automatic clearing.
     */
    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return

        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)

        clipboardClearJob?.cancel()
        clipboardClearJob = scope.launch {
            val settings = securityPrefs.getSecuritySettings().first()
            val clearDurationSec = settings.clipboardClearSeconds
            if (clearDurationSec > 0) {
                delay(clearDurationSec * 1000L)
                try {
                    // Clear clipboard if primary clip matches or if Android 13+ clearPrimaryClip is available
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        clipboard.clearPrimaryClip()
                    } else {
                        clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
                    }
                } catch (_: Exception) {}
            }
        }
    }
}
