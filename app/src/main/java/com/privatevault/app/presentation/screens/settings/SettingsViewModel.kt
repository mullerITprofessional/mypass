package com.privatevault.app.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.AppThemeMode
import com.privatevault.app.domain.model.PasswordStrength
import com.privatevault.app.domain.model.SecuritySettings
import com.privatevault.app.domain.repository.SecurityPreferencesRepository
import com.privatevault.app.domain.usecase.security.BiometricAuthUseCase
import com.privatevault.app.domain.usecase.security.ChangeMasterPasswordUseCase
import com.privatevault.app.domain.usecase.security.EvaluatePasswordStrengthUseCase
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher

data class SettingsUiState(
    val settings: SecuritySettings = SecuritySettings(),
    val isBiometricHardwareAvailable: Boolean = false,
    val showChangePasswordDialog: Boolean = false,
    val currentPasswordInput: String = "",
    val newPasswordInput: String = "",
    val confirmPasswordInput: String = "",
    val newPasswordStrength: PasswordStrength = PasswordStrength.VERY_WEAK,
    val isChangingPassword: Boolean = false,
    val changePasswordError: String? = null,
    val changePasswordSuccess: Boolean = false,
    val showPrivacyDialog: Boolean = false,
    val showSecurityInfoDialog: Boolean = false
)

class SettingsViewModel(
    private val securityPrefs: SecurityPreferencesRepository,
    private val changeMasterPasswordUseCase: ChangeMasterPasswordUseCase,
    private val evaluatePasswordStrengthUseCase: EvaluatePasswordStrengthUseCase,
    private val biometricAuthUseCase: BiometricAuthUseCase,
    private val sessionManager: VaultSessionManager,
    isBiometricAvailable: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(isBiometricHardwareAvailable = isBiometricAvailable)
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            securityPrefs.getSecuritySettings().collect { s ->
                _uiState.update { it.copy(settings = s) }
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { securityPrefs.updateTheme(mode) }
    }

    fun setAutoLockDuration(seconds: Int) {
        viewModelScope.launch { securityPrefs.updateAutoLockDuration(seconds) }
    }

    fun setClipboardClearDuration(seconds: Int) {
        viewModelScope.launch { securityPrefs.updateClipboardClearDuration(seconds) }
    }

    fun toggleBiometrics(enable: Boolean, onPrompt: (Cipher) -> Unit) {
        if (!enable) {
            biometricAuthUseCase.disableBiometrics()
            viewModelScope.launch { securityPrefs.setBiometricEnabled(false) }
        } else {
            try {
                val cipher = biometricAuthUseCase.prepareCipherForEnrollment()
                onPrompt(cipher)
            } catch (_: Exception) {}
        }
    }

    fun completeBiometricEnrollment(cipher: Cipher) {
        val result = biometricAuthUseCase.completeEnrollment(cipher)
        if (result.isSuccess) {
            viewModelScope.launch { securityPrefs.setBiometricEnabled(true) }
        }
    }

    fun openChangePasswordDialog() {
        _uiState.update {
            it.copy(
                showChangePasswordDialog = true,
                currentPasswordInput = "",
                newPasswordInput = "",
                confirmPasswordInput = "",
                changePasswordError = null,
                changePasswordSuccess = false
            )
        }
    }

    fun closeChangePasswordDialog() {
        _uiState.update { it.copy(showChangePasswordDialog = false) }
    }

    fun onCurrentPasswordChange(p: String) = _uiState.update { it.copy(currentPasswordInput = p, changePasswordError = null) }
    fun onNewPasswordChange(p: String) {
        val strength = evaluatePasswordStrengthUseCase(p)
        _uiState.update { it.copy(newPasswordInput = p, newPasswordStrength = strength, changePasswordError = null) }
    }
    fun onConfirmPasswordChange(p: String) = _uiState.update { it.copy(confirmPasswordInput = p, changePasswordError = null) }

    fun changeMasterPassword() {
        val state = _uiState.value
        if (state.currentPasswordInput.isEmpty()) {
            _uiState.update { it.copy(changePasswordError = "Enter current master password") }
            return
        }
        if (state.newPasswordInput.length < 8) {
            _uiState.update { it.copy(changePasswordError = "New password must be at least 8 characters") }
            return
        }
        if (state.newPasswordInput != state.confirmPasswordInput) {
            _uiState.update { it.copy(changePasswordError = "New passwords do not match") }
            return
        }

        _uiState.update { it.copy(isChangingPassword = true, changePasswordError = null) }

        viewModelScope.launch {
            val result = changeMasterPasswordUseCase(
                state.currentPasswordInput.toCharArray(),
                state.newPasswordInput.toCharArray()
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isChangingPassword = false,
                        changePasswordSuccess = true,
                        showChangePasswordDialog = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isChangingPassword = false,
                        changePasswordError = result.exceptionOrNull()?.message ?: "Failed to change password"
                    )
                }
            }
        }
    }

    fun lockVault() {
        sessionManager.lock()
    }

    fun showPrivacyDialog(show: Boolean) = _uiState.update { it.copy(showPrivacyDialog = show) }
    fun showSecurityInfoDialog(show: Boolean) = _uiState.update { it.copy(showSecurityInfoDialog = show) }
}
