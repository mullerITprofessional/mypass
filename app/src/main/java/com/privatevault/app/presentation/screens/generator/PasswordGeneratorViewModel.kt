package com.privatevault.app.presentation.screens.generator

import androidx.lifecycle.ViewModel
import com.privatevault.app.domain.model.PasswordStrength
import com.privatevault.app.domain.usecase.security.EvaluatePasswordStrengthUseCase
import com.privatevault.app.domain.usecase.security.GeneratePasswordUseCase
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GeneratorUiState(
    val length: Int = 16,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeNumbers: Boolean = true,
    val includeSymbols: Boolean = true,
    val excludeAmbiguous: Boolean = false,
    val generatedPassword: String = "",
    val passwordStrength: PasswordStrength = PasswordStrength.STRONG,
    val isCopied: Boolean = false
)

class PasswordGeneratorViewModel(
    private val generatePasswordUseCase: GeneratePasswordUseCase,
    private val evaluatePasswordStrengthUseCase: EvaluatePasswordStrengthUseCase,
    private val sessionManager: VaultSessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    init {
        generate()
    }

    fun onLengthChange(newLength: Int) {
        _uiState.update { it.copy(length = newLength) }
        generate()
    }

    fun onUppercaseToggle(value: Boolean) {
        _uiState.update { it.copy(includeUppercase = value) }
        generate()
    }

    fun onLowercaseToggle(value: Boolean) {
        _uiState.update { it.copy(includeLowercase = value) }
        generate()
    }

    fun onNumbersToggle(value: Boolean) {
        _uiState.update { it.copy(includeNumbers = value) }
        generate()
    }

    fun onSymbolsToggle(value: Boolean) {
        _uiState.update { it.copy(includeSymbols = value) }
        generate()
    }

    fun onExcludeAmbiguousToggle(value: Boolean) {
        _uiState.update { it.copy(excludeAmbiguous = value) }
        generate()
    }

    fun generate() {
        val state = _uiState.value
        val password = generatePasswordUseCase(
            length = state.length,
            includeUppercase = state.includeUppercase,
            includeLowercase = state.includeLowercase,
            includeNumbers = state.includeNumbers,
            includeSymbols = state.includeSymbols,
            excludeAmbiguous = state.excludeAmbiguous
        )
        val strength = evaluatePasswordStrengthUseCase(password)
        _uiState.update {
            it.copy(
                generatedPassword = password,
                passwordStrength = strength,
                isCopied = false
            )
        }
    }

    fun copyPassword() {
        val password = _uiState.value.generatedPassword
        if (password.isNotEmpty()) {
            sessionManager.copyToClipboard("PrivateVault Generated Password", password)
            _uiState.update { it.copy(isCopied = true) }
        }
    }
}
