package com.privatevault.app.presentation.screens.unlock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.usecase.security.BiometricAuthUseCase
import com.privatevault.app.domain.usecase.security.UnlockVaultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher

data class UnlockUiState(
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val canUseBiometrics: Boolean = false,
    val isUnlocked: Boolean = false
)

class UnlockViewModel(
    private val unlockVaultUseCase: UnlockVaultUseCase,
    private val biometricAuthUseCase: BiometricAuthUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UnlockUiState(canUseBiometrics = biometricAuthUseCase.canUnlockWithBiometrics())
    )
    val uiState: StateFlow<UnlockUiState> = _uiState.asStateFlow()

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun unlockWithPassword() {
        val state = _uiState.value
        if (state.password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your master password") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = unlockVaultUseCase(state.password.toCharArray())
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isUnlocked = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Incorrect master password. Please try again."
                    )
                }
            }
        }
    }

    fun prepareBiometricCipher(): Cipher? {
        val cipher = biometricAuthUseCase.prepareCipherForUnlock()
        if (cipher == null) {
            _uiState.update { it.copy(canUseBiometrics = false) }
        }
        return cipher
    }

    fun completeBiometricUnlock(cipher: Cipher) {
        val result = biometricAuthUseCase.completeUnlock(cipher)
        if (result.isSuccess) {
            _uiState.update { it.copy(isUnlocked = true) }
        } else {
            _uiState.update { it.copy(errorMessage = "Biometric authentication failed. Enter master password.") }
        }
    }
}
