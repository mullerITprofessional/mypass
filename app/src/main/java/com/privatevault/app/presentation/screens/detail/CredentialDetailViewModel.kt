package com.privatevault.app.presentation.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.usecase.credential.DeleteCredentialUseCase
import com.privatevault.app.domain.usecase.credential.GetCredentialByIdUseCase
import com.privatevault.app.domain.usecase.credential.ToggleFavoriteUseCase
import com.privatevault.app.security.VaultSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CredentialDetailUiState(
    val credential: Credential? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val copiedField: String? = null
)

class CredentialDetailViewModel(
    private val getCredentialByIdUseCase: GetCredentialByIdUseCase,
    private val deleteCredentialUseCase: DeleteCredentialUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val sessionManager: VaultSessionManager,
    private val credentialId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(CredentialDetailUiState())
    val uiState: StateFlow<CredentialDetailUiState> = _uiState.asStateFlow()

    init {
        loadCredential()
    }

    private fun loadCredential() {
        viewModelScope.launch {
            getCredentialByIdUseCase(credentialId).collect { cred ->
                _uiState.update { it.copy(credential = cred, isLoading = false) }
            }
        }
    }

    fun toggleFavorite() {
        val cred = _uiState.value.credential ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase(cred.id, !cred.isFavorite)
        }
    }

    fun deleteCredential() {
        val cred = _uiState.value.credential ?: return
        viewModelScope.launch {
            deleteCredentialUseCase(cred.id)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun copyField(label: String, value: String) {
        sessionManager.copyToClipboard(label, value)
        _uiState.update { it.copy(copiedField = label) }
    }

    fun clearCopiedMessage() {
        _uiState.update { it.copy(copiedField = null) }
    }
}
