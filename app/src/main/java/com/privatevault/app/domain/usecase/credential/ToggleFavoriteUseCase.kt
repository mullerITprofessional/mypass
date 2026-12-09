package com.privatevault.app.domain.usecase.credential

import com.privatevault.app.domain.repository.CredentialRepository

class ToggleFavoriteUseCase(
    private val repository: CredentialRepository
) {
    suspend operator fun invoke(id: String, isFavorite: Boolean) {
        repository.toggleFavorite(id, isFavorite)
    }
}
