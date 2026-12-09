package com.privatevault.app.presentation.screens.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.privatevault.app.domain.model.Category
import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.model.CustomField
import com.privatevault.app.domain.model.FieldType
import com.privatevault.app.domain.repository.CategoryRepository
import com.privatevault.app.domain.usecase.credential.GetCredentialByIdUseCase
import com.privatevault.app.domain.usecase.credential.SaveCredentialUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AddEditUiState(
    val credentialId: String = UUID.randomUUID().toString(),
    val title: String = "",
    val categoryId: String = "",
    val websiteUrl: String = "",
    val ipAddress: String = "",
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val port: String = "",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val customFields: List<CustomField> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSavedSuccess: Boolean = false,
    val titleError: String? = null,
    val categoryError: String? = null,
    val generalError: String? = null
)

class AddEditCredentialViewModel(
    private val saveCredentialUseCase: SaveCredentialUseCase,
    private val getCredentialByIdUseCase: GetCredentialByIdUseCase,
    private val categoryRepository: CategoryRepository,
    private val credentialIdToEdit: String? = null,
    private val preselectedCategoryId: String? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddEditUiState(
            credentialId = credentialIdToEdit ?: UUID.randomUUID().toString(),
            isEditMode = credentialIdToEdit != null,
            categoryId = preselectedCategoryId ?: ""
        )
    )
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Load categories
            categoryRepository.getAllCategories().collect { cats ->
                _uiState.update { state ->
                    val defaultCatId = if (state.categoryId.isEmpty() && cats.isNotEmpty()) {
                        cats.first().id
                    } else {
                        state.categoryId
                    }
                    state.copy(categories = cats, categoryId = defaultCatId)
                }
            }
        }

        if (credentialIdToEdit != null) {
            viewModelScope.launch {
                val existing = getCredentialByIdUseCase(credentialIdToEdit).firstOrNull()
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            credentialId = existing.id,
                            title = existing.title,
                            categoryId = existing.categoryId,
                            websiteUrl = existing.websiteUrl ?: "",
                            ipAddress = existing.ipAddress ?: "",
                            email = existing.email ?: "",
                            username = existing.username ?: "",
                            password = existing.password ?: "",
                            port = existing.port?.toString() ?: "",
                            notes = existing.notes ?: "",
                            isFavorite = existing.isFavorite,
                            customFields = existing.customFields,
                            isEditMode = true
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null) }
    fun onCategoryChange(categoryId: String) = _uiState.update { it.copy(categoryId = categoryId, categoryError = null) }
    fun onWebsiteUrlChange(value: String) = _uiState.update { it.copy(websiteUrl = value) }
    fun onIpAddressChange(value: String) = _uiState.update { it.copy(ipAddress = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }
    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }
    fun onPortChange(value: String) = _uiState.update { it.copy(port = value) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }
    fun onFavoriteToggle() = _uiState.update { it.copy(isFavorite = !it.isFavorite) }

    fun addCustomField() {
        val newField = CustomField(
            id = UUID.randomUUID().toString(),
            credentialId = _uiState.value.credentialId,
            fieldName = "",
            fieldValue = "",
            fieldType = FieldType.TEXT,
            isSensitive = false
        )
        _uiState.update { it.copy(customFields = it.customFields + newField) }
    }

    fun updateCustomField(index: Int, field: CustomField) {
        val list = _uiState.value.customFields.toMutableList()
        if (index in list.indices) {
            list[index] = field
            _uiState.update { it.copy(customFields = list) }
        }
    }

    fun removeCustomField(index: Int) {
        val list = _uiState.value.customFields.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _uiState.update { it.copy(customFields = list) }
        }
    }

    fun saveCredential() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = "Title is required") }
            return
        }
        if (state.categoryId.isBlank()) {
            _uiState.update { it.copy(categoryError = "Category is required") }
            return
        }

        val portNum = state.port.trim().toIntOrNull()

        // Filter out empty custom fields
        val validCustomFields = state.customFields.filter { it.fieldName.isNotBlank() }

        val credential = Credential(
            id = state.credentialId,
            title = state.title.trim(),
            categoryId = state.categoryId,
            websiteUrl = state.websiteUrl.trim().ifEmpty { null },
            ipAddress = state.ipAddress.trim().ifEmpty { null },
            email = state.email.trim().ifEmpty { null },
            username = state.username.trim().ifEmpty { null },
            password = state.password.ifEmpty { null },
            port = portNum,
            notes = state.notes.trim().ifEmpty { null },
            isFavorite = state.isFavorite,
            customFields = validCustomFields
        )

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        viewModelScope.launch {
            try {
                saveCredentialUseCase(credential)
                _uiState.update { it.copy(isLoading = false, isSavedSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.message ?: "Failed to save credential"
                    )
                }
            }
        }
    }
}
