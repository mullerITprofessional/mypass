package com.privatevault.app.domain.usecase.credential

import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.repository.CredentialRepository

class SaveCredentialUseCase(
    private val repository: CredentialRepository
) {
    suspend operator fun invoke(credential: Credential) {
        require(credential.title.isNotBlank()) { "Credential title cannot be empty" }
        require(credential.categoryId.isNotBlank()) { "Category must be selected" }

        repository.saveCredential(credential)
    }
}
