package com.privatevault.app.domain.usecase.credential

import com.privatevault.app.domain.repository.CredentialRepository

class DeleteCredentialUseCase(
    private val repository: CredentialRepository
) {
    suspend operator fun invoke(id: String) {
        repository.deleteCredentialById(id)
    }
}
