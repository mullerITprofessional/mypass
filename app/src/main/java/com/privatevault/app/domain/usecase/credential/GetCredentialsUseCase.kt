package com.privatevault.app.domain.usecase.credential

import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.model.SortOption
import com.privatevault.app.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetCredentialsUseCase(
    private val repository: CredentialRepository
) {
    operator fun invoke(
        query: String = "",
        categoryId: String? = null,
        onlyFavorites: Boolean = false,
        sortOption: SortOption = SortOption.DATE_UPDATED_DESC
    ): Flow<List<Credential>> {
        return repository.getAllCredentials().map { list ->
            var filtered = list

            // Filter by search query across title, email, username, url, and IP
            if (query.isNotBlank()) {
                val q = query.trim().lowercase()
                filtered = filtered.filter { item ->
                    item.title.lowercase().contains(q) ||
                            (item.email?.lowercase()?.contains(q) == true) ||
                            (item.username?.lowercase()?.contains(q) == true) ||
                            (item.websiteUrl?.lowercase()?.contains(q) == true) ||
                            (item.ipAddress?.lowercase()?.contains(q) == true)
                }
            }

            // Filter by category
            if (!categoryId.isNullOrBlank()) {
                filtered = filtered.filter { it.categoryId == categoryId }
            }

            // Filter by favorites
            if (onlyFavorites) {
                filtered = filtered.filter { it.isFavorite }
            }

            // Apply sorting
            when (sortOption) {
                SortOption.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
                SortOption.TITLE_DESC -> filtered.sortedByDescending { it.title.lowercase() }
                SortOption.DATE_UPDATED_DESC -> filtered.sortedByDescending { it.updatedAt }
                SortOption.DATE_ADDED_DESC -> filtered.sortedByDescending { it.createdAt }
            }
        }
    }
}
