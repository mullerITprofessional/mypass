package com.privatevault.app.presentation.screens.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.PasswordStrength
import com.privatevault.app.domain.usecase.security.BiometricAuthUseCase
import com.privatevault.app.domain.usecase.security.EvaluatePasswordStrengthUseCase
import com.privatevault.app.domain.usecase.security.SetupMasterPasswordUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher

data class SetupUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val passwordStrength: PasswordStrength = PasswordStrength.VERY_WEAK,
    val isBiometricEnabled: Boolean = false,
    val isBiometricHardwareAvailable: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSetupSuccess: Boolean = false,
    val biometricCipher: Cipher? = null
)

class SetupViewModel(
    private val setupMasterPasswordUseCase: SetupMasterPasswordUseCase,
    private val evaluatePasswordStrengthUseCase: EvaluatePasswordStrengthUseCase,
    private val biometricAuthUseCase: BiometricAuthUseCase,
    isBiometricAvailable: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SetupUiState(isBiometricHardwareAvailable = isBiometricAvailable)
    )
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    fun onPasswordChange(password: String) {
        val strength = evaluatePasswordStrengthUseCase(password)
        _uiState.update {
            it.copy(
                password = password,
                passwordStrength = strength,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(confirm: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirm,
                errorMessage = null
            )
        }
    }

    fun onBiometricToggle(enable: Boolean) {
        _uiState.update { it.copy(isBiometricEnabled = enable) }
    }

    fun createVault(onBiometricEnrollPrompt: ((Cipher) -> Unit)? = null) {
        val state = _uiState.value
        if (state.password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Master password must be at least 8 characters long") }
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = setupMasterPasswordUseCase(state.password.toCharArray())
            if (result.isSuccess) {
                if (state.isBiometricEnabled && state.isBiometricHardwareAvailable && onBiometricEnrollPrompt != null) {
                    try {
                        val cipher = biometricAuthUseCase.prepareCipherForEnrollment()
                        _uiState.update { it.copy(biometricCipher = cipher, isLoading = false) }
                        onBiometricEnrollPrompt(cipher)
                        return@launch
                    } catch (e: Exception) {
                        // Biometrics failed, proceed with master password only
                    }
                }
                _uiState.update { it.copy(isLoading = false, isSetupSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Failed to initialize vault"
                    )
                }
            }
        }
    }

    fun completeBiometricEnrollment(cipher: Cipher) {
        biometricAuthUseCase.completeEnrollment(cipher)
        _uiState.update { it.copy(isSetupSuccess = true) }
    }

    fun skipBiometricEnrollment() {
        _uiState.update { it.copy(isSetupSuccess = true) }
    }
}
