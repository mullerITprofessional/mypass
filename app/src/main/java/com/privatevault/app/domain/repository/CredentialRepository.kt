package com.privatevault.app.domain.repository

import com.privatevault.app.domain.model.Credential
import kotlinx.coroutines.flow.Flow

interface CredentialRepository {
    fun getAllCredentials(): Flow<List<Credential>>
    fun getCredentialById(id: String): Flow<Credential?>
    fun getFavorites(): Flow<List<Credential>>
    fun getRecentlyAdded(limit: Int = 5): Flow<List<Credential>>
    fun getTotalCount(): Flow<Int>
    fun getFavoritesCount(): Flow<Int>
    suspend fun saveCredential(credential: Credential)
    suspend fun updateCredential(credential: Credential)
    suspend fun deleteCredential(credential: Credential)
    suspend fun deleteCredentialById(id: String)
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
}
