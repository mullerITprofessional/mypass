package com.privatevault.app

import com.privatevault.app.domain.model.Credential
import com.privatevault.app.domain.model.SortOption
import com.privatevault.app.domain.repository.CredentialRepository
import com.privatevault.app.domain.usecase.credential.GetCredentialsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialSearchAndFilterTest {

    private val sampleCredentials = listOf(
        Credential(
            id = "1",
            title = "Personal Gmail",
            categoryId = "cat_email",
            email = "user@gmail.com",
            username = "user_gmail",
            isFavorite = true,
            createdAt = 1000L,
            updatedAt = 5000L
        ),
        Credential(
            id = "2",
            title = "Ubuntu Production Server",
            categoryId = "cat_servers",
            ipAddress = "192.168.1.100",
            username = "root",
            isFavorite = false,
            createdAt = 2000L,
            updatedAt = 3000L
        ),
        Credential(
            id = "3",
            title = "GitHub Developer Account",
            categoryId = "cat_tools",
            websiteUrl = "https://github.com",
            email = "dev@company.com",
            isFavorite = true,
            createdAt = 3000L,
            updatedAt = 4000L
        )
    )

    private val fakeRepo = object : CredentialRepository {
        override fun getAllCredentials(): Flow<List<Credential>> = flowOf(sampleCredentials)
        override fun getCredentialById(id: String): Flow<Credential?> = flowOf(sampleCredentials.firstOrNull { it.id == id })
        override fun getFavorites(): Flow<List<Credential>> = flowOf(sampleCredentials.filter { it.isFavorite })
        override fun getRecentlyAdded(limit: Int): Flow<List<Credential>> = flowOf(sampleCredentials.take(limit))
        override fun getTotalCount(): Flow<Int> = flowOf(sampleCredentials.size)
        override fun getFavoritesCount(): Flow<Int> = flowOf(sampleCredentials.count { it.isFavorite })
        override suspend fun saveCredential(credential: Credential) {}
        override suspend fun updateCredential(credential: Credential) {}
        override suspend fun deleteCredential(credential: Credential) {}
        override suspend fun deleteCredentialById(id: String) {}
        override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {}
    }

    private val getCredentialsUseCase = GetCredentialsUseCase(fakeRepo)

    @Test
    fun testSearchByTitle() = runBlocking {
        val result = getCredentialsUseCase(query = "Gmail").first()
        assertEquals(1, result.size)
        assertEquals("Personal Gmail", result.first().title)
    }

    @Test
    fun testSearchByEmail() = runBlocking {
        val result = getCredentialsUseCase(query = "dev@company.com").first()
        assertEquals(1, result.size)
        assertEquals("GitHub Developer Account", result.first().title)
    }

    @Test
    fun testSearchByUsername() = runBlocking {
        val result = getCredentialsUseCase(query = "root").first()
        assertEquals(1, result.size)
        assertEquals("Ubuntu Production Server", result.first().title)
    }

    @Test
    fun testSearchByUrl() = runBlocking {
        val result = getCredentialsUseCase(query = "github.com").first()
        assertEquals(1, result.size)
        assertEquals("GitHub Developer Account", result.first().title)
    }

    @Test
    fun testSearchByIpAddress() = runBlocking {
        val result = getCredentialsUseCase(query = "192.168.1.100").first()
        assertEquals(1, result.size)
        assertEquals("Ubuntu Production Server", result.first().title)
    }

    @Test
    fun testCategoryFilter() = runBlocking {
        val result = getCredentialsUseCase(categoryId = "cat_servers").first()
        assertEquals(1, result.size)
        assertEquals("Ubuntu Production Server", result.first().title)
    }

    @Test
    fun testFavoritesFilter() = runBlocking {
        val result = getCredentialsUseCase(onlyFavorites = true).first()
        assertEquals(2, result.size)
        assertTrue(result.all { it.isFavorite })
    }

    @Test
    fun testSorting() = runBlocking {
        val titleAsc = getCredentialsUseCase(sortOption = SortOption.TITLE_ASC).first()
        assertEquals("GitHub Developer Account", titleAsc[0].title)
        assertEquals("Personal Gmail", titleAsc[1].title)
        assertEquals("Ubuntu Production Server", titleAsc[2].title)

        val updatedDesc = getCredentialsUseCase(sortOption = SortOption.DATE_UPDATED_DESC).first()
        assertEquals("Personal Gmail", updatedDesc[0].title) // 5000L
        assertEquals("GitHub Developer Account", updatedDesc[1].title) // 4000L
        assertEquals("Ubuntu Production Server", updatedDesc[2].title) // 3000L
    }
}
