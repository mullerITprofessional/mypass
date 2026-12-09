package com.privatevault.app.domain.usecase.credential

import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.Flow

class GetCredentialByIdUseCase(
    private val repository: CredentialRepository
) {
    operator fun invoke(id: String): Flow<Credential?> {
        return repository.getCredentialById(id)
    }
}
